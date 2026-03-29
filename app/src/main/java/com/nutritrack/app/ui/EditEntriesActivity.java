package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.EntryListAdapter;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.repository.SheetsEntryRepository;

import java.util.ArrayList;
import java.util.List;

public class EditEntriesActivity extends AppCompatActivity {

    private static final String TAG = "EditEntriesActivity";

    public static final String EXTRA_DATE = "extra_date";

    private String date;
    private EntryListAdapter adapter;
    private TextView textNoEntries;
    private RecyclerView recyclerEntries;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_entries);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        date = getIntent().getStringExtra(EXTRA_DATE);
        if (date == null) {
            Log.e(TAG, "onCreate: no date provided, finishing");
            finish();
            return;
        }
        Log.d(TAG, "onCreate: editing entries for date " + date);

        textNoEntries = findViewById(R.id.textNoEntries);
        recyclerEntries = findViewById(R.id.recyclerEntries);
        recyclerEntries.setLayoutManager(new LinearLayoutManager(this));

        adapter = new EntryListAdapter(new ArrayList<>(), this::onEditClick);
        recyclerEntries.setAdapter(adapter);

        setupSwipeToDelete();

        Button btnCancel = findViewById(R.id.btnEditEntriesCancel);
        btnCancel.setOnClickListener(v -> finish());

        loadEntries();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            loadEntries();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void onEditClick(SheetEntry entry) {
        Log.d(TAG, "onEditClick: editing entry " + entry.getFoodName());
        Intent intent = new Intent(this, EditEntryActivity.class);
        intent.putExtra(EditEntryActivity.EXTRA_DATE, date);
        intent.putExtra(EditEntryActivity.EXTRA_FOOD_NAME, entry.getFoodName());
        intent.putExtra(EditEntryActivity.EXTRA_SERVING_COUNT, entry.getServingCount());
        intent.putExtra(EditEntryActivity.EXTRA_MEAL_CATEGORY, entry.getMealCategory().name());
        intent.putExtra(EditEntryActivity.EXTRA_ROW_INDEX, entry.getRowIndex());
        startActivity(intent);
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback swipeCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public int getSwipeDirs(@NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder) {
                // Only allow swipe on entry items, not headers
                if (adapter.getItemViewType(viewHolder.getAdapterPosition()) == 0) {
                    return 0; // header — no swipe
                }
                return super.getSwipeDirs(recyclerView, viewHolder);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Object item = adapter.getItem(position);
                if (!(item instanceof SheetEntry)) {
                    adapter.notifyItemChanged(position);
                    return;
                }

                SheetEntry entry = (SheetEntry) item;
                Log.d(TAG, "onSwiped: deleting entry " + entry.getFoodName());
                deleteEntry(entry, position);
            }
        };

        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerEntries);
    }

    private void deleteEntry(SheetEntry entry, int adapterPosition) {
        GoogleAccountCredential credential = MainActivity.sharedCredential;
        if (credential == null) {
            Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
            adapter.notifyItemChanged(adapterPosition);
            return;
        }

        SheetsEntryRepository repo = new SheetsEntryRepository(this, credential);

        new Thread(() -> {
            try {
                repo.deleteEntry(date, entry);
                Log.d(TAG, "deleteEntry: SUCCESS");
                runOnUiThread(() -> {
                    adapter.removeItem(adapterPosition);
                    Toast.makeText(this, R.string.entry_deleted, Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                });
            } catch (Exception e) {
                Log.e(TAG, "deleteEntry: FAILED", e);
                runOnUiThread(() -> {
                    adapter.notifyItemChanged(adapterPosition);
                    Toast.makeText(this, R.string.error_delete_offline, Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void loadEntries() {
        GoogleAccountCredential credential = MainActivity.sharedCredential;
        if (credential == null) {
            Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
            return;
        }

        SheetsEntryRepository repo = new SheetsEntryRepository(this, credential);

        new Thread(() -> {
            try {
                List<SheetEntry> entries = repo.getEntries(date);
                List<Object> grouped = EntryListAdapter.buildGroupedList(entries);
                Log.d(TAG, "loadEntries: loaded " + entries.size() + " entries");
                runOnUiThread(() -> {
                    adapter.updateItems(grouped);
                    updateEmptyState();
                });
            } catch (Exception e) {
                Log.e(TAG, "loadEntries: FAILED", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.error_no_network, Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void updateEmptyState() {
        if (adapter.getItemCount() == 0) {
            textNoEntries.setVisibility(View.VISIBLE);
            recyclerEntries.setVisibility(View.GONE);
        } else {
            textNoEntries.setVisibility(View.GONE);
            recyclerEntries.setVisibility(View.VISIBLE);
        }
    }
}
