package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.RecipeDao;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.repository.RecipeRepository;

import java.util.ArrayList;
import java.util.List;

public class RecipeListActivity extends AppCompatActivity {

    private RecyclerView recyclerRecipes;
    private TextView textEmptyRecipes;
    private RecipeListAdapter adapter;
    private final List<Food> recipes = new ArrayList<>();
    private RecipeRepository recipeRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_list);
        setTitle(R.string.title_recipes);

        FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
        RecipeDao recipeDao = new RecipeDao(DatabaseProvider.getDatabase(this));
        recipeRepository = new RecipeRepository(foodListDao, recipeDao);

        recyclerRecipes = findViewById(R.id.recyclerRecipes);
        textEmptyRecipes = findViewById(R.id.textEmptyRecipes);

        adapter = new RecipeListAdapter(recipes, recipe -> {
            int recipeId = getIdByName(recipe.getName());
            Intent intent = new Intent(this, RecipeDetailActivity.class);
            intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipeId);
            startActivity(intent);
        });
        recyclerRecipes.setLayoutManager(new LinearLayoutManager(this));
        recyclerRecipes.setAdapter(adapter);

        setupSwipeToDelete();

        FloatingActionButton fab = findViewById(R.id.fabNewRecipe);
        fab.setOnClickListener(v -> startActivity(new Intent(this, RecipeDetailActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecipes();
    }

    private void loadRecipes() {
        int oldSize = recipes.size();
        recipes.clear();
        recipes.addAll(recipeRepository.getRecipes());
        if (oldSize > 0) adapter.notifyItemRangeRemoved(0, oldSize);
        if (!recipes.isEmpty()) adapter.notifyItemRangeInserted(0, recipes.size());
        boolean empty = recipes.isEmpty();
        recyclerRecipes.setVisibility(empty ? View.GONE : View.VISIBLE);
        textEmptyRecipes.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    private void setupSwipeToDelete() {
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
                Food recipe = recipes.get(pos);
                // Restore item while dialog is shown
                adapter.notifyItemChanged(pos);
                showDeleteConfirmation(recipe);
            }
        };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerRecipes);
    }

    private void showDeleteConfirmation(Food recipe) {
        String message = getString(R.string.dialog_delete_recipe_message, recipe.getName());
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_recipe_title)
                .setMessage(message)
                .setPositiveButton(R.string.btn_delete_confirm, (dialog, which) -> {
                    int id = getIdByName(recipe.getName());
                    if (id != -1) {
                        recipeRepository.deleteRecipe(id);
                    }
                    loadRecipes();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private int getIdByName(String name) {
        android.database.Cursor c = DatabaseProvider.getDatabase(this)
                .rawQuery("SELECT id FROM food_list WHERE name=?", new String[]{name});
        try {
            if (c.moveToFirst()) return c.getInt(0);
        } finally {
            c.close();
        }
        return -1;
    }
}
