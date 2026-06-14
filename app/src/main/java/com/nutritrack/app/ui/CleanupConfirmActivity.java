package com.nutritrack.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.CleanupTabAdapter;
import com.nutritrack.app.model.CleanupCandidate;
import com.nutritrack.app.model.CleanupResult;
import com.nutritrack.app.repository.SheetsEntryRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CleanupConfirmActivity extends AppCompatActivity {

    public static final String EXTRA_TAB_DELETE_COUNT = "tab_delete_count";

    private ProgressBar progressLoading;
    private TextView txtLoadingMessage;
    private TextView txtCandidateCount;
    private RecyclerView recyclerCandidates;
    private TextView txtResultSummary;
    private TextView txtFailedTabs;
    private TextView txtEmptyMessage;
    private TextView txtErrorMessage;
    private Button btnCancel;
    private Button btnConfirm;
    private Button btnRetry;
    private Button btnDone;
    private Button btnBack;

    private List<CleanupCandidate> candidates = new ArrayList<>();
    private int tabDeleteCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cleanup_confirm);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tabDeleteCount = getIntent().getIntExtra(EXTRA_TAB_DELETE_COUNT, 1);

        progressLoading = findViewById(R.id.progressLoading);
        txtLoadingMessage = findViewById(R.id.txtLoadingMessage);
        txtCandidateCount = findViewById(R.id.txtCandidateCount);
        recyclerCandidates = findViewById(R.id.recyclerCandidates);
        txtResultSummary = findViewById(R.id.txtResultSummary);
        txtFailedTabs = findViewById(R.id.txtFailedTabs);
        txtEmptyMessage = findViewById(R.id.txtEmptyMessage);
        txtErrorMessage = findViewById(R.id.txtErrorMessage);
        btnCancel = findViewById(R.id.btnCancel);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnRetry = findViewById(R.id.btnRetry);
        btnDone = findViewById(R.id.btnDone);
        btnBack = findViewById(R.id.btnBack);

        recyclerCandidates.setLayoutManager(new LinearLayoutManager(this));

        btnCancel.setOnClickListener(v -> finish());
        btnBack.setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> confirmDelete());
        btnRetry.setOnClickListener(v -> loadCandidates());
        btnDone.setOnClickListener(v -> finish());

        loadCandidates();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void showLoading() {
        hideAll();
        progressLoading.setVisibility(View.VISIBLE);
        txtLoadingMessage.setVisibility(View.VISIBLE);
    }

    private void showPreview() {
        hideAll();
        txtCandidateCount.setVisibility(View.VISIBLE);
        recyclerCandidates.setVisibility(View.VISIBLE);
        btnCancel.setVisibility(View.VISIBLE);
        btnConfirm.setVisibility(View.VISIBLE);
    }

    private void showEmpty() {
        hideAll();
        txtEmptyMessage.setVisibility(View.VISIBLE);
        btnBack.setVisibility(View.VISIBLE);
    }

    private void showDeleting() {
        hideAll();
        progressLoading.setVisibility(View.VISIBLE);
        txtLoadingMessage.setText(R.string.cleanup_deleting);
        txtLoadingMessage.setVisibility(View.VISIBLE);
    }

    private void showResult(CleanupResult result) {
        hideAll();
        txtResultSummary.setText(getString(R.string.cleanup_deleted, result.getDeletedCount()));
        txtResultSummary.setVisibility(View.VISIBLE);

        if (result.hasFailures()) {
            String failed = getString(R.string.cleanup_failed,
                    joinStrings(result.getFailedTabs()));
            txtFailedTabs.setText(failed);
            txtFailedTabs.setVisibility(View.VISIBLE);
        }

        btnDone.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        hideAll();
        txtErrorMessage.setText(getString(R.string.cleanup_error, message));
        txtErrorMessage.setVisibility(View.VISIBLE);
        btnRetry.setVisibility(View.VISIBLE);
        btnBack.setVisibility(View.VISIBLE);
    }

    private void hideAll() {
        progressLoading.setVisibility(View.GONE);
        txtLoadingMessage.setVisibility(View.GONE);
        txtCandidateCount.setVisibility(View.GONE);
        recyclerCandidates.setVisibility(View.GONE);
        txtResultSummary.setVisibility(View.GONE);
        txtFailedTabs.setVisibility(View.GONE);
        txtEmptyMessage.setVisibility(View.GONE);
        txtErrorMessage.setVisibility(View.GONE);
        btnCancel.setVisibility(View.GONE);
        btnConfirm.setVisibility(View.GONE);
        btnRetry.setVisibility(View.GONE);
        btnDone.setVisibility(View.GONE);
        btnBack.setVisibility(View.GONE);
    }

    private void loadCandidates() {
        showLoading();
        txtLoadingMessage.setText(R.string.cleanup_loading);

        GoogleAccountCredential credential = MainActivity.sharedCredential;
        if (credential == null) {
            Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        SheetsEntryRepository repo = new SheetsEntryRepository(SettingsActivity.getSpreadsheetId(this), credential);

        new Thread(() -> {
            try {
                List<CleanupCandidate> result = repo.findCleanupCandidates(tabDeleteCount);
                runOnUiThread(() -> {
                    candidates = result;
                    if (candidates.isEmpty()) {
                        showEmpty();
                    } else if (candidates.size() < tabDeleteCount) {
                        // Service returned fewer tabs than requested — count exceeded available
                        showError(getString(R.string.cleanup_exceeds_available,
                                tabDeleteCount, candidates.size()));
                    } else {
                        // Reverse so oldest are shown first
                        List<CleanupCandidate> displayList = new ArrayList<>(candidates);
                        Collections.reverse(displayList);

                        txtCandidateCount.setText(getString(R.string.cleanup_candidate_count, candidates.size()));
                        recyclerCandidates.setAdapter(new CleanupTabAdapter(displayList));
                        showPreview();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> showError(e.getMessage()));
            }
        }).start();
    }

    private void confirmDelete() {
        showDeleting();

        GoogleAccountCredential credential = MainActivity.sharedCredential;
        if (credential == null) {
            Toast.makeText(this, R.string.error_sign_in_required, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        SheetsEntryRepository repo = new SheetsEntryRepository(SettingsActivity.getSpreadsheetId(this), credential);

        new Thread(() -> {
            try {
                CleanupResult result = repo.deleteSheets(candidates);
                runOnUiThread(() -> showResult(result));
            } catch (Exception e) {
                runOnUiThread(() -> showError(e.getMessage()));
            }
        }).start();
    }

    private static String joinStrings(List<String> items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(items.get(i));
        }
        return sb.toString();
    }
}
