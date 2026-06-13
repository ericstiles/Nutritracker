package com.nutritrack.app.ui;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.adapter.MealDetailEntryAdapter;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.repository.SqliteFoodRepository;
import com.nutritrack.app.service.MealSyncService;
import com.nutritrack.app.service.MealTotalsService;
import com.nutritrack.app.service.NutritionCalculator;
import com.nutritrack.app.handler.FoodListChangeHandler;
import com.nutritrack.app.pubsub.InstallationIdProvider;
import com.nutritrack.app.pubsub.PubSubConfig;
import com.nutritrack.app.pubsub.PubSubPublisherAdapter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class MealDetailActivity extends AppCompatActivity {

    private static final String TAG = "MealDetailActivity";

    public static final String EXTRA_DATE = "extra_date";
    public static final String EXTRA_MEAL_CATEGORY = "extra_meal_category";

    private String date;
    private MealCategory mealCategory;

    private MealDetailEntryAdapter adapter;
    private List<SheetEntry> filteredEntries = new ArrayList<>();
    private List<Food> cachedFoods = new ArrayList<>();

    private TextView textNoMealEntries;
    private RecyclerView recyclerMealEntries;
    private TextView textLoadingMealTotals;
    private TextView textMealCalories;
    private TextView textMealFatCalories;
    private TextView textMealProtein;
    private TextView textMealFiber;
    private BroadcastReceiver foodListChangeReceiver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_detail);

        date = getIntent().getStringExtra(EXTRA_DATE);
        String mealName = getIntent().getStringExtra(EXTRA_MEAL_CATEGORY);

        if (date == null || mealName == null) {
            Log.e(TAG, "onCreate: missing EXTRA_DATE or EXTRA_MEAL_CATEGORY, finishing");
            finish();
            return;
        }

        try {
            mealCategory = MealCategory.valueOf(mealName);
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "onCreate: invalid meal category '" + mealName + "', finishing");
            finish();
            return;
        }

        Log.d(TAG, "onCreate: meal=" + mealCategory.getDisplayLabel() + " date=" + date);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(mealCategory.getDisplayLabel());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        textNoMealEntries = findViewById(R.id.textNoMealEntries);
        recyclerMealEntries = findViewById(R.id.recyclerMealEntries);
        recyclerMealEntries.setLayoutManager(new LinearLayoutManager(this));

        textLoadingMealTotals = findViewById(R.id.textLoadingMealTotals);
        textMealCalories = findViewById(R.id.textMealCalories);
        textMealFatCalories = findViewById(R.id.textMealFatCalories);
        textMealProtein = findViewById(R.id.textMealProtein);
        textMealFiber = findViewById(R.id.textMealFiber);

        adapter = new MealDetailEntryAdapter(new ArrayList<>(), this::onEditClick);
        recyclerMealEntries.setAdapter(adapter);

        setupSwipeToDelete();

        Button btnAddFood = findViewById(R.id.btnMealDetailAddFood);
        btnAddFood.setOnClickListener(v -> {
            Log.d(TAG, "btnAddFood: launching search, meal=" + mealCategory.name()
                    + " credential=" + (MainActivity.sharedCredential != null ? "SET" : "NULL"));
            DashboardActivity.selectedTabName = date;
            Intent addIntent = new Intent(this, MainActivity.class);
            addIntent.putExtra("meal_category", mealCategory.name());
            addIntent.putExtra("finish_after_add", true);
            startActivity(addIntent);
        });

        Button btnCancel = findViewById(R.id.btnMealDetailCancel);
        btnCancel.setOnClickListener(v -> finish());

        loadEntriesAndTotals();
    }

    @Override
    protected void onResume() {
        super.onResume();
        foodListChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                loadEntriesAndTotals();
            }
        };
        registerReceiver(foodListChangeReceiver,
                new IntentFilter(FoodListChangeHandler.ACTION_FOOD_LIST_ITEM_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);
        if (adapter != null) {
            loadEntriesAndTotals();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (foodListChangeReceiver != null) {
            try { unregisterReceiver(foodListChangeReceiver); } catch (IllegalArgumentException ignored) {}
            foodListChangeReceiver = null;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadEntriesAndTotals() {
        Log.d(TAG, "loadEntriesAndTotals: loading from SQLite for " + date);
        textLoadingMealTotals.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                SqliteEntryRepository repo = buildRepo();
                List<SheetEntry> allEntries = repo.getEntries(date);
                List<SheetEntry> mealEntries = allEntries.stream()
                        .filter(e -> e.getMealCategory() == mealCategory)
                        .collect(Collectors.toList());

                List<Food> foods = new SqliteFoodRepository(new FoodListDao(DatabaseProvider.getDatabase(this))).getFoodList();
                DailyTotals totals = MealTotalsService.compute(mealEntries, foods);
                Map<Integer, NutritionPreview> nutritionMap = buildNutritionMap(mealEntries, foods);
                List<Object> grouped = MealDetailEntryAdapter.buildGroupedList(mealEntries);

                Log.d(TAG, "loadEntriesAndTotals: " + mealEntries.size() + " entries for " + mealCategory.getDisplayLabel());

                runOnUiThread(() -> {
                    filteredEntries = mealEntries;
                    cachedFoods = foods;
                    adapter.updateItems(grouped);
                    adapter.setNutritionMap(nutritionMap);
                    bindTotals(totals);
                    textLoadingMealTotals.setVisibility(View.GONE);
                    updateEmptyState();
                });
            } catch (Exception e) {
                Log.e(TAG, "loadEntriesAndTotals: FAILED for " + date, e);
                runOnUiThread(() -> {
                    textLoadingMealTotals.setVisibility(View.GONE);
                    Toast.makeText(MealDetailActivity.this, R.string.error_no_network, Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private Map<Integer, NutritionPreview> buildNutritionMap(
            List<SheetEntry> entries, List<Food> foods) {
        Map<String, Food> foodByName = new HashMap<>();
        for (Food food : foods) {
            foodByName.put(food.getName(), food);
        }

        Map<Integer, NutritionPreview> map = new HashMap<>();
        for (SheetEntry entry : entries) {
            Food food = foodByName.get(entry.getFoodName());
            if (food != null) {
                map.put(entry.getRowIndex(),
                        NutritionCalculator.calculate(food, entry.getServingCount()));
            }
        }
        return map;
    }

    private void bindTotals(DailyTotals totals) {
        textMealCalories.setText(formatValue(totals.getCalories()));
        textMealFatCalories.setText(formatValue(totals.getFatCalories()));

        int proteinGoal = SettingsActivity.getProteinGoal(this);
        long proteinPct = NutritionCalculator.calculatePercentageOfGoal(
                (int) totals.getProtein(), proteinGoal);
        textMealProtein.setText(formatValue(totals.getProtein()) + "g (" + proteinPct + "%)");

        int fiberGoal = SettingsActivity.getFiberGoal(this);
        long fiberPct = NutritionCalculator.calculatePercentageOfGoal(
                (int) totals.getFiber(), fiberGoal);
        textMealFiber.setText(formatValue(totals.getFiber()) + "g (" + fiberPct + "%)");
    }

    private void onEditClick(SheetEntry entry) {
        Log.d(TAG, "onEditClick: editing entry " + entry.getFoodName());
        Intent intent = new Intent(this, EditEntryActivity.class);
        intent.putExtra(EditEntryActivity.EXTRA_DATE, date);
        intent.putExtra(EditEntryActivity.EXTRA_FOOD_NAME, entry.getFoodName());
        intent.putExtra(EditEntryActivity.EXTRA_SERVING_COUNT, entry.getServingCount());
        intent.putExtra(EditEntryActivity.EXTRA_MEAL_CATEGORY, entry.getMealCategory().name());
        intent.putExtra(EditEntryActivity.EXTRA_ROW_INDEX, entry.getRowIndex());
        startActivity(intent);
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback swipeCallback =
                new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public int getSwipeDirs(@NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder) {
                if (adapter.getItemViewType(viewHolder.getAdapterPosition()) == 0) {
                    return 0; // header row — no swipe
                }
                return super.getSwipeDirs(recyclerView, viewHolder);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Object item = adapter.getItem(position);
                if (!(item instanceof SheetEntry)) {
                    adapter.notifyItemChanged(position);
                    return;
                }
                SheetEntry entry = (SheetEntry) item;
                Log.d(TAG, "onSwiped: deleting entry " + entry.getFoodName());
                deleteEntry(entry, position);
            }
        };

        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerMealEntries);
    }

    private void deleteEntry(SheetEntry entry, int adapterPosition) {
        try {
            buildRepo().deleteEntry(date, entry);
            Log.d(TAG, "deleteEntry: deleted " + entry.getFoodName());
            adapter.removeItem(adapterPosition);
            filteredEntries.remove(entry);
            recomputeAndBindTotals();
            publishMealChange(date);
            Toast.makeText(this, R.string.entry_deleted, Toast.LENGTH_SHORT).show();
            updateEmptyState();
        } catch (Exception e) {
            Log.e(TAG, "deleteEntry: FAILED", e);
            adapter.notifyItemChanged(adapterPosition);
            Toast.makeText(this, R.string.sync_failed_toast, Toast.LENGTH_LONG).show();
        }
    }

    private SqliteEntryRepository buildRepo() {
        FoodEntryDao entryDao = new FoodEntryDao(DatabaseProvider.getDatabase(this));
        FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
        return new SqliteEntryRepository(entryDao, foodListDao);
    }

    private void recomputeAndBindTotals() {
        DailyTotals totals = MealTotalsService.compute(filteredEntries, cachedFoods);
        bindTotals(totals);
        Map<Integer, NutritionPreview> nutritionMap = buildNutritionMap(filteredEntries, cachedFoods);
        adapter.setNutritionMap(nutritionMap);
    }

    private void updateEmptyState() {
        if (adapter.getItemCount() == 0) {
            textNoMealEntries.setVisibility(View.VISIBLE);
            recyclerMealEntries.setVisibility(View.GONE);
        } else {
            textNoMealEntries.setVisibility(View.GONE);
            recyclerMealEntries.setVisibility(View.VISIBLE);
        }
    }

    private String formatValue(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    private void publishMealChange(String date) {
        if (MainActivity.sharedCredential == null) return;
        if (!SettingsActivity.isPubSubEnabled(this)) return;
        String installId = InstallationIdProvider.getInstallationId(this);
        com.google.api.services.pubsub.Pubsub pubsub =
                new com.google.api.services.pubsub.Pubsub.Builder(
                        new com.google.api.client.http.javanet.NetHttpTransport(),
                        com.google.api.client.json.gson.GsonFactory.getDefaultInstance(),
                        MainActivity.sharedCredential)
                        .setApplicationName("NutriTrack")
                        .build();
        MealSyncService mealSync = new MealSyncService(
                new PubSubPublisherAdapter(pubsub, PubSubConfig.topicName(), installId),
                installId);
        new Thread(() -> mealSync.notifyChange(date)).start();
    }
}
