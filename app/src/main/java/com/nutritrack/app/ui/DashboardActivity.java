package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.tasks.Task;
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.google.api.client.googleapis.extensions.android.gms.auth.UserRecoverableAuthIOException;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.nutritrack.app.R;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.repository.SheetsEntryRepository;

import java.util.Collections;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private static final int RC_SIGN_IN = 1001;
    private static final int RC_REAUTH = 1002;

    private GoogleSignInClient googleSignInClient;
    private GoogleAccountCredential credential;

    private TextView textDashCalories;
    private TextView textDashFatCalories;
    private TextView textDashProtein;
    private TextView textDashFiber;
    private TextView textLoadingTotals;
    private Button btnAddFood;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: starting");

        configureGoogleSignIn();

        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            Log.d(TAG, "onCreate: found existing sign-in for " + account.getEmail());
            onSignedIn(account);
        } else {
            Log.d(TAG, "onCreate: no existing sign-in, showing sign-in screen");
            showSignInScreen();
        }
    }

    private void configureGoogleSignIn() {
        Log.d(TAG, "configureGoogleSignIn: requesting scope " + SheetsScopes.SPREADSHEETS);
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(SheetsScopes.SPREADSHEETS))
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        credential = GoogleAccountCredential.usingOAuth2(
                this, Collections.singletonList(SheetsScopes.SPREADSHEETS));
        Log.d(TAG, "configureGoogleSignIn: complete");
    }

    private void showSignInScreen() {
        Log.d(TAG, "showSignInScreen: displaying sign-in layout");
        setContentView(R.layout.activity_sign_in);

        Button btnSignIn = findViewById(R.id.btnSignIn);
        btnSignIn.setOnClickListener(v -> {
            Log.d(TAG, "showSignInScreen: user tapped sign-in button");
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "onActivityResult: requestCode=" + requestCode + " resultCode=" + resultCode);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                Log.d(TAG, "onActivityResult: sign-in SUCCESS for " + account.getEmail());
                onSignedIn(account);
            } catch (ApiException e) {
                int code = e.getStatusCode();
                String errorMessage;
                if (code == CommonStatusCodes.DEVELOPER_ERROR) {
                    errorMessage = "Sign-in configuration error (code 10). "
                            + "Verify OAuth client ID is set up in Google Cloud Console "
                            + "for package com.nutritrack.app.";
                } else if (code == CommonStatusCodes.CANCELED) {
                    errorMessage = "Sign-in was cancelled.";
                } else {
                    errorMessage = "Sign-in failed (code " + code + "): " + e.getMessage();
                }
                Log.e(TAG, "onActivityResult: sign-in FAILED with code " + code, e);
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == RC_REAUTH) {
            if (resultCode == RESULT_OK) {
                Log.d(TAG, "onActivityResult: re-auth success, reloading totals");
                loadDailyTotals();
            }
        }
    }

    private void onSignedIn(GoogleSignInAccount account) {
        Log.d(TAG, "onSignedIn: email=" + account.getEmail());
        credential.setSelectedAccount(account.getAccount());
        MainActivity.sharedCredential = credential;
        showDashboard();
        loadDailyTotals();
    }

    private void showDashboard() {
        setContentView(R.layout.activity_dashboard);

        textDashCalories = findViewById(R.id.textDashCalories);
        textDashFatCalories = findViewById(R.id.textDashFatCalories);
        textDashProtein = findViewById(R.id.textDashProtein);
        textDashFiber = findViewById(R.id.textDashFiber);
        textLoadingTotals = findViewById(R.id.textLoadingTotals);
        btnAddFood = findViewById(R.id.btnAddFood);

        btnAddFood.setOnClickListener(v -> {
            Log.d(TAG, "btnAddFood: navigating to search screen");
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh totals when returning from search/insert flow
        if (textDashCalories != null) {
            Log.d(TAG, "onResume: refreshing daily totals");
            loadDailyTotals();
        }
    }

    private void loadDailyTotals() {
        Log.d(TAG, "loadDailyTotals: starting");
        textLoadingTotals.setVisibility(View.VISIBLE);

        SheetsEntryRepository entryRepository = new SheetsEntryRepository(this, credential);
        String todayTab = SheetsEntryRepository.todayTabName();

        new Thread(() -> {
            try {
                DailyTotals totals = entryRepository.getDailyTotals(todayTab);
                Log.d(TAG, "loadDailyTotals: SUCCESS");
                runOnUiThread(() -> {
                    textLoadingTotals.setVisibility(View.GONE);
                    textDashCalories.setText(formatValue(totals.getCalories()));
                    textDashFatCalories.setText(formatValue(totals.getFatCalories()));
                    textDashProtein.setText(formatValue(totals.getProtein()));
                    textDashFiber.setText(formatValue(totals.getFiber()));
                });
            } catch (UserRecoverableAuthIOException e) {
                Log.w(TAG, "loadDailyTotals: token expired, prompting re-auth", e);
                runOnUiThread(() -> {
                    textLoadingTotals.setVisibility(View.GONE);
                    startActivityForResult(e.getIntent(), RC_REAUTH);
                });
            } catch (Exception e) {
                Log.e(TAG, "loadDailyTotals: FAILED", e);
                runOnUiThread(() -> {
                    textLoadingTotals.setVisibility(View.GONE);
                    // Show zeros on error
                    textDashCalories.setText("0");
                    textDashFatCalories.setText("0");
                    textDashProtein.setText("0");
                    textDashFiber.setText("0");
                });
            }
        }).start();
    }

    private String formatValue(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_sign_out) {
            signOut();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void signOut() {
        Log.d(TAG, "signOut: signing out user");
        googleSignInClient.signOut().addOnCompleteListener(this, task -> {
            Log.d(TAG, "signOut: complete, returning to sign-in screen");
            MainActivity.sharedCredential = null;
            credential.setSelectedAccount(null);
            showSignInScreen();
        });
    }
}
