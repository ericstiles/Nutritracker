package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException;
import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.FoodSearchAdapter;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.service.MealSuggestions;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements FoodSearchAdapter.OnFoodSelectedListener {

    private static final String TAG = "MainActivity";
    private static final int RC_REAUTH = 1002;
    static final int RC_FOOD_DETAIL = 2001;

    static GoogleAccountCredential sharedCredential;

    private boolean finishAfterAdd;

    private SheetsFoodRepository foodRepository;
    FoodSearchAdapter adapter;

    private EditText editSearch;
    private RecyclerView recyclerFoods;
    private TextView textNoResults;
    private TextView textLoading;
    private LinearLayout layoutSuggestions;

    private MealCategory activeMealCategory;
    private List<String> filteredSuggestions = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: starting search screen");

        GoogleAccountCredential credential = sharedCredential;
        if (credential == null) {
            Log.e(TAG, "onCreate: no credential available, redirecting to sign-in");
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        finishAfterAdd = getIntent().getBooleanExtra("finish_after_add", false);

        setContentView(R.layout.activity_main);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        editSearch = findViewById(R.id.editSearch);
        recyclerFoods = findViewById(R.id.recyclerFoods);
        textNoResults = findViewById(R.id.textNoResults);
        textLoading = findViewById(R.id.textLoading);
        layoutSuggestions = findViewById(R.id.layoutSuggestions);

        String mealCategoryExtra = getIntent().getStringExtra("meal_category");
        activeMealCategory = parseMealCategory(mealCategoryExtra);

        Button btnCancel = findViewById(R.id.btnCancel);
        btnCancel.setOnClickListener(v -> {
            Log.d(TAG, "btnCancel: returning to dashboard");
            finish();
        });

        foodRepository = new SheetsFoodRepository(this, credential);
        List<Food> initialFoods = foodRepository.getFoodList();
        Log.d(TAG, "onCreate: initial food list size from cache=" + initialFoods.size());
        adapter = new FoodSearchAdapter(initialFoods, this);

        recyclerFoods.setLayoutManager(new LinearLayoutManager(this));
        recyclerFoods.setAdapter(adapter);

        buildSuggestionRow(initialFoods);

        editSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                String foodName = editSearch.getText().toString().trim();
                if (!foodName.isEmpty()) {
                    Log.d(TAG, "onEditorAction: enter pressed with text '" + foodName + "'");
                    showAddCustomFoodDialog(foodName);
                    return true;
                }
            }
            return false;
        });

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                Log.d(TAG, "onTextChanged: query='" + query + "' allFoodsSize=" + foodRepository.getFoodList().size());
                adapter.filter(query);
                Log.d(TAG, "onTextChanged: after filter, itemCount=" + adapter.getItemCount());
                updateEmptyState(query);
                updateSuggestionsVisibility(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        loadFoodList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: clearing search field");
        editSearch.setText("");
        if (adapter != null) {
            adapter.filter("");
        }
        // editSearch.setText("") fires onTextChanged → updateSuggestionsVisibility("") → restores visibility
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private MealCategory parseMealCategory(String extra) {
        if (extra == null) return null;
        try {
            return MealCategory.valueOf(extra);
        } catch (IllegalArgumentException e) {
            return MealCategory.fromDisplayLabel(extra);
        }
    }

    private void buildSuggestionRow(List<Food> foodList) {
        if (activeMealCategory == null) {
            layoutSuggestions.setVisibility(View.GONE);
            return;
        }

        List<String> names = MealSuggestions.getSuggestionsForCategory(activeMealCategory);
        filteredSuggestions = filterSuggestionsAgainstFoodList(names, foodList);

        if (filteredSuggestions.isEmpty()) {
            layoutSuggestions.setVisibility(View.GONE);
            return;
        }

        layoutSuggestions.removeAllViews();
        for (String name : filteredSuggestions) {
            Button btn = new Button(this);
            btn.setText(name);
            btn.setOnClickListener(v -> onSuggestionTapped(name));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 4);
            btn.setLayoutParams(params);
            layoutSuggestions.addView(btn);
        }

        layoutSuggestions.setVisibility(View.VISIBLE);
        Log.d(TAG, "buildSuggestionRow: showing " + filteredSuggestions.size()
                + " suggestions for " + activeMealCategory.getDisplayLabel());
    }

    private List<String> filterSuggestionsAgainstFoodList(List<String> names, List<Food> foodList) {
        List<String> result = new ArrayList<>();
        for (String name : names) {
            for (Food food : foodList) {
                if (food.getName().equalsIgnoreCase(name)) {
                    result.add(name);
                    break;
                }
            }
        }
        return result;
    }

    private void updateSuggestionsVisibility(String query) {
        if (query.isEmpty() && !filteredSuggestions.isEmpty()) {
            layoutSuggestions.setVisibility(View.VISIBLE);
        } else {
            layoutSuggestions.setVisibility(View.GONE);
        }
    }

    private void onSuggestionTapped(String foodName) {
        Log.d(TAG, "onSuggestionTapped: '" + foodName + "'");
        List<Food> foods = foodRepository.getFoodList();
        for (Food food : foods) {
            if (food.getName().equalsIgnoreCase(foodName)) {
                onFoodSelected(food);
                return;
            }
        }
        Log.w(TAG, "onSuggestionTapped: '" + foodName + "' not found in food list, ignoring");
    }

    private void updateEmptyState(String query) {
        if (query.isEmpty()) {
            textNoResults.setVisibility(View.GONE);
            recyclerFoods.setVisibility(View.VISIBLE);
        } else if (adapter.getItemCount() == 0) {
            textNoResults.setVisibility(View.VISIBLE);
            recyclerFoods.setVisibility(View.GONE);
        } else {
            textNoResults.setVisibility(View.GONE);
            recyclerFoods.setVisibility(View.VISIBLE);
        }
    }

    private void loadFoodList() {
        Log.d(TAG, "loadFoodList: starting food list refresh, spreadsheetId="
                + com.nutritrack.app.ui.SettingsActivity.getSpreadsheetId(this));
        textLoading.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                foodRepository.refreshFoodList();
                List<Food> foods = foodRepository.getFoodList();
                Log.d(TAG, "loadFoodList: SUCCESS, loaded " + foods.size() + " foods");
                runOnUiThread(() -> {
                    textLoading.setVisibility(View.GONE);
                    adapter.updateFoods(foods);
                    buildSuggestionRow(foods);
                    Log.d(TAG, "loadFoodList: adapter updated, itemCount=" + adapter.getItemCount()
                            + " currentQuery='" + editSearch.getText().toString().trim() + "'");
                });
            } catch (UserRecoverableAuthIOException e) {
                Log.w(TAG, "loadFoodList: token expired, prompting re-auth", e);
                runOnUiThread(() -> {
                    textLoading.setVisibility(View.GONE);
                    startActivityForResult(e.getIntent(), RC_REAUTH);
                });
            } catch (Exception e) {
                Log.e(TAG, "loadFoodList: FAILED", e);
                runOnUiThread(() -> {
                    textLoading.setVisibility(View.GONE);
                    if (foodRepository.getFoodList().isEmpty()) {
                        Toast.makeText(MainActivity.this,
                                R.string.error_no_network, Toast.LENGTH_LONG).show();
                    } else {
                        Log.d(TAG, "loadFoodList: using " + foodRepository.getFoodList().size() + " cached foods");
                    }
                });
            }
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == RC_REAUTH && resultCode == RESULT_OK) {
            Log.d(TAG, "onActivityResult: re-auth success, reloading food list");
            loadFoodList();
        } else if (requestCode == RC_FOOD_DETAIL && resultCode == RESULT_OK && finishAfterAdd) {
            finish();
        }
    }

    private void showAddCustomFoodDialog(String foodName) {
        new AlertDialog.Builder(this)
                .setTitle("Add Custom Food")
                .setMessage("\"" + foodName + "\" is not in the food list. Add it anyway?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    Log.d(TAG, "showAddCustomFoodDialog: user confirmed adding '" + foodName + "'");
                    Food customFood = new Food(foodName, 1.0, "serving", 0, 0, 0, 0, 0);
                    onFoodSelected(customFood);
                })
                .setNegativeButton("No", (dialog, which) -> {
                    Log.d(TAG, "showAddCustomFoodDialog: user cancelled");
                    dialog.dismiss();
                })
                .show();
    }

    @Override
    public void onFoodSelected(Food food) {
        Intent intent = new Intent(this, FoodDetailActivity.class);
        intent.putExtra("food_json", new Gson().toJson(food));
        String mealCategory = getIntent().getStringExtra("meal_category");
        if (mealCategory != null) {
            intent.putExtra("meal_category", mealCategory);
        }
        startActivityForResult(intent, RC_FOOD_DETAIL);
    }
}
