package com.nutritrack.app.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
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

import java.util.Calendar;
import java.util.Collections;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private static final int RC_SIGN_IN = 1001;
    private static final int RC_REAUTH = 1002;

    static String selectedTabName;

    private GoogleSignInClient googleSignInClient;
    private GoogleAccountCredential credential;

    private TextView textDashCalories;
    private TextView textDashFatCalories;
    private TextView textDashProtein;
    private TextView textDashFiber;
    private TextView textLoadingTotals;
    private TextView textSelectedDate;
    private Button btnAddFood;

    private int selectedYear;
    private int selectedMonth; // 1-indexed
    private int selectedDay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: starting");

        // Default to today
        Calendar cal = Calendar.getInstance();
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);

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
        textSelectedDate = findViewById(R.id.textSelectedDate);
        btnAddFood = findViewById(R.id.btnAddFood);

        updateDateDisplay();

        ImageButton btnDateBack = findViewById(R.id.btnDateBack);
        btnDateBack.setOnClickListener(v -> {
            navigateDate(-1);
        });

        ImageButton btnDateForward = findViewById(R.id.btnDateForward);
        btnDateForward.setOnClickListener(v -> {
            navigateDate(1);
        });

        ImageButton btnCalendar = findViewById(R.id.btnCalendar);
        btnCalendar.setOnClickListener(v -> showDatePicker());

        Button btnToday = findViewById(R.id.btnToday);
        btnToday.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            int todayYear = now.get(Calendar.YEAR);
            int todayMonth = now.get(Calendar.MONTH) + 1;
            int todayDay = now.get(Calendar.DAY_OF_MONTH);
            if (selectedYear == todayYear && selectedMonth == todayMonth && selectedDay == todayDay) {
                return; // already on today
            }
            selectedYear = todayYear;
            selectedMonth = todayMonth;
            selectedDay = todayDay;
            updateDateDisplay();
            loadDailyTotals();
        });

        btnAddFood.setOnClickListener(v -> {
            Log.d(TAG, "btnAddFood: navigating to search screen with date " + getSelectedTabName());
            selectedTabName = getSelectedTabName();
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        });

        Button btnEditEntries = findViewById(R.id.btnEditEntries);
        btnEditEntries.setOnClickListener(v -> {
            Log.d(TAG, "btnEditEntries: navigating to edit entries for date " + getSelectedTabName());
            selectedTabName = getSelectedTabName();
            Intent intent = new Intent(this, EditEntriesActivity.class);
            intent.putExtra(EditEntriesActivity.EXTRA_DATE, getSelectedTabName());
            startActivity(intent);
        });

        Button btnAddToList = findViewById(R.id.btnAddToList);
        btnAddToList.setOnClickListener(v -> {
            Log.d(TAG, "btnAddToList: navigating to add food to list screen");
            Intent intent = new Intent(this, AddFoodToListActivity.class);
            startActivity(intent);
        });
    }

    private void navigateDate(int days) {
        Calendar cal = Calendar.getInstance();
        cal.set(selectedYear, selectedMonth - 1, selectedDay);
        cal.add(Calendar.DAY_OF_MONTH, days);
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);
        updateDateDisplay();
        loadDailyTotals();
    }

    private void showDatePicker() {
        // DatePickerDialog uses 0-indexed months
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    selectedYear = year;
                    selectedMonth = monthOfYear + 1; // convert to 1-indexed
                    selectedDay = dayOfMonth;
                    Log.d(TAG, "showDatePicker: date selected " + getSelectedTabName());
                    updateDateDisplay();
                    loadDailyTotals();
                },
                selectedYear, selectedMonth - 1, selectedDay); // pass 0-indexed month
        dialog.show();
    }

    private void updateDateDisplay() {
        textSelectedDate.setText(selectedMonth + "/" + selectedDay);
    }

    private String getSelectedTabName() {
        return SheetsEntryRepository.formatTabName(selectedYear, selectedMonth, selectedDay);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (textDashCalories != null) {
            Log.d(TAG, "onResume: refreshing daily totals");
            loadDailyTotals();
        }
    }

    private void loadDailyTotals() {
        Log.d(TAG, "loadDailyTotals: starting for date " + getSelectedTabName());
        textLoadingTotals.setVisibility(View.VISIBLE);

        SheetsEntryRepository entryRepository = new SheetsEntryRepository(this, credential);
        String tabName = getSelectedTabName();

        new Thread(() -> {
            try {
                DailyTotals totals = entryRepository.getDailyTotals(tabName);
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
