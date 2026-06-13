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
import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.FoodSearchAdapter;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.MealQuickPickDao;
import com.nutritrack.app.db.MigrationException;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.repository.SqliteFoodRepository;
import com.nutritrack.app.repository.SqliteQuickPickRepository;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements FoodSearchAdapter.OnFoodSelectedListener {

    public static final String EXTRA_RECIPE_MODE = "recipe_mode";
    static final int REQUEST_ADD_INGREDIENT = 2001;

    private static final String TAG = "MainActivity";
    private static final int RC_REAUTH = 1002;
    static final int RC_FOOD_DETAIL = 2001;

    public static volatile GoogleAccountCredential sharedCredential;

    private boolean finishAfterAdd;
    private boolean recipeMode;

    private SqliteFoodRepository foodRepository;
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
        recipeMode = getIntent().getBooleanExtra(EXTRA_RECIPE_MODE, false);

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

        try {
            FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
            foodRepository = recipeMode
                    ? new SqliteFoodRepository(foodListDao, true)
                    : new SqliteFoodRepository(foodListDao);
        } catch (MigrationException e) {
            Log.e(TAG, "onCreate: database migration failed", e);
            new AlertDialog.Builder(this)
                    .setTitle("App Error")
                    .setMessage("App failed to start. Please reinstall.")
                    .setCancelable(false)
                    .setPositiveButton("Close", (d, w) -> finishAffinity())
                    .show();
            return;
        }
        List<Food> initialFoods = foodRepository.getFoodList();
        Log.d(TAG, "onCreate: initial food list size from database=" + initialFoods.size());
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

        List<String> names = new SqliteQuickPickRepository(
                new MealQuickPickDao(DatabaseProvider.getDatabase(this)))
                .getQuickPicksForMeal(activeMealCategory);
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
        List<Food> foods = foodRepository.getFoodList();
        Log.d(TAG, "loadFoodList: loaded " + foods.size() + " foods from database");
        textLoading.setVisibility(View.GONE);
        adapter.updateFoods(foods);
        buildSuggestionRow(foods);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (recipeMode && requestCode == REQUEST_ADD_INGREDIENT && resultCode == RESULT_OK) {
            setResult(RESULT_OK, data);
            finish();
            return;
        }
        if (requestCode == RC_FOOD_DETAIL && resultCode == RESULT_OK && finishAfterAdd) {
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
        if (recipeMode) {
            intent.putExtra(FoodDetailActivity.EXTRA_RECIPE_MODE, true);
            startActivityForResult(intent, REQUEST_ADD_INGREDIENT);
        } else {
            String mealCategory = getIntent().getStringExtra("meal_category");
            if (mealCategory != null) {
                intent.putExtra("meal_category", mealCategory);
            }
            startActivityForResult(intent, RC_FOOD_DETAIL);
        }
    }
}
