package com.nutritrack.app.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.NutritionPreview;
import com.nutritrack.app.model.SheetEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MealDetailEntryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_ENTRY = 1;

    public interface OnEditClickListener {
        void onEditClick(SheetEntry entry);
    }

    private final List<Object> items;
    private final OnEditClickListener listener;
    private Map<Integer, NutritionPreview> nutritionMap;

    public MealDetailEntryAdapter(List<Object> items, OnEditClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    public void updateItems(List<Object> newItems) {
        int oldSize = items.size();
        items.clear();
        items.addAll(newItems);
        if (oldSize > 0) notifyItemRangeRemoved(0, oldSize);
        if (!items.isEmpty()) notifyItemRangeInserted(0, items.size());
    }

    public void setNutritionMap(Map<Integer, NutritionPreview> map) {
        this.nutritionMap = map;
        notifyItemRangeChanged(0, items.size());
    }

    public Object getItem(int position) {
        return items.get(position);
    }

    public void removeItem(int position) {
        items.remove(position);
        notifyItemRemoved(position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof MealCategory ? VIEW_TYPE_HEADER : VIEW_TYPE_ENTRY;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == VIEW_TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_meal_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_meal_entry, parent, false);
            return new EntryViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            MealCategory category = (MealCategory) items.get(position);
            ((HeaderViewHolder) holder).bind(category);
        } else if (holder instanceof EntryViewHolder) {
            SheetEntry entry = (SheetEntry) items.get(position);
            NutritionPreview nutrition = nutritionMap != null
                    ? nutritionMap.get(entry.getRowIndex())
                    : null;
            ((EntryViewHolder) holder).bind(entry, nutrition, listener);
        }
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private final TextView textMealHeader;

        HeaderViewHolder(View itemView) {
            super(itemView);
            textMealHeader = itemView.findViewById(R.id.textMealHeader);
        }

        void bind(MealCategory category) {
            textMealHeader.setText(category.getDisplayLabel());
        }
    }

    static class EntryViewHolder extends RecyclerView.ViewHolder {
        private final TextView textFoodName;
        private final TextView textServingCount;
        private final TextView textNutrition;
        private final ImageButton btnEdit;

        EntryViewHolder(View itemView) {
            super(itemView);
            textFoodName = itemView.findViewById(R.id.textMealEntryFoodName);
            textServingCount = itemView.findViewById(R.id.textMealEntryServingCount);
            textNutrition = itemView.findViewById(R.id.textMealEntryNutrition);
            btnEdit = itemView.findViewById(R.id.btnMealEditEntry);
        }

        void bind(SheetEntry entry, NutritionPreview nutrition, OnEditClickListener listener) {
            textFoodName.setText(entry.getFoodName());
            textServingCount.setText("Servings: " + entry.getServingCount());

            if (nutrition != null) {
                textNutrition.setText(
                        "Cal: " + formatValue(nutrition.getCalories())
                        + "  |  Protein: " + formatValue(nutrition.getProtein()) + "g"
                        + "  |  Fiber: " + formatValue(nutrition.getFiber()) + "g");
                textNutrition.setVisibility(View.VISIBLE);
            } else {
                textNutrition.setVisibility(View.GONE);
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(entry);
                }
            });
        }

        private String formatValue(double value) {
            return String.format(Locale.US, "%.1f", value);
        }
    }

    public static List<Object> buildGroupedList(List<SheetEntry> entries) {
        List<Object> items = new ArrayList<>();
        MealCategory currentCategory = null;
        for (SheetEntry entry : entries) {
            if (entry.getMealCategory() != currentCategory) {
                currentCategory = entry.getMealCategory();
                items.add(currentCategory);
            }
            items.add(entry);
        }
        return items;
    }
}
