package com.nutritrack.app.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.EditText;
import androidx.fragment.app.DialogFragment;
import com.nutritrack.app.R;

public class EditFoodDialog extends DialogFragment {

    private String foodName;
    private double servingCount;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        android.view.View view = inflater.inflate(R.layout.dialog_edit_food, null);

        EditText foodNameEditText = view.findViewById(R.id.editTextFoodName);
        EditText servingCountEditText = view.findViewById(R.id.editTextServingCount);

        if (getArguments() != null) {
            foodName = getArguments().getString("food_name", "");
            servingCount = getArguments().getDouble("serving_count", 0.0);

            foodNameEditText.setText(foodName);
            servingCountEditText.setText(String.valueOf(servingCount));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newFoodName = foodNameEditText.getText().toString();
                    String servingCountStr = servingCountEditText.getText().toString();

                    if (newFoodName == null || newFoodName.trim().isEmpty() || servingCountStr == null || servingCountStr.trim().isEmpty()) {
                        // Handle empty input fields - show an error message or prevent saving.
                        return;
                    }

                    try {
                        double newServingCount = Double.parseDouble(servingCountStr);
                        ((OnEditFoodListener) getActivity()).onEditFood(newFoodName, newServingCount);
                    } catch (NumberFormatException e) {
                        // Handle invalid number format - show an error message.
                        return;
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) -> {});

        return builder.create();
    }

    public interface OnEditFoodListener {
        void onEditFood(String foodName, double servingCount);
    }
}