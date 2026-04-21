package com.nutritrack.app.ui;

import android.content.Context;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class OnboardingSetupTest {

    @Mock
    private OnboardingStateChecker checker;

    @Mock
    private Context context;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void shouldNotBeCompleteWhenNeitherSignedInNorSheetIdSaved() {
        when(checker.isSignedIn(context)).thenReturn(false);
        when(checker.isSheetIdSaved(context)).thenReturn(false);
        when(checker.isSetupComplete(context)).thenCallRealMethod();

        assertFalse(checker.isSetupComplete(context));
    }

    @Test
    public void shouldNotBeCompleteWhenOnlySignedIn() {
        when(checker.isSignedIn(context)).thenReturn(true);
        when(checker.isSheetIdSaved(context)).thenReturn(false);
        when(checker.isSetupComplete(context)).thenCallRealMethod();

        assertFalse(checker.isSetupComplete(context));
    }

    @Test
    public void shouldNotBeCompleteWhenOnlySheetIdSaved() {
        when(checker.isSignedIn(context)).thenReturn(false);
        when(checker.isSheetIdSaved(context)).thenReturn(true);
        when(checker.isSetupComplete(context)).thenCallRealMethod();

        assertFalse(checker.isSetupComplete(context));
    }

    @Test
    public void shouldBeCompleteWhenBothSignedInAndSheetIdSaved() {
        when(checker.isSignedIn(context)).thenReturn(true);
        when(checker.isSheetIdSaved(context)).thenReturn(true);
        when(checker.isSetupComplete(context)).thenCallRealMethod();

        assertTrue(checker.isSetupComplete(context));
    }
}
