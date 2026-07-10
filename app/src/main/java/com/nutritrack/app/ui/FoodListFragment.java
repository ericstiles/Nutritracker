package com.nutritrack.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.EntryListAdapter;
import java.util.ArrayList;

public class FoodListFragment extends Fragment {

    private RecyclerView recyclerView;
    private EntryListAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_food_list, container, false);

        recyclerView = view.findViewById(R.id.recycler_view);
        adapter = new EntryListAdapter(new ArrayList<>(), this::showEditFoodDialog);
        recyclerView.setAdapter(adapter);

        return view;
    }

    private void showEditFoodDialog(Object entry) {
        EditFoodDialog dialog = new EditFoodDialog();
        dialog.show(getParentFragmentManager(), "edit_food_dialog");
    }
}
