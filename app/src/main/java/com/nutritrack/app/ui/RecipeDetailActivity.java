package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.RecipeDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.model.RecipeIngredient;
import com.nutritrack.app.repository.RecipeRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    static final String EXTRA_RECIPE_ID = "recipe_id";
    static final String EXTRA_RECIPE_MODE = "recipe_mode";
    static final String EXTRA_FOOD_NAME = "food_name";
    static final String EXTRA_SERVING_COUNT = "serving_count";
    static final int REQUEST_ADD_INGREDIENT = 2001;

    private static final double MIN_SERVINGS = 0.25;
    private static final double STEP = 0.25;

    private EditText editRecipeName;
    private TextView textNutritionPreview;
    private RecyclerView recyclerIngredients;
    private Button btnAddIngredient;
    private Button btnSaveRecipe;

    private final List<RecipeIngredient> ingredients = new ArrayList<>();
    private RecipeIngredientAdapter adapter;
    private RecipeRepository recipeRepository;

    private boolean isEditMode;
    private int recipeId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
        RecipeDao recipeDao = new RecipeDao(DatabaseProvider.getDatabase(this));
        recipeRepository = new RecipeRepository(foodListDao, recipeDao);

        editRecipeName = findViewById(R.id.editRecipeName);
        textNutritionPreview = findViewById(R.id.textNutritionPreview);
        recyclerIngredients = findViewById(R.id.recyclerIngredients);
        btnAddIngredient = findViewById(R.id.btnAddIngredient);
        btnSaveRecipe = findViewById(R.id.btnSaveRecipe);

        recipeId = getIntent().getIntExtra(EXTRA_RECIPE_ID, -1);
        isEditMode = recipeId != -1;

        adapter = new RecipeIngredientAdapter(ingredients, this::onIngredientTapped);
        recyclerIngredients.setLayoutManager(new LinearLayoutManager(this));
        recyclerIngredients.setAdapter(adapter);

        setupSwipeToDismiss();

        if (isEditMode) {
            setTitle(R.string.title_recipes);
            loadExistingRecipe();
            btnSaveRecipe.setEnabled(true);
        } else {
            setTitle(R.string.title_recipes);
            btnSaveRecipe.setEnabled(false);
            editRecipeName.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void afterTextChanged(Editable s) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    updateSaveButtonState();
                }
            });
        }

        btnAddIngredient.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.putExtra(EXTRA_RECIPE_MODE, true);
            startActivityForResult(intent, REQUEST_ADD_INGREDIENT);
        });

        btnSaveRecipe.setOnClickListener(v -> saveRecipe());
    }

    static double parseServings(String raw) {
        if (raw == null || raw.isEmpty()) {
            throw new IllegalArgumentException("Servings field is empty");
        }
        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Servings is not a valid number: " + raw);
        }
        if (value < MIN_SERVINGS) {
            throw new IllegalArgumentException("Servings below minimum: " + value);
        }
        return value;
    }

    private void loadExistingRecipe() {
        FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
        Food recipe = foodListDao.findByName(findRecipeNameById(recipeId));
        if (recipe != null) {
            editRecipeName.setText(recipe.getName());
        }
        int oldSize = ingredients.size();
        ingredients.clear();
        ingredients.addAll(recipeRepository.getRecipeIngredients(recipeId));
        if (oldSize > 0) adapter.notifyItemRangeRemoved(0, oldSize);
        if (!ingredients.isEmpty()) adapter.notifyItemRangeInserted(0, ingredients.size());
        updateNutritionPreview();
    }

    private String findRecipeNameById(int id) {
        android.database.Cursor c = DatabaseProvider.getDatabase(this)
                .rawQuery("SELECT name FROM food_list WHERE id=?", new String[]{String.valueOf(id)});
        try {
            if (c.moveToFirst()) return c.getString(0);
        } finally {
            c.close();
        }
        return "";
    }

    private void setupSwipeToDismiss() {
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@androidx.annotation.NonNull RecyclerView rv,
                                  @androidx.annotation.NonNull RecyclerView.ViewHolder vh,
                                  @androidx.annotation.NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@androidx.annotation.NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int pos = viewHolder.getAdapterPosition();
                ingredients.remove(pos);
                adapter.notifyItemRemoved(pos);
                updateNutritionPreview();
                if (!isEditMode) updateSaveButtonState();
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerIngredients);
    }

    private void onIngredientTapped(int position, RecipeIngredient ingredient) {
        View dialogView = getLayoutInflater().inflate(android.R.layout.simple_list_item_1, null);
        EditText editText = new EditText(this);
        editText.setText(String.valueOf(ingredient.getServingCount()));
        editText.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_edit_serving_title) + " — " + ingredient.getFood().getName())
                .setView(editText)
                .setPositiveButton("Save", (dialog, which) -> {
                    try {
                        double servings = parseServings(editText.getText().toString().trim());
                        ingredients.set(position, new RecipeIngredient(ingredient.getFood(), servings));
                        adapter.notifyItemChanged(position);
                        updateNutritionPreview();
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(this, R.string.error_invalid_serving, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null);

        builder.show();
    }

    private void updateNutritionPreview() {
        double calories = RecipeRepository.aggregateCalories(ingredients);
        double protein = RecipeRepository.aggregateProtein(ingredients);
        double fiber = RecipeRepository.aggregateFiber(ingredients);
        double carbs = RecipeRepository.aggregateNetCarbs(ingredients);
        textNutritionPreview.setText(String.format(Locale.US,
                "Cal: %.0f  Prot: %.1fg  Fiber: %.1fg  Carbs: %.1fg",
                calories, protein, fiber, carbs));
    }

    private void updateSaveButtonState() {
        String name = editRecipeName.getText().toString().trim();
        btnSaveRecipe.setEnabled(!name.isEmpty() && !ingredients.isEmpty());
    }

    private void saveRecipe() {
        String name = editRecipeName.getText().toString().trim();
        if (name.isEmpty()) {
            editRecipeName.setError(getString(R.string.error_recipe_name_empty));
            return;
        }
        if (ingredients.isEmpty()) {
            Toast.makeText(this, R.string.error_recipe_no_ingredients, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            if (isEditMode) {
                recipeRepository.updateRecipe(recipeId, name, ingredients);
            } else {
                recipeRepository.createRecipe(name, ingredients);
            }
            finish();
        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ADD_INGREDIENT && resultCode == RESULT_OK && data != null) {
            String foodName = data.getStringExtra(EXTRA_FOOD_NAME);
            double servingCount = data.getDoubleExtra(EXTRA_SERVING_COUNT, 1.0);
            if (foodName != null) {
                FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
                Food food = foodListDao.findByName(foodName);
                if (food != null) {
                    ingredients.add(new RecipeIngredient(food, servingCount));
                    adapter.notifyItemInserted(ingredients.size() - 1);
                    updateNutritionPreview();
                    if (!isEditMode) updateSaveButtonState();
                }
            }
        }
    }
}
