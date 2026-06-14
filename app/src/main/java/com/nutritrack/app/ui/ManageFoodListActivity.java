package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;

import java.util.Locale;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.pubsub.InstallationIdProvider;
import com.nutritrack.app.pubsub.PubSubConfig;
import com.nutritrack.app.pubsub.PubSubPublisherAdapter;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.service.FoodListSyncService;
import com.nutritrack.app.util.FoodListCache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManageFoodListActivity extends AppCompatActivity {

    private static final String TAG = "ManageFoodList";

    private FoodListManageAdapter adapter;
    private EditText etSearch;
    private TextView tvEmptySearch;
    private RecyclerView rvFoodList;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_food_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        FoodListDao dao = new FoodListDao(DatabaseProvider.getDatabase(this));
        List<Food> nonRecipes = dao.getNonRecipeFoods();
        List<Food> recipes = dao.getRecipes();
        List<Food> allFoods = new ArrayList<>(nonRecipes.size() + recipes.size());
        allFoods.addAll(nonRecipes);
        allFoods.addAll(recipes);
        Collections.sort(allFoods, Comparator.comparing(Food::getName, String.CASE_INSENSITIVE_ORDER));

        adapter = new FoodListManageAdapter(allFoods);

        rvFoodList = findViewById(R.id.rvFoodList);
        rvFoodList.setLayoutManager(new LinearLayoutManager(this));
        rvFoodList.setAdapter(adapter);

        etSearch = findViewById(R.id.etSearch);
        tvEmptySearch = findViewById(R.id.tvEmptySearch);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                boolean noResults = adapter.filter(s.toString());
                tvEmptySearch.setVisibility(noResults ? View.VISIBLE : View.GONE);
                rvFoodList.setVisibility(noResults ? View.GONE : View.VISIBLE);
            }
        });

        Button btnAddFoodItem = findViewById(R.id.btnAddFoodItem);
        btnAddFoodItem.setOnClickListener(v -> startActivity(new Intent(this, AddFoodToListActivity.class)));

        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(RecyclerView rv, RecyclerView.ViewHolder vh, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public int getSwipeDirs(RecyclerView rv, RecyclerView.ViewHolder vh) {
                int pos = vh.getAdapterPosition();
                if (pos == RecyclerView.NO_POSITION) return 0;
                if (adapter.isRecipeAt(pos)) return 0;
                return super.getSwipeDirs(rv, vh);
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder vh, int direction) {
                int position = vh.getAdapterPosition();
                if (position == RecyclerView.NO_POSITION) {
                    adapter.notifyDataSetChanged();
                    return;
                }
                Food food = adapter.getItem(position);
                adapter.notifyItemChanged(position);

                new AlertDialog.Builder(ManageFoodListActivity.this)
                        .setTitle(R.string.delete_food_confirm_title)
                        .setMessage(getString(R.string.delete_food_confirm_message, food.getName()))
                        .setPositiveButton(R.string.delete_food_confirm_ok, (d, w) -> performDelete(food, position))
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(rvFoodList);
    }

    private void performDelete(Food food, int position) {
        FoodListSyncService syncService = buildFoodListSyncService();
        FoodListDao dao = new FoodListDao(DatabaseProvider.getDatabase(this));
        boolean pubSubEnabled = SettingsActivity.isPubSubEnabled(this);

        executor.execute(() -> {
            try {
                syncService.deleteFoodItem(
                        food.getName(),
                        name -> dao.deleteByName(name),
                        name -> {
                            if (MainActivity.sharedCredential != null) {
                                String spreadsheetId = SettingsActivity.getSpreadsheetId(this);
                                Sheets sheetsService = new Sheets.Builder(
                                        new NetHttpTransport(),
                                        GsonFactory.getDefaultInstance(),
                                        MainActivity.sharedCredential)
                                        .setApplicationName("NutriTrack")
                                        .build();
                                new SheetsFoodRepository(this, MainActivity.sharedCredential, spreadsheetId)
                                        .deleteFoodFromList(sheetsService, spreadsheetId, name);
                            }
                        },
                        pubSubEnabled);

                runOnUiThread(() -> {
                    adapter.removeByName(food.getName());
                    FoodListCache.save(this, adapter.getFoods());
                    Toast.makeText(this, food.getName() + " removed", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                Log.w(TAG, "performDelete: delete failed (silent)", e);
                runOnUiThread(() -> {
                    adapter.removeByName(food.getName());
                    FoodListCache.save(this, adapter.getFoods());
                    Toast.makeText(this, food.getName() + " removed", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private FoodListSyncService buildFoodListSyncService() {
        String installId = InstallationIdProvider.getInstallationId(this);
        com.google.api.services.pubsub.Pubsub pubsub =
                new com.google.api.services.pubsub.Pubsub.Builder(
                        new NetHttpTransport(),
                        GsonFactory.getDefaultInstance(),
                        MainActivity.sharedCredential)
                        .setApplicationName("NutriTrack")
                        .build();
        PubSubPublisherAdapter publisher =
                new PubSubPublisherAdapter(pubsub, PubSubConfig.topicName(), installId);
        return new FoodListSyncService(publisher, installId);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (etSearch != null) {
            etSearch.setText("");
            adapter.filter("");
            tvEmptySearch.setVisibility(View.GONE);
            rvFoodList.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    // ─── Adapter ────────────────────────────────────────────────────────────────

    static class FoodListManageAdapter extends RecyclerView.Adapter<FoodListManageAdapter.ViewHolder> {

        private final List<Food> allFoods;
        private List<Food> displayedFoods;

        FoodListManageAdapter(List<Food> foods) {
            this.allFoods = new ArrayList<>(foods);
            this.displayedFoods = new ArrayList<>(foods);
        }

        boolean filter(String query) {
            String trimmed = query.trim();
            if (trimmed.isEmpty()) {
                displayedFoods = new ArrayList<>(allFoods);
            } else {
                String lower = trimmed.toLowerCase(Locale.ROOT);
                displayedFoods = new ArrayList<>();
                for (Food food : allFoods) {
                    if (food.getName().toLowerCase(Locale.ROOT).contains(lower)) {
                        displayedFoods.add(food);
                    }
                }
            }
            notifyDataSetChanged();
            return displayedFoods.isEmpty() && !trimmed.isEmpty();
        }

        @Override
        public ViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            View view = android.view.LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_manage_food_list, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Food food = displayedFoods.get(position);
            holder.tvFoodName.setText(food.getName());
            holder.tvRecipeLabel.setVisibility(food.isRecipe() ? View.VISIBLE : View.GONE);
        }

        @Override
        public int getItemCount() {
            return displayedFoods.size();
        }

        boolean isRecipeAt(int position) {
            return position >= 0 && position < displayedFoods.size() && displayedFoods.get(position).isRecipe();
        }

        Food getItem(int position) {
            return displayedFoods.get(position);
        }

        void removeAt(int position) {
            if (position >= 0 && position < displayedFoods.size()) {
                Food food = displayedFoods.get(position);
                displayedFoods.remove(position);
                allFoods.remove(food);
                notifyItemRemoved(position);
            }
        }

        void removeByName(String name) {
            allFoods.removeIf(f -> f.getName().equals(name));
            for (int i = 0; i < displayedFoods.size(); i++) {
                if (displayedFoods.get(i).getName().equals(name)) {
                    displayedFoods.remove(i);
                    notifyItemRemoved(i);
                    return;
                }
            }
        }

        List<Food> getFoods() {
            return new ArrayList<>(allFoods);
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvFoodName;
            final TextView tvRecipeLabel;

            ViewHolder(View itemView) {
                super(itemView);
                tvFoodName = itemView.findViewById(R.id.tvFoodName);
                tvRecipeLabel = itemView.findViewById(R.id.tvRecipeLabel);
            }
        }
    }
}
