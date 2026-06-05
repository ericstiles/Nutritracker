package com.nutritrack.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.model.Food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class FoodSearchAdapter extends RecyclerView.Adapter<FoodSearchAdapter.FoodViewHolder> {

    public interface OnFoodSelectedListener {
        void onFoodSelected(Food food);
    }

    private List<Food> allFoods;
    private List<Food> filteredFoods;
    private String lastQuery = "";
    private OnFoodSelectedListener listener;

    public FoodSearchAdapter(List<Food> foods, OnFoodSelectedListener listener) {
        this.allFoods = foods;
        this.filteredFoods = new ArrayList<>();
        this.listener = listener;
    }

    public void updateFoods(List<Food> foods) {
        int oldSize = filteredFoods.size();
        this.allFoods = foods;
        this.filteredFoods = filterFoods(allFoods, lastQuery);
        if (oldSize > 0) notifyItemRangeRemoved(0, oldSize);
        if (!filteredFoods.isEmpty()) notifyItemRangeInserted(0, filteredFoods.size());
    }

    public void filter(String query) {
        int oldSize = filteredFoods.size();
        this.lastQuery = (query != null) ? query : "";
        filteredFoods = filterFoods(allFoods, lastQuery);
        if (oldSize > 0) notifyItemRangeRemoved(0, oldSize);
        if (!filteredFoods.isEmpty()) notifyItemRangeInserted(0, filteredFoods.size());
    }

    public static List<Food> filterFoods(List<Food> foods, String query) {
        if (query == null || query.trim().isEmpty()) {
            return Collections.emptyList();
        }

        String lowerQuery = query.toLowerCase(Locale.US);
        List<Food> result = new ArrayList<>();
        for (Food food : foods) {
            if (food.getName().toLowerCase(Locale.US).contains(lowerQuery)) {
                result.add(food);
            }
        }
        return result;
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        Food food = filteredFoods.get(position);
        holder.bind(food);
    }

    @Override
    public int getItemCount() {
        return filteredFoods.size();
    }

    class FoodViewHolder extends RecyclerView.ViewHolder {
        private final TextView textFoodName;
        private final TextView textServingInfo;

        FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            textFoodName = itemView.findViewById(R.id.textFoodName);
            textServingInfo = itemView.findViewById(R.id.textServingInfo);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onFoodSelected(filteredFoods.get(position));
                }
            });
        }

        void bind(Food food) {
            textFoodName.setText(food.getName());
            textServingInfo.setText(food.getServingSize() + " " + food.getServingUnit());
        }
    }
}
