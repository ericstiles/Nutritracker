package com.nutritrack.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
import com.google.gson.Gson;
import com.nutritrack.app.R;
import com.nutritrack.app.adapter.FoodSearchAdapter;
import com.nutritrack.app.model.Food;
import com.nutritrack.app.repository.SheetsFoodRepository;

import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements FoodSearchAdapter.OnFoodSelectedListener {

    private static final int RC_SIGN_IN = 1001;
    private static final int RC_REAUTH = 1002;

    static GoogleAccountCredential sharedCredential;

    private GoogleSignInClient googleSignInClient;
    private GoogleAccountCredential credential;

    private SheetsFoodRepository foodRepository;
    private FoodSearchAdapter adapter;

    private EditText editSearch;
    private RecyclerView recyclerFoods;
    private TextView textNoResults;
    private TextView textLoading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        configureGoogleSignIn();

        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            onSignedIn(account);
        } else {
            showSignInScreen();
        }
    }

    private void configureGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestScopes(new Scope(SheetsScopes.SPREADSHEETS))
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        credential = GoogleAccountCredential.usingOAuth2(
                this, Collections.singletonList(SheetsScopes.SPREADSHEETS));
    }

    private void showSignInScreen() {
        setContentView(R.layout.activity_sign_in);

        Button btnSignIn = findViewById(R.id.btnSignIn);
        btnSignIn.setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                onSignedIn(account);
            } catch (ApiException e) {
                String errorMessage;
                int code = e.getStatusCode();
                if (code == CommonStatusCodes.DEVELOPER_ERROR) {
                    errorMessage = "Sign-in configuration error (code 10). "
                            + "Verify OAuth client ID is set up in Google Cloud Console "
                            + "for package com.nutritrack.app.";
                } else if (code == CommonStatusCodes.SIGN_IN_REQUIRED) {
                    errorMessage = getString(R.string.error_sign_in_required);
                } else if (code == CommonStatusCodes.CANCELED) {
                    errorMessage = "Sign-in was cancelled.";
                } else {
                    errorMessage = "Sign-in failed (code " + code + "): " + e.getMessage();
                }
                android.util.Log.e("MainActivity", "Sign-in failed", e);
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == RC_REAUTH) {
            // Token refresh completed, retry food list load
            if (resultCode == RESULT_OK) {
                loadFoodList();
            }
        }
    }

    private void onSignedIn(GoogleSignInAccount account) {
        credential.setSelectedAccount(account.getAccount());
        sharedCredential = credential;
        showMainContent();
        loadFoodList();
    }

    private void showMainContent() {
        setContentView(R.layout.activity_main);

        editSearch = findViewById(R.id.editSearch);
        recyclerFoods = findViewById(R.id.recyclerFoods);
        textNoResults = findViewById(R.id.textNoResults);
        textLoading = findViewById(R.id.textLoading);

        foodRepository = new SheetsFoodRepository(this, credential);
        adapter = new FoodSearchAdapter(foodRepository.getFoodList(), this);

        recyclerFoods.setLayoutManager(new LinearLayoutManager(this));
        recyclerFoods.setAdapter(adapter);

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                adapter.filter(query);
                updateEmptyState(query);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void updateEmptyState(String query) {
        if (query.isEmpty()) {
            textNoResults.setVisibility(View.GONE);
            recyclerFoods.setVisibility(View.VISIBLE);
        } else if (adapter.getItemCount() == 0) {
            textNoResults.setVisibility(View.VISIBLE);
            recyclerFoods.setVisibility(View.GONE);
        } else {
            textNoResults.setVisibility(View.GONE);
            recyclerFoods.setVisibility(View.VISIBLE);
        }
    }

    private void loadFoodList() {
        textLoading.setVisibility(View.VISIBLE);

        new Thread(() -> {
            try {
                foodRepository.refreshFoodList();
                runOnUiThread(() -> {
                    textLoading.setVisibility(View.GONE);
                    adapter.updateFoods(foodRepository.getFoodList());
                });
            } catch (UserRecoverableAuthIOException e) {
                // Token expired — prompt re-authentication (T039)
                runOnUiThread(() -> {
                    textLoading.setVisibility(View.GONE);
                    startActivityForResult(e.getIntent(), RC_REAUTH);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    textLoading.setVisibility(View.GONE);
                    // Use cached data if available
                    if (foodRepository.getFoodList().isEmpty()) {
                        Toast.makeText(MainActivity.this,
                                R.string.error_no_network, Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }

    @Override
    public void onFoodSelected(Food food) {
        Intent intent = new Intent(this, FoodDetailActivity.class);
        intent.putExtra("food_json", new Gson().toJson(food));
        startActivity(intent);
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
        }
        return super.onOptionsItemSelected(item);
    }

    public GoogleAccountCredential getCredential() {
        return credential;
    }
}
