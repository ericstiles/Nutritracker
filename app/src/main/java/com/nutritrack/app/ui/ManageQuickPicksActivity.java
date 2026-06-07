package com.nutritrack.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.nutritrack.app.R;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.MealQuickPickDao;
import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.repository.SqliteQuickPickRepository;

import java.util.List;
import java.util.Map;

public class ManageQuickPicksActivity extends AppCompatActivity {

    private LinearLayout layoutQuickPickList;
    private TextView textEmpty;
    private SqliteQuickPickRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_quick_picks);

        ImageButton btnBack = findViewById(R.id.imgTitleBack);
        if (btnBack != null) btnBack.setOnClickListener(v -> finish());
        TextView titleView = findViewById(R.id.textTitleName);
        if (titleView != null) titleView.setText("Manage Quick Picks");

        layoutQuickPickList = findViewById(R.id.layoutQuickPickList);
        textEmpty = findViewById(R.id.textEmptyQuickPicks);

        repo = new SqliteQuickPickRepository(
                new MealQuickPickDao(DatabaseProvider.getDatabase(this)));

        loadAndRender();
    }

    private void loadAndRender() {
        layoutQuickPickList.removeAllViews();
        Map<MealCategory, List<String>> allPicks = repo.getAllQuickPicks();

        if (allPicks.isEmpty()) {
            textEmpty.setVisibility(View.VISIBLE);
            layoutQuickPickList.setVisibility(View.GONE);
            return;
        }

        textEmpty.setVisibility(View.GONE);
        layoutQuickPickList.setVisibility(View.VISIBLE);

        for (MealCategory category : MealCategory.values()) {
            List<String> picks = allPicks.get(category);
            if (picks == null || picks.isEmpty()) continue;

            TextView header = new TextView(this);
            header.setText(category.getDisplayLabel());
            header.setTextSize(16f);
            header.setTextAppearance(com.google.android.material.R.style.TextAppearance_MaterialComponents_Subtitle1);
            LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            headerParams.setMargins(0, 16, 0, 4);
            header.setLayoutParams(headerParams);
            layoutQuickPickList.addView(header);

            for (String foodName : picks) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                rowParams.setMargins(0, 4, 0, 4);
                row.setLayoutParams(rowParams);

                Chip chip = new Chip(this);
                chip.setText(foodName);
                chip.setCloseIconVisible(true);
                chip.setOnCloseIconClickListener(v -> confirmRemove(foodName, category));
                LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                chip.setLayoutParams(chipParams);

                row.addView(chip);
                layoutQuickPickList.addView(row);
            }
        }
    }

    private void confirmRemove(String foodName, MealCategory category) {
        new AlertDialog.Builder(this)
                .setTitle("Remove Quick Pick")
                .setMessage("Remove \"" + foodName + "\" from " + category.getDisplayLabel() + "?")
                .setPositiveButton("Remove", (dialog, which) -> {
                    repo.removeQuickPick(foodName, category);
                    Toast.makeText(this, "Quick pick removed", Toast.LENGTH_SHORT).show();
                    loadAndRender();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
