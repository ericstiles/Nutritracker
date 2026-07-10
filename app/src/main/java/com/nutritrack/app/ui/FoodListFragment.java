package com.nutritrack.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.EntryListAdapter;
import com.nutritrack.app.model.FoodListCache;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;
import java.util.ArrayList;
import java.util.List;

public class FoodListFragment extends Fragment {

    private RecyclerView recyclerView;
    private EntryListAdapter adapter;
    private List<Object> entries = new ArrayList<>();

    @Override
    public void onCreate(Bundle savedInstanceState) {super.onCreate(savedInstanceState);}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_food_list, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        adapter = new EntryListAdapter(entries, null);
        recyclerView.setAdapter(adapter);

        setHasOptionsMenu(true);
        return view;
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNullMenuInflater inflater) {
        inflater.inflate(R.menu.food_list_menu, menu);
    }

    @Override
    public boolean onOptionsMenuItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_edit) {
            // Handle edit action here
            return true;
        } else if (item.getItemId() == R.id.action_delete) {
            // Handle delete action here
            return true;
        }
        return super.onOptionsMenuItemSelected(item);
    }

    public void loadFoodList() {
        entries.clear();
        List<SheetEntry> sheetEntries = FoodListCache.load().getEntries();
        MealCategory breakfast = MealCategory.BREAKFAST;
        MealCategory lunch = MealCategory.LUNCH;
        MealCategory dinner = MealCategory.DINNER;
        MealCategory snack = MealCategory.SNACK;

        entries.add(breakfast);
        List<SheetEntry> breakfastEntries = new ArrayList<>();
        for (SheetEntry entry : sheetEntries) {
            if (entry.getMealCategory() == breakfast) {
                breakfastEntries.add(entry);
            }
        }
        entries.addAll(breakfastEntries);

        entries.add(lunch);
        List<SheetEntry> lunchEntries = new ArrayList<>();
        for (SheetEntry entry : sheetEntries) {
            if (entry.getMealCategory() == lunch) {
                lunchEntries.add(entry);
            }
        }
        entries.addAll(lunchEntries);

        entries.add(dinner);
        List<SheetEntry> dinnerEntries = new ArrayList<>();
        for (SheetEntry entry : sheetEntries) {
            if (entry.getMealCategory() == dinner) {
                dinnerEntries.add(entry);
            }
        }
        entries.addAll(dinnerEntries);

        entries.add(snack);
        List<SheetEntry> snackEntries = new ArrayList<>();
        for (SheetEntry entry : sheetEntries) {
            if (entry.getMealCategory() == snack) {
                snackEntries.add(entry);
            }
        }
        entries.addAll(snackEntries);

        adapter.updateItems(entries);
    }

    @Override
    public void onResume() {
        super.onResume();
        ((AppCompatActivity) requireActivity()).getSupportActionBar().show();
        loadFoodList();
    }
}
