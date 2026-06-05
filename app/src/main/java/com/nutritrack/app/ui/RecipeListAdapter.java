package com.nutritrack.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.model.Food;

import java.util.List;
import java.util.Locale;

public class RecipeListAdapter extends RecyclerView.Adapter<RecipeListAdapter.ViewHolder> {

    interface OnRecipeTapListener {
        void onTap(Food recipe);
    }

    private final List<Food> recipes;
    private final OnRecipeTapListener tapListener;

    RecipeListAdapter(List<Food> recipes, OnRecipeTapListener tapListener) {
        this.recipes = recipes;
        this.tapListener = tapListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Food recipe = recipes.get(position);
        holder.textName.setText(recipe.getName());
        holder.textCalories.setText(String.format(Locale.US, "%.0f cal", recipe.getCalories()));
        holder.itemView.setOnClickListener(v -> tapListener.onTap(recipe));
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textCalories;

        ViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textRecipeName);
            textCalories = itemView.findViewById(R.id.textRecipeCalories);
        }
    }
}
