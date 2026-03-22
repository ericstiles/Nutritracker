package com.nutritrack.app.ui;

import android.content.Context;

public interface OnboardingStateChecker {
    boolean isSignedIn(Context context);
    boolean isSheetIdSaved(Context context);

    default boolean isSetupComplete(Context context) {
        return isSignedIn(context) && isSheetIdSaved(context);
    }
}
