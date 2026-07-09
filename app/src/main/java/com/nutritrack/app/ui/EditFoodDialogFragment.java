package com.nutritrack.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.fragment.app.DialogFragment;
import com.nutritrack.app.R;

public class EditFoodDialogFragment extends DialogFragment {

    private EditText nameEditText;
    private EditText servingsEditText;
    private EditText nutritionEditText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_edit_food_dialog, container, false);

        nameEditText = view.findViewById(R.id.editFoodName);
        servingsEditText = view.findViewById(R.id.editServings);
        nutritionEditText = view.findViewById(R.id.editNutrition);

        return view;
    }

    public void setInitialValues(String name, double servings, String nutrition) {
        nameEditText.setText(name);
        servingsEditText.setText(String.valueOf(servings));
        nutritionEditText.setText(nutrition);
    }

    public String getName() {
        return nameEditText.getText().toString();
    }

    public double getServings() {
        try {
            return Double.parseDouble(servingsEditText.getText().toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public String getNutrition() {
        return nutritionEditText.getText().toString();
    }
}
