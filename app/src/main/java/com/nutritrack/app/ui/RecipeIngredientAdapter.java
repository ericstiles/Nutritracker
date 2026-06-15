package com.nutritrack.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.model.RecipeIngredient;

import java.util.List;
import java.util.Locale;

public class RecipeIngredientAdapter extends RecyclerView.Adapter<RecipeIngredientAdapter.ViewHolder> {

    interface OnIngredientTapListener {
        void onTap(int position, RecipeIngredient ingredient);
    }

    private final List<RecipeIngredient> ingredients;
    private final OnIngredientTapListener tapListener;

    RecipeIngredientAdapter(List<RecipeIngredient> ingredients, OnIngredientTapListener tapListener) {
        this.ingredients = ingredients;
        this.tapListener = tapListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_ingredient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecipeIngredient ri = ingredients.get(position);
        holder.textServings.setText(String.format(Locale.US, "%.2f srv", ri.getServingCount()));
        if (ri.isDeleted()) {
            holder.textName.setText(ri.getIngredientName() + " (deleted)");
            holder.itemView.setOnClickListener(null);
        } else {
            holder.textName.setText(ri.getFood().getName());
            holder.itemView.setOnClickListener(v -> tapListener.onTap(holder.getAdapterPosition(), ri));
        }
    }

    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textServings;

        ViewHolder(View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textIngredientName);
            textServings = itemView.findViewById(R.id.textIngredientServings);
        }
    }
}
