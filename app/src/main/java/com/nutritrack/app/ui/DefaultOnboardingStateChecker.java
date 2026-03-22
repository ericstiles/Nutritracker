package com.nutritrack.app.ui;

import android.content.Context;

import com.google.android.gms.auth.api.signin.GoogleSignIn;

public class DefaultOnboardingStateChecker implements OnboardingStateChecker {

    @Override
    public boolean isSignedIn(Context context) {
        return GoogleSignIn.getLastSignedInAccount(context) != null;
    }

    @Override
    public boolean isSheetIdSaved(Context context) {
        String id = SettingsActivity.getSpreadsheetId(context);
        return id != null && !id.isEmpty();
    }
}
