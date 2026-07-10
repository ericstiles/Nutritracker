package com.nutritrack.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.fragment.app.DialogFragment;
import com.nutritrack.app.R;

public class EditFoodDialogFragment extends DialogFragment {

    private EditText foodNameEditText;
    private EditText servingsEditText;
    private EditText nutritionEditText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_edit_food, container, false);

        foodNameEditText = view.findViewById(R.id.editFoodName);
        servingsEditText = view.findViewById(R.id.editServings);
        nutritionEditText = view.findViewById(R.id.editNutrition);

        return view;
    }

    // You can add methods to handle data input and validation here.

}
