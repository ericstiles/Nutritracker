package com.nutritrack.app.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.fragment.app.DialogFragment;

public class EditFoodDialog extends DialogFragment {

    private EditText nameEditText;
    private EditText servingsEditText;
    private EditText nutritionEditText;

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_edit_food, null);

        nameEditText = view.findViewById(R.id.edit_food_name);
        servingsEditText = view.findViewById(R.id.edit_food_servings);
        nutritionEditText = view.findViewById(R.id.edit_food_nutrition);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        builder.setView(view)
                .setTitle("Edit Food")
                .setPositiveButton("Save", (dialog, id) -> {
                    // Handle save logic here
                })
                .setNegativeButton("Cancel", (dialog, id) -> {
                    // Handle cancel logic here
                });

        return builder.create();
    }
}
