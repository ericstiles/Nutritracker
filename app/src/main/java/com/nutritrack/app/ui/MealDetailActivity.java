package com.nutritrack.app.ui;

import android.content.Intent;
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

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.MealDetailEntryAdapter;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SheetsEntryRepository;
import com.nutritrack.app.repository.SheetsFoodRepository;
import com.nutritrack.app.service.MealTotalsService;
import com.nutritrack.app.service.NutritionCalculator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
        if (adapter != null) {
            loadEntriesAndTotals();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadEntriesAndTotals() {
        GoogleAccountCredential credential = MainActivity.sharedCredential;
        if (credential == null) {
            Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
            return;
        }

        textLoadingMealTotals.setVisibility(View.VISIBLE);

        SheetsEntryRepository entryRepo = new SheetsEntryRepository(this, credential);
        SheetsFoodRepository foodRepo = new SheetsFoodRepository(this, credential);

        new Thread(() -> {
            try {
                // Load entries for this date, filtered to the selected meal
                List<SheetEntry> allEntries = entryRepo.getEntries(date);
                List<SheetEntry> mealEntries = allEntries.stream()
                        .filter(e -> e.getMealCategory() == mealCategory)
                        .collect(Collectors.toList());

                // Always refresh food list so nutrition values match current sheet data
                foodRepo.refreshFoodList();
                List<Food> foods = foodRepo.getFoodList();

                final List<Food> resolvedFoods = foods;
                DailyTotals totals = MealTotalsService.compute(mealEntries, resolvedFoods);
                Map<Integer, NutritionPreview> nutritionMap = buildNutritionMap(mealEntries, resolvedFoods);
                List<Object> grouped = MealDetailEntryAdapter.buildGroupedList(mealEntries);

                Log.d(TAG, "loadEntriesAndTotals: " + mealEntries.size()
                        + " entries, " + resolvedFoods.size() + " foods");

                runOnUiThread(() -> {
                    filteredEntries = mealEntries;
                    cachedFoods = resolvedFoods;
                    adapter.updateItems(grouped);
                    adapter.setNutritionMap(nutritionMap);
                    bindTotals(totals);
                    textLoadingMealTotals.setVisibility(View.GONE);
                    updateEmptyState();
                });
            } catch (Exception e) {
                Log.e(TAG, "loadEntriesAndTotals: FAILED", e);
                runOnUiThread(() -> {
                    textLoadingMealTotals.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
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
        GoogleAccountCredential credential = MainActivity.sharedCredential;
        if (credential == null) {
            Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
            adapter.notifyItemChanged(adapterPosition);
            return;
        }

        SheetsEntryRepository repo = new SheetsEntryRepository(this, credential);

        new Thread(() -> {
            try {
                repo.deleteEntry(date, entry);
                Log.d(TAG, "deleteEntry: SUCCESS");
                runOnUiThread(() -> {
                    adapter.removeItem(adapterPosition);
                    filteredEntries.remove(entry);
                    recomputeAndBindTotals();
                    Toast.makeText(this, R.string.entry_deleted, Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                });
            } catch (Exception e) {
                Log.e(TAG, "deleteEntry: FAILED", e);
                runOnUiThread(() -> {
                    adapter.notifyItemChanged(adapterPosition);
                    Toast.makeText(this, R.string.error_delete_offline, Toast.LENGTH_LONG).show();
                });
            }
        }).start();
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
        return String.format("%.1f", value);
    }
}
