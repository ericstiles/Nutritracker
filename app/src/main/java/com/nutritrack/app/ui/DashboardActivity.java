package com.nutritrack.app.ui;

import android.app.DatePickerDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBar;

import com.google.android.material.chip.Chip;
import com.nutritrack.app.model.MealCategory;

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
import com.google.android.material.button.MaterialButtonToggleGroup;
import androidx.appcompat.app.AlertDialog;

import com.nutritrack.app.R;
import com.nutritrack.app.db.DailySnapshotDao;
import com.nutritrack.app.db.DatabaseProvider;
import com.nutritrack.app.db.FoodEntryDao;
import com.nutritrack.app.db.FoodListDao;
import com.nutritrack.app.db.MigrationException;
import com.nutritrack.app.db.StreakDao;
import com.nutritrack.app.streak.StreakCalculator;
import com.nutritrack.app.streak.StreakCounts;
import com.nutritrack.app.model.DailyTotals;
import com.nutritrack.app.model.WeeklySummary;
import com.nutritrack.app.model.FoodEntry;
import com.nutritrack.app.model.SheetEntry;
import com.nutritrack.app.db.WorkoutEntryDao;
import com.nutritrack.app.model.WorkoutEntry;
import com.nutritrack.app.repository.DailySnapshotRepository;
import com.nutritrack.app.repository.SheetsEntryRepository;
import com.nutritrack.app.repository.SheetsWorkoutRepository;
import com.nutritrack.app.repository.SqliteEntryRepository;
import com.nutritrack.app.repository.SqliteWorkoutRepository;
import com.nutritrack.app.pubsub.InstallationIdProvider;
import com.nutritrack.app.pubsub.PubSubConfig;
import com.nutritrack.app.pubsub.PubSubPublisherAdapter;
import com.nutritrack.app.pubsub.PublishException;
import com.nutritrack.app.service.MealSyncService;
import com.nutritrack.app.service.NutritionCalculator;
import com.nutritrack.app.service.TdeeCalculator;
import com.nutritrack.app.service.WeeklyTotalsService;
import com.nutritrack.app.service.WorkoutSyncService;
import com.nutritrack.app.handler.MealChangeHandler;
import com.nutritrack.app.handler.WorkoutChangeHandler;
import com.nutritrack.app.handler.WeightChangeHandler;
import com.nutritrack.app.handler.FoodListChangeHandler;
import com.nutritrack.app.pubsub.ChangeEventRouter;
import com.nutritrack.app.pubsub.PubSubSubscriberAdapter;
import com.nutritrack.app.util.RestoreDetector;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private static final int RC_SIGN_IN = 1001;
    private static final int RC_REAUTH = 1002;
    private static final int RC_SETTINGS = 1003;
    private static final int REQUEST_WEIGHT_ENTRY = 1004;
    private static final String EXTRA_MEAL_CATEGORY = "meal_category";

    static String selectedTabName;

    private GoogleSignInClient googleSignInClient;
    GoogleAccountCredential credential;
    private final OnboardingStateChecker onboardingStateChecker = new DefaultOnboardingStateChecker();
    private boolean isShowingSetupScreen = false;

    private BroadcastReceiver mealChangeReceiver;
    private BroadcastReceiver workoutChangeReceiver;
    private BroadcastReceiver weightChangeReceiver;
    private PubSubSubscriberAdapter subscriberAdapter;

    private TextView textDashCalories;
    private TextView textDashFatCalories;
    private TextView textDashProtein;
    private TextView textDashFiber;
    private TextView textDashCarbs;
    private TextView textDashFat;
    private TextView textLoadingTotals;
    private TextView textSelectedDate;
    private TextView textWeeklyInfo;
    private TextView textDashCalorieTarget;
    private TextView textWeeklyAvgWeight;
    private TextView textDashWeight;
    private Chip chipWeight;
    private LinearLayout layoutWeightRow;
    private int selectedYear;
    private int selectedMonth; // 1-indexed
    private int selectedDay;
    private boolean isWeeklyView = false; // T016: persist toggle state
    private Button btnPushToSheets;
    private Button btnPullFromSheets;
    private Button btnPushWorkouts;
    private Button btnPullWorkouts;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: starting");
        if (RestoreDetector.shouldShowRestoreToast(this)) {
            Toast.makeText(this, R.string.settings_restored, Toast.LENGTH_SHORT).show();
        }

        // Default to today
        Calendar cal = Calendar.getInstance();
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);

        configureGoogleSignIn();

        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null && onboardingStateChecker.isSheetIdSaved(this)) {
            Log.d(TAG, "onCreate: found existing sign-in for " + account.getEmail() + " with Sheet ID set");
            onSignedIn(account);
        } else {
            Log.d(TAG, "onCreate: setup incomplete, showing setup screen");
            showSignInScreen();
        }
    }

    private static final String PUBSUB_SCOPE = "https://www.googleapis.com/auth/pubsub";

    private void configureGoogleSignIn() {
        Log.d(TAG, "configureGoogleSignIn: requesting scopes " + SheetsScopes.SPREADSHEETS + ", " + PUBSUB_SCOPE);
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(SheetsScopes.SPREADSHEETS), new Scope(PUBSUB_SCOPE))
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        credential = GoogleAccountCredential.usingOAuth2(
                this, Arrays.asList(SheetsScopes.SPREADSHEETS, PUBSUB_SCOPE));
        Log.d(TAG, "configureGoogleSignIn: complete");
    }

    private void showSignInScreen() {
        Log.d(TAG, "showSignInScreen: displaying setup screen");
        setContentView(R.layout.activity_sign_in);
        isShowingSetupScreen = true;

        boolean signedIn = onboardingStateChecker.isSignedIn(this);
        boolean sheetIdSaved = onboardingStateChecker.isSheetIdSaved(this);

        Button btnSignIn = findViewById(R.id.btnSignIn);
        if (signedIn) {
            btnSignIn.setEnabled(false);
            btnSignIn.setText(R.string.btn_signed_in);
        } else {
            btnSignIn.setEnabled(true);
            btnSignIn.setText(R.string.sign_in_button);
            btnSignIn.setOnClickListener(v -> {
                Log.d(TAG, "showSignInScreen: user tapped sign-in button");
                startActivityForResult(googleSignInClient.getSignInIntent(), RC_SIGN_IN);
            });
        }

        Button btnSetSheetId = findViewById(R.id.btnSetSheetId);
        if (sheetIdSaved) {
            btnSetSheetId.setEnabled(false);
            btnSetSheetId.setText(R.string.btn_sheet_id_saved);
        } else {
            btnSetSheetId.setEnabled(true);
            btnSetSheetId.setText(R.string.btn_set_sheet_id);
            btnSetSheetId.setOnClickListener(v -> {
                Log.d(TAG, "showSignInScreen: user tapped Set Sheet ID button");
                startActivityForResult(new Intent(this, SettingsActivity.class), RC_SETTINGS);
            });
        }
    }

    private void refreshSetupScreenState() {
        if (!isShowingSetupScreen) return;

        boolean signedIn = onboardingStateChecker.isSignedIn(this);
        boolean sheetIdSaved = onboardingStateChecker.isSheetIdSaved(this);
        Log.d(TAG, "refreshSetupScreenState: signedIn=" + signedIn + " sheetIdSaved=" + sheetIdSaved);

        Button btnSignIn = findViewById(R.id.btnSignIn);
        if (btnSignIn != null) {
            if (signedIn) {
                btnSignIn.setEnabled(false);
                btnSignIn.setText(R.string.btn_signed_in);
            } else {
                btnSignIn.setEnabled(true);
                btnSignIn.setText(R.string.sign_in_button);
            }
        }

        Button btnSetSheetId = findViewById(R.id.btnSetSheetId);
        if (btnSetSheetId != null) {
            if (sheetIdSaved) {
                btnSetSheetId.setEnabled(false);
                btnSetSheetId.setText(R.string.btn_sheet_id_saved);
            } else {
                btnSetSheetId.setEnabled(true);
                btnSetSheetId.setText(R.string.btn_set_sheet_id);
            }
        }

        if (signedIn && sheetIdSaved) {
            Log.d(TAG, "refreshSetupScreenState: both conditions met, navigating to dashboard");
            GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
            if (account != null) {
                onSignedIn(account);
            }
        }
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
                loadDateIntoCache(getSelectedTabName());
            }
        } else if (requestCode == RC_SETTINGS) {
            Log.d(TAG, "onActivityResult: returned from Settings");
            if (SettingsActivity.isPubSubEnabled(this)) {
                startSubscriber();
            } else {
                stopSubscriber();
            }
            loadDateIntoCache(getSelectedTabName());
        } else if (requestCode == REQUEST_WEIGHT_ENTRY) {
            if (resultCode == RESULT_OK) {
                Log.d(TAG, "onActivityResult: weight entry saved, refreshing weight label");
                loadWeightForDate(getSelectedTabName());
            }
        }
    }

    private void onSignedIn(GoogleSignInAccount account) {
        Log.d(TAG, "onSignedIn: email=" + account.getEmail());
        isShowingSetupScreen = false;
        credential.setSelectedAccount(account.getAccount());
        MainActivity.sharedCredential = credential;

        // Setup guard: require Sheets ID before showing dashboard (spec 019)
        String sheetsId = SettingsActivity.getSpreadsheetId(this);
        if (sheetsId == null || sheetsId.isEmpty()) {
            Log.d(TAG, "onSignedIn: no Sheets ID saved, redirecting to setup");
            Intent intent = new Intent(this, SettingsActivity.class);
            intent.putExtra(SettingsActivity.EXTRA_FROM_SETUP, true);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        showDashboard();
        loadDateIntoCache(getSelectedTabName());
        startSubscriber();
    }

    private void startSubscriber() {
        if (!SettingsActivity.isPubSubEnabled(this)) {
            Log.d(TAG, "startSubscriber: skipped — real-time sync disabled");
            return;
        }
        Log.d(TAG, "startSubscriber: real-time sync enabled");
        String projectId = SettingsActivity.getGcpProjectId(this);
        if (!projectId.isEmpty()) {
            PubSubConfig.PROJECT_ID = projectId;
        }
        if (PubSubConfig.PROJECT_ID.isEmpty() || credential == null) {
            Log.d(TAG, "startSubscriber: skipped (no PROJECT_ID configured)");
            return;
        }
        String installId = InstallationIdProvider.getInstallationId(this);
        ChangeEventRouter router = new ChangeEventRouter(
                new MealChangeHandler(this, new com.nutritrack.app.pubsub.SheetsMealSyncAdapter(this)),
                new WorkoutChangeHandler(this),
                new WeightChangeHandler(this,
                        new DailySnapshotDao(DatabaseProvider.getDatabase(this))),
                new FoodListChangeHandler(this,
                        new com.nutritrack.app.pubsub.SheetsFoodListSyncAdapter(this)));
        executor.execute(() -> {
            try {
                com.google.api.client.http.javanet.NetHttpTransport transport =
                        new com.google.api.client.http.javanet.NetHttpTransport();
                com.google.api.client.json.gson.GsonFactory jsonFactory =
                        com.google.api.client.json.gson.GsonFactory.getDefaultInstance();
                com.google.api.services.pubsub.Pubsub pubsub =
                        new com.google.api.services.pubsub.Pubsub.Builder(
                                transport, jsonFactory, credential)
                                .setApplicationName("NutriTrack")
                                .build();
                subscriberAdapter = new PubSubSubscriberAdapter(
                        pubsub, PubSubConfig.subscriptionName(installId),
                        PubSubConfig.topicName(), installId, router);
                subscriberAdapter.createSubscription();
                subscriberAdapter.start();
                Log.d(TAG, "startSubscriber: subscriber started");
            } catch (Exception e) {
                Log.w(TAG, "startSubscriber: failed to start subscriber", e);
            }
        });
    }

    private void stopSubscriber() {
        if (subscriberAdapter != null) {
            subscriberAdapter.stop();
            subscriberAdapter = null;
            Log.d(TAG, "stopSubscriber: subscriber stopped");
        }
    }

    private void stopSubscriberAndDelete() {
        if (subscriberAdapter != null) {
            final PubSubSubscriberAdapter adapter = subscriberAdapter;
            new Thread(() -> adapter.deleteSubscription()).start();
            subscriberAdapter.stop();
            subscriberAdapter = null;
            Log.d(TAG, "stopSubscriberAndDelete: subscriber stopped and deletion queued");
        }
    }

    private void showDashboard() {
        setContentView(R.layout.activity_dashboard);

        textDashCalories = findViewById(R.id.textDashCalories);
        textDashFatCalories = findViewById(R.id.textDashFatCalories);
        textDashProtein = findViewById(R.id.textDashProtein);
        textDashFiber = findViewById(R.id.textDashFiber);
        textDashCarbs = findViewById(R.id.textDashCarbs);
        textDashFat = findViewById(R.id.textDashFat);
        textLoadingTotals = findViewById(R.id.textLoadingTotals);
        textSelectedDate = findViewById(R.id.textSelectedDate);
        textWeeklyInfo = findViewById(R.id.textWeeklyInfo);
        textDashCalorieTarget = findViewById(R.id.textDashCalorieTarget);
        layoutWeightRow = findViewById(R.id.layoutWeightRow);
        textDashWeight = findViewById(R.id.textDashWeight);
        chipWeight = findViewById(R.id.chipWeight);
        textWeeklyAvgWeight = findViewById(R.id.textWeeklyAvgWeight);

        if (getSupportActionBar() != null) {
            TextView streakView = new TextView(this);
            streakView.setTextColor(Color.WHITE);
            streakView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            streakView.setTypeface(null, Typeface.BOLD);
            streakView.setGravity(Gravity.CENTER);
            ActionBar.LayoutParams lp = new ActionBar.LayoutParams(
                    ActionBar.LayoutParams.WRAP_CONTENT,
                    ActionBar.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER);
            getSupportActionBar().setCustomView(streakView, lp);
            getSupportActionBar().setDisplayShowCustomEnabled(true);
            getSupportActionBar().setSubtitle(null);
        }
        loadStreaks();

        // initial state: daily view shows weight row and chip, weekly avg hidden
        layoutWeightRow.setVisibility(View.VISIBLE);
        chipWeight.setVisibility(View.VISIBLE);
        textWeeklyAvgWeight.setVisibility(View.GONE);

        chipWeight.setOnClickListener(v -> {
            Intent intent = new Intent(this, WeightProgressActivity.class);
            intent.putExtra(WeightProgressActivity.EXTRA_DATE, getSelectedTabName());
            startActivity(intent);
        });

        findViewById(R.id.cardNutritionTotals).setOnClickListener(v -> {
            Intent intent = new Intent(this, NutritionTrendsActivity.class);
            startActivity(intent);
        });

        // T011: toggle listener — defaults to Daily (T022)
        isWeeklyView = false;
        MaterialButtonToggleGroup toggle = findViewById(R.id.toggleDailyWeekly);
        toggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnWeekly) {
                isWeeklyView = true;
                layoutWeightRow.setVisibility(View.GONE);
                chipWeight.setVisibility(View.GONE);
                textWeeklyAvgWeight.setVisibility(View.VISIBLE);
                loadWeeklyTotals();
            } else {
                isWeeklyView = false;
                textWeeklyInfo.setVisibility(View.GONE);
                layoutWeightRow.setVisibility(View.VISIBLE);
                chipWeight.setVisibility(View.VISIBLE);
                textWeeklyAvgWeight.setVisibility(View.GONE);
                loadDateIntoCache(getSelectedTabName());
            }
        });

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

        ImageButton btnToday = findViewById(R.id.btnToday);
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
            if (isWeeklyView) loadWeeklyTotals(); else loadDateIntoCache(getSelectedTabName());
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
            Log.d(TAG, "btnAddToList: navigating to manage food list screen");
            startActivity(new Intent(this, ManageFoodListActivity.class));
        });

        Chip chipDashWorkout = findViewById(R.id.chipDashWorkout);
        chipDashWorkout.setOnClickListener(v -> {
            Log.d(TAG, "chipDashWorkout: launching AddWorkoutActivity for date=" + getSelectedTabName());
            Intent intent = new Intent(this, AddWorkoutActivity.class);
            intent.putExtra(AddWorkoutActivity.EXTRA_DATE, getSelectedTabName());
            startActivity(intent);
        });

        btnPushToSheets = findViewById(R.id.btnPushToSheets);
        btnPullFromSheets = findViewById(R.id.btnPullFromSheets);

        btnPushToSheets.setOnClickListener(v -> {
            if (MainActivity.sharedCredential == null) {
                Toast.makeText(this, "Sign in required", Toast.LENGTH_SHORT).show();
                return;
            }
            setSyncButtonsEnabled(false);
            String sqliteDate = getSelectedTabName();      // yyyy-MM-dd for SQLite
            String sheetsTab = getSheetsTabName();         // M/D for Sheets tab name
            executor.execute(() -> {
                try {
                    SqliteEntryRepository sqlite = buildEntryRepository();
                    List<SheetEntry> entries = sqlite.getEntries(sqliteDate);
                    MealSyncService mealSync = buildMealSyncService();
                    mealSync.pushMeals(sqliteDate, sheetsTab, entries,
                            (tab, e) -> {
                                SheetsEntryRepository sheetsRepo =
                                        new SheetsEntryRepository(SettingsActivity.getSpreadsheetId(this), MainActivity.sharedCredential);
                                sheetsRepo.pushDayToSheets(tab, e);
                            });
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Pushed to Sheets", Toast.LENGTH_SHORT).show();
                        setSyncButtonsEnabled(true);
                    });
                } catch (PublishException e) {
                    Log.e(TAG, "pushDayToSheets: publish failed", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                "Sync failed — could not notify other apps",
                                Toast.LENGTH_LONG).show();
                        setSyncButtonsEnabled(true);
                    });
                } catch (Exception e) {
                    Log.e(TAG, "pushDayToSheets failed", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Push failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        setSyncButtonsEnabled(true);
                    });
                }
            });
        });

        btnPullFromSheets.setOnClickListener(v -> {
            if (MainActivity.sharedCredential == null) {
                Toast.makeText(this, "Sign in required", Toast.LENGTH_SHORT).show();
                return;
            }
            setSyncButtonsEnabled(false);
            String sqliteDate = getSelectedTabName();      // yyyy-MM-dd for SQLite
            String sheetsTab = getSheetsTabName();         // M/D for Sheets tab name
            executor.execute(() -> {
                try {
                    SheetsEntryRepository sheetsRepo = new SheetsEntryRepository(SettingsActivity.getSpreadsheetId(this), MainActivity.sharedCredential);
                    List<SheetEntry> sheetsEntries = sheetsRepo.getEntries(sheetsTab);
                    if (sheetsEntries.isEmpty()) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, "No data found for this date", Toast.LENGTH_SHORT).show();
                            setSyncButtonsEnabled(true);
                        });
                        return;
                    }
                    List<FoodEntry> foodEntries = com.nutritrack.app.pubsub.SheetsMealSyncAdapter.toFoodEntries(sheetsEntries, this);
                    SqliteEntryRepository sqlite = buildEntryRepository();
                    sqlite.replaceAllEntriesForDate(sqliteDate, foodEntries);
                    runOnUiThread(() -> {
                        loadDateIntoCache(sqliteDate);
                        Toast.makeText(this, "Pulled from Sheets", Toast.LENGTH_SHORT).show();
                        setSyncButtonsEnabled(true);
                    });
                } catch (Exception e) {
                    Log.e(TAG, "pullFromSheets failed", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Pull failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        setSyncButtonsEnabled(true);
                    });
                }
            });
        });

        btnPushWorkouts = findViewById(R.id.btnPushWorkouts);
        btnPullWorkouts = findViewById(R.id.btnPullWorkouts);

        btnPushWorkouts.setOnClickListener(v -> {
            if (MainActivity.sharedCredential == null) {
                Toast.makeText(this, "Sign in required", Toast.LENGTH_SHORT).show();
                return;
            }
            btnPushWorkouts.setEnabled(false);
            executor.execute(() -> {
                try {
                    SqliteWorkoutRepository sqliteWorkout = buildWorkoutRepository();
                    List<WorkoutEntry> entries = sqliteWorkout.getAllEntries();
                    WorkoutSyncService workoutSync = buildWorkoutSyncService();
                    workoutSync.pushWorkouts(entries,
                            (e) -> {
                                SheetsWorkoutRepository sheetsWorkout =
                                        new SheetsWorkoutRepository(SettingsActivity.getSpreadsheetId(this), MainActivity.sharedCredential);
                                sheetsWorkout.pushAllWorkouts(e);
                            });
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Pushed to Sheets", Toast.LENGTH_SHORT).show();
                        btnPushWorkouts.setEnabled(true);
                    });
                } catch (PublishException e) {
                    Log.e(TAG, "pushAllWorkouts: publish failed", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this,
                                "Sync failed — could not notify other apps",
                                Toast.LENGTH_LONG).show();
                        btnPushWorkouts.setEnabled(true);
                    });
                } catch (Exception e) {
                    Log.e(TAG, "pushAllWorkouts failed", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Push failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        btnPushWorkouts.setEnabled(true);
                    });
                }
            });
        });

        btnPullWorkouts.setOnClickListener(v -> {
            if (MainActivity.sharedCredential == null) {
                Toast.makeText(this, "Sign in required", Toast.LENGTH_SHORT).show();
                return;
            }
            btnPullWorkouts.setEnabled(false);
            executor.execute(() -> {
                try {
                    SheetsWorkoutRepository sheetsWorkout =
                            new SheetsWorkoutRepository(SettingsActivity.getSpreadsheetId(this), MainActivity.sharedCredential);
                    List<WorkoutEntry> sheetsEntries = sheetsWorkout.pullWorkoutsFromSheets();
                    if (sheetsEntries.isEmpty()) {
                        runOnUiThread(() -> {
                            Toast.makeText(this, getString(R.string.no_workout_data_in_sheets),
                                    Toast.LENGTH_SHORT).show();
                            btnPullWorkouts.setEnabled(true);
                        });
                        return;
                    }
                    SqliteWorkoutRepository sqliteWorkout = buildWorkoutRepository();
                    List<WorkoutEntry> localEntries = sqliteWorkout.getAllEntries();
                    java.util.Set<String> localKeys = new java.util.HashSet<>();
                    for (WorkoutEntry e : localEntries) {
                        String time = e.getTime() != null ? e.getTime() : "";
                        localKeys.add(e.getDate() + "|"
                                + e.getWorkoutType().getDisplayLabel() + "|"
                                + e.getValue() + "|" + time);
                    }
                    for (WorkoutEntry e : sheetsEntries) {
                        String time = e.getTime() != null ? e.getTime() : "";
                        String key = e.getDate() + "|"
                                + e.getWorkoutType().getDisplayLabel() + "|"
                                + e.getValue() + "|" + time;
                        if (!localKeys.contains(key)) {
                            sqliteWorkout.appendWorkout(e);
                        }
                    }
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Pulled from Sheets", Toast.LENGTH_SHORT).show();
                        btnPullWorkouts.setEnabled(true);
                    });
                } catch (Exception e) {
                    Log.e(TAG, "pullWorkoutsFromSheets failed", e);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Pull failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        btnPullWorkouts.setEnabled(true);
                    });
                }
            });
        });

        Chip chipDashBreakfast = findViewById(R.id.chipDashBreakfast);
        Chip chipDashSnack1    = findViewById(R.id.chipDashSnack1);
        Chip chipDashLunch     = findViewById(R.id.chipDashLunch);
        Chip chipDashSnack2    = findViewById(R.id.chipDashSnack2);
        Chip chipDashDinner    = findViewById(R.id.chipDashDinner);
        Chip chipDashSnack3    = findViewById(R.id.chipDashSnack3);

        chipDashBreakfast.setOnClickListener(v -> launchMealDetail(MealCategory.BREAKFAST));
        chipDashSnack1.setOnClickListener(v    -> launchMealDetail(MealCategory.SNACK_1));
        chipDashLunch.setOnClickListener(v     -> launchMealDetail(MealCategory.LUNCH));
        chipDashSnack2.setOnClickListener(v    -> launchMealDetail(MealCategory.SNACK_2));
        chipDashDinner.setOnClickListener(v    -> launchMealDetail(MealCategory.DINNER));
        chipDashSnack3.setOnClickListener(v    -> launchMealDetail(MealCategory.SNACK_3));

        Chip chipDashRecipes = findViewById(R.id.chipDashRecipes);
        chipDashRecipes.setOnClickListener(v -> startActivity(new Intent(this, RecipeListActivity.class)));
    }

    private void launchMealDetail(MealCategory meal) {
        Log.d(TAG, "launchMealDetail: meal=" + meal.name()
                + " credential=" + (MainActivity.sharedCredential != null ? "SET" : "NULL"));
        Intent intent = new Intent(this, MealDetailActivity.class);
        intent.putExtra(MealDetailActivity.EXTRA_DATE, getSelectedTabName());
        intent.putExtra(MealDetailActivity.EXTRA_MEAL_CATEGORY, meal.name());
        startActivity(intent);
    }

    private void navigateDate(int days) {
        Calendar cal = Calendar.getInstance();
        cal.set(selectedYear, selectedMonth - 1, selectedDay);
        cal.add(Calendar.DAY_OF_MONTH, days);
        selectedYear = cal.get(Calendar.YEAR);
        selectedMonth = cal.get(Calendar.MONTH) + 1;
        selectedDay = cal.get(Calendar.DAY_OF_MONTH);
        updateDateDisplay();
        if (isWeeklyView) loadWeeklyTotals(); else loadDateIntoCache(getSelectedTabName());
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
                    if (isWeeklyView) loadWeeklyTotals(); else loadDateIntoCache(getSelectedTabName());
                },
                selectedYear, selectedMonth - 1, selectedDay); // pass 0-indexed month
        dialog.show();
    }

    private void updateDateDisplay() {
        textSelectedDate.setText(selectedMonth + "/" + selectedDay);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(formatDateForTitle(selectedYear, selectedMonth, selectedDay));
        }
    }

    static String formatDateForTitle(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, day);
        return new SimpleDateFormat("MMM d", Locale.getDefault()).format(cal.getTime());
    }

    private String getSelectedTabName() {
        return String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth, selectedDay);
    }

    private String getSheetsTabName() {
        return selectedMonth + "/" + selectedDay;
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerChangeReceivers();
        refreshSetupScreenState();
        if (textDashCalories != null) {
            if (isWeeklyView) {
                loadWeeklyTotals();
            } else {
                loadDateIntoCache(getSelectedTabName());
            }
            loadStreaks();
        }
        if (subscriberAdapter == null && credential != null) {
            startSubscriber();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterChangeReceivers();
    }

    private void registerChangeReceivers() {
        mealChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                String date = intent.getStringExtra("date");
                Log.d(TAG, "mealChangeReceiver: received for date=" + date);
                loadDateIntoCache(getSelectedTabName());
            }
        };
        registerReceiver(mealChangeReceiver,
                new IntentFilter(MealChangeHandler.ACTION_MEAL_ENTRY_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);

        workoutChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                Log.d(TAG, "workoutChangeReceiver: received");
                loadDateIntoCache(getSelectedTabName());
            }
        };
        registerReceiver(workoutChangeReceiver,
                new IntentFilter(WorkoutChangeHandler.ACTION_WORKOUT_ENTRY_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);

        weightChangeReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                String date = intent.getStringExtra("date");
                Log.d(TAG, "weightChangeReceiver: received for date=" + date);
                loadWeightForDate(getSelectedTabName());
            }
        };
        registerReceiver(weightChangeReceiver,
                new IntentFilter(WeightChangeHandler.ACTION_WEIGHT_ENTRY_CHANGED),
                Context.RECEIVER_NOT_EXPORTED);
    }

    private void unregisterChangeReceivers() {
        if (mealChangeReceiver != null) {
            try { unregisterReceiver(mealChangeReceiver); } catch (IllegalArgumentException ignored) {}
            mealChangeReceiver = null;
        }
        if (workoutChangeReceiver != null) {
            try { unregisterReceiver(workoutChangeReceiver); } catch (IllegalArgumentException ignored) {}
            workoutChangeReceiver = null;
        }
        if (weightChangeReceiver != null) {
            try { unregisterReceiver(weightChangeReceiver); } catch (IllegalArgumentException ignored) {}
            weightChangeReceiver = null;
        }
    }

    private void loadDateIntoCache(String date) {
        Log.d(TAG, "loadDateIntoCache: date=" + date);
        if (textLoadingTotals == null) return;
        textLoadingTotals.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                SqliteEntryRepository repo = buildEntryRepository();
                DailyTotals totals = repo.getDailyTotals(date);
                Log.d(TAG, "loadDateIntoCache: loaded totals for " + date);
                runOnUiThread(() -> {
                    textLoadingTotals.setVisibility(View.GONE);
                    displayTotals(totals);
                });
                loadWeightForDate(date);
            } catch (MigrationException e) {
                Log.e(TAG, "loadDateIntoCache: database migration failed", e);
                runOnUiThread(() -> showMigrationErrorAndFinish());
            } catch (Exception e) {
                Log.e(TAG, "loadDateIntoCache: FAILED for " + date, e);
                runOnUiThread(() -> {
                    textLoadingTotals.setVisibility(View.GONE);
                    textDashCalories.setText("0");
                    textDashFatCalories.setText("0");
                    textDashProtein.setText("0g (0%)");
                    textDashFiber.setText("0g (0%)");
                    textDashCarbs.setText("0g");
                    textDashFat.setText("0g");
                });
            }
        }).start();
    }

    private void loadStreaks() {
        new Thread(() -> {
            try {
                StreakDao streakDao = new StreakDao(DatabaseProvider.getDatabase(this));
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                int food     = StreakCalculator.calculate(streakDao.getFoodDates(), today);
                int exercise = StreakCalculator.calculate(streakDao.getExerciseDates(), today);
                int weight   = StreakCalculator.calculate(streakDao.getWeightDates(), today);
                StreakCounts counts = new StreakCounts(food, exercise, weight);
                runOnUiThread(() -> {
                    if (getSupportActionBar() != null
                            && getSupportActionBar().getCustomView() instanceof TextView) {
                        ((TextView) getSupportActionBar().getCustomView())
                                .setText(buildStreakText(counts));
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "loadStreaks: failed", e);
            }
        }).start();
    }

    private String buildStreakText(StreakCounts counts) {
        return "🍗 " + counts.getFood() + (counts.getFood() > 5 ? "🔥" : "") +
               "  💪 " + counts.getExercise() + (counts.getExercise() > 5 ? "🔥" : "") +
               "  ⚖️ " + counts.getWeight() + (counts.getWeight() > 5 ? "🔥" : "");
    }

    private void setSyncButtonsEnabled(boolean enabled) {
        if (btnPushToSheets != null) btnPushToSheets.setEnabled(enabled);
        if (btnPullFromSheets != null) btnPullFromSheets.setEnabled(enabled);
    }

    private SqliteEntryRepository buildEntryRepository() {
        FoodEntryDao entryDao = new FoodEntryDao(DatabaseProvider.getDatabase(this));
        FoodListDao foodListDao = new FoodListDao(DatabaseProvider.getDatabase(this));
        return new SqliteEntryRepository(entryDao, foodListDao);
    }

    private SqliteWorkoutRepository buildWorkoutRepository() {
        WorkoutEntryDao workoutDao = new WorkoutEntryDao(DatabaseProvider.getDatabase(this));
        return new SqliteWorkoutRepository(workoutDao);
    }

    private MealSyncService buildMealSyncService() {
        String installId = InstallationIdProvider.getInstallationId(this);
        com.google.api.client.http.javanet.NetHttpTransport transport =
                new com.google.api.client.http.javanet.NetHttpTransport();
        com.google.api.client.json.gson.GsonFactory jsonFactory =
                com.google.api.client.json.gson.GsonFactory.getDefaultInstance();
        com.google.api.services.pubsub.Pubsub pubsub =
                new com.google.api.services.pubsub.Pubsub.Builder(
                        transport, jsonFactory, MainActivity.sharedCredential)
                        .setApplicationName("NutriTrack")
                        .build();
        PubSubPublisherAdapter publisher =
                new PubSubPublisherAdapter(pubsub, PubSubConfig.topicName(), installId);
        return new MealSyncService(publisher, installId);
    }

    private WorkoutSyncService buildWorkoutSyncService() {
        String installId = InstallationIdProvider.getInstallationId(this);
        com.google.api.client.http.javanet.NetHttpTransport transport =
                new com.google.api.client.http.javanet.NetHttpTransport();
        com.google.api.client.json.gson.GsonFactory jsonFactory =
                com.google.api.client.json.gson.GsonFactory.getDefaultInstance();
        com.google.api.services.pubsub.Pubsub pubsub =
                new com.google.api.services.pubsub.Pubsub.Builder(
                        transport, jsonFactory, MainActivity.sharedCredential)
                        .setApplicationName("NutriTrack")
                        .build();
        PubSubPublisherAdapter publisher =
                new PubSubPublisherAdapter(pubsub, PubSubConfig.topicName(), installId);
        return new WorkoutSyncService(publisher, installId);
    }

    private void displayTotals(DailyTotals totals) {
        textDashCalories.setText(formatValue(totals.getCalories()));
        textDashFatCalories.setText(formatValue(totals.getFatCalories()));
        int proteinGoal = SettingsActivity.getProteinGoal(DashboardActivity.this);
        long proteinPct = NutritionCalculator.calculatePercentageOfGoal((int) totals.getProtein(), proteinGoal);
        textDashProtein.setText(formatValue(totals.getProtein()) + "g (" + proteinPct + "%)");
        int fiberGoal = SettingsActivity.getFiberGoal(DashboardActivity.this);
        long fiberPct = NutritionCalculator.calculatePercentageOfGoal((int) totals.getFiber(), fiberGoal);
        textDashFiber.setText(formatValue(totals.getFiber()) + "g (" + fiberPct + "%)");
        textDashCarbs.setText(formatValue(totals.getCarbs()) + "g");
        textDashFat.setText(formatValue(totals.getFat()) + "g");

        int tdee = TdeeCalculator.calculateTdee(
                SettingsActivity.getBodySex(this),
                SettingsActivity.getBodyAge(this),
                SettingsActivity.getBodyWeightLbs(this),
                SettingsActivity.getBodyHeightFeet(this),
                SettingsActivity.getBodyHeightInches(this),
                SettingsActivity.getBodyActivityLevel(this));
        if (tdee > 0) {
            int deficit = SettingsActivity.getWeightGoalDeficit(this);
            int displayedTarget = tdee - deficit;
            textDashCalorieTarget.setText(getString(R.string.daily_target_label, displayedTarget));
            textDashCalorieTarget.setVisibility(View.VISIBLE);
        } else {
            textDashCalorieTarget.setVisibility(View.GONE);
        }
    }

    private void loadWeeklyTotals() {
        String endDate = getSelectedTabName();
        Log.d(TAG, "loadWeeklyTotals: starting for week ending " + endDate);
        textLoadingTotals.setVisibility(View.VISIBLE);
        textWeeklyInfo.setVisibility(View.GONE);

        WeeklyTotalsService weeklyService = new WeeklyTotalsService();

        Calendar cal = Calendar.getInstance();
        cal.set(selectedYear, selectedMonth - 1, selectedDay);
        cal.add(Calendar.DAY_OF_MONTH, -6);
        String startDate = (cal.get(Calendar.MONTH) + 1) + "/" + cal.get(Calendar.DAY_OF_MONTH);

        new Thread(() -> {
            try {
                List<DailyTotals> dailyList = buildEntryRepository().getWeeklyTotals(endDate);
                WeeklySummary summary = weeklyService.aggregate(dailyList, startDate, endDate);
                Log.d(TAG, "loadWeeklyTotals: SUCCESS, daysWithData=" + summary.getDaysWithData());
                runOnUiThread(() -> {
                    textLoadingTotals.setVisibility(View.GONE);
                    textDashCalories.setText(formatValue(summary.getTotalCalories())
                            + " (avg " + formatValue(Math.round(summary.getAvgCalories())) + "/day)");
                    textDashFatCalories.setText(formatValue(summary.getTotalFatCalories())
                            + " (avg " + formatValue(Math.round(summary.getAvgFatCalories())) + "/day)");
                    textDashProtein.setText(formatValue(summary.getTotalProtein()) + "g"
                            + " (avg " + formatValue(Math.round(summary.getAvgProtein())) + "g/day)");
                    textDashFiber.setText(formatValue(summary.getTotalFiber()) + "g"
                            + " (avg " + formatValue(Math.round(summary.getAvgFiber())) + "g/day)");
                    textDashCarbs.setText(formatValue(summary.getTotalCarbs()) + "g"
                            + " (avg " + formatValue(Math.round(summary.getAvgCarbs())) + "g/day)");
                    textDashFat.setText(formatValue(summary.getTotalFat()) + "g"
                            + " (avg " + formatValue(Math.round(summary.getAvgFat())) + "g/day)");
                    textWeeklyInfo.setText(getString(R.string.weekly_info, summary.getDaysWithData()));
                    textWeeklyInfo.setVisibility(View.VISIBLE);
                    textDashCalorieTarget.setVisibility(View.GONE);
                });
                loadWeeklyAverageWeight(endDate);
            } catch (MigrationException e) {
                Log.e(TAG, "loadWeeklyTotals: database migration failed", e);
                runOnUiThread(() -> showMigrationErrorAndFinish());
            } catch (Exception e) {
                Log.e(TAG, "loadWeeklyTotals: FAILED", e);
                runOnUiThread(() -> {
                    textLoadingTotals.setVisibility(View.GONE);
                    Toast.makeText(this, "Error loading weekly data: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private void loadWeightForDate(String date) {
        new Thread(() -> {
            Double weight = buildSnapshotRepository().getWeightForDate(date);
            runOnUiThread(() -> {
                if (textDashWeight == null) return;
                textDashWeight.setText(weight != null
                        ? String.format(Locale.US, "%.1f lbs", weight) : "");
            });
        }).start();
    }

    private void launchWeightEntry() {
        Intent intent = new Intent(this, WeightEntryActivity.class);
        intent.putExtra(WeightEntryActivity.EXTRA_DATE, getSelectedTabName());
        startActivityForResult(intent, REQUEST_WEIGHT_ENTRY);
    }

    private void loadWeeklyAverageWeight(String endDate) {
        new Thread(() -> {
            Double avg = buildSnapshotRepository().getWeeklyAverageWeight(endDate);
            runOnUiThread(() -> {
                if (textWeeklyAvgWeight == null) return;
                if (avg != null) {
                    textWeeklyAvgWeight.setText(getString(R.string.weekly_avg_weight_label, avg));
                } else {
                    textWeeklyAvgWeight.setText("");
                }
            });
        }).start();
    }

    private DailySnapshotRepository buildSnapshotRepository() {
        return new DailySnapshotRepository(new DailySnapshotDao(DatabaseProvider.getDatabase(this)));
    }

    private void showMigrationErrorAndFinish() {
        new AlertDialog.Builder(this)
                .setTitle("App Error")
                .setMessage("App failed to start. Please reinstall.")
                .setCancelable(false)
                .setPositiveButton("Close", (d, w) -> finishAffinity())
                .show();
    }

    private String formatValue(double value) {
        return String.format(Locale.US, "%.1f", value);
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
            Log.d(TAG, "signOut: complete, clearing back stack and returning to sign-in");
            signOutForTest();
        });
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopSubscriber();
    }

    /** Package-private: executes post-sign-out cleanup. Called by signOut() and tests. */
    void signOutForTest() {
        stopSubscriberAndDelete();
        MainActivity.sharedCredential = null;
        credential.setSelectedAccount(null);
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
