package com.nutritrack.app.ui;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;

import androidx.fragment.app.DialogFragment;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;

@RunWith(AndroidJUnit4.class)
public class EditFoodDialogFragmentTest {

    private EditFoodDialogFragment dialogFragment;

    @Before
    public void setUp() {
        dialogFragment = new EditFoodDialogFragment();
    }

    @Test
    public void testOnCreateView_inflatesLayout() {
        // Given
        Bundle args = new Bundle();

        // When
        View view = dialogFragment.onCreateView(LayoutInflater.from(Robolectric.application),
                null, args);

        // Then
        assertNotNull(view);
        EditText foodNameEditText = view.findViewById(R.id.editFoodName);
        EditText servingsEditText = view.findViewById(R.id.editServings);
        EditText nutritionEditText = view.findViewById(R.id.editNutrition);

        assertNotNull(foodNameEditText);
        assertNotNull(servingsEditText);
        assertNotNull(nutritionEditText);
    }

    // Add more tests to verify functionality, such as:
    // - Input validation
    // - Data saving/handling
    // - Interaction with other components

}