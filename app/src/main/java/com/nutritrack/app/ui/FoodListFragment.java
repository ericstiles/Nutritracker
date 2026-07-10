package com.nutritrack.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.nutritrack.app.R;
import com.nutritrack.app.adapter.EntryListAdapter;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SqliteFoodListRepository;

import java.util.ArrayList;
import java.util.List;

public class FoodListFragment extends Fragment {

    private RecyclerView recyclerView;
    private EntryListAdapter adapter;
    private SqliteFoodListRepository foodListRepository;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_food_list, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        adapter = new EntryListAdapter(new ArrayList<>(), this::showEditFoodDialog);
        recyclerView.setAdapter(adapter);

        // Initialize the repository
        foodListRepository = new SqliteFoodListRepository(requireContext());

        // Load data into the adapter
        loadFoodData();

        return view;
    }

    private void loadFoodData() {
        new Thread(() -> {
            // Fetch food items from the repository
            List<SheetEntry> foodItems = foodListRepository.getAllFoodsAsSheetEntries(); // Assuming you have a method to convert Food objects to SheetEntry

            // Update the adapter with the fetched data on the main thread
            requireActivity().runOnUiThread(() -> {
                adapter.updateItems(foodItems);
            });
        }).start();
    }

    private void showEditFoodDialog(Object entry) {
        if (entry instanceof SheetEntry) {
            SheetEntry sheetEntry = (SheetEntry) entry;
            EditFoodDialog dialog = new EditFoodDialog();
            dialog.setSheetEntry(sheetEntry);
            dialog.show(getParentFragmentManager(), "edit_food_dialog");
        }
    }
}
