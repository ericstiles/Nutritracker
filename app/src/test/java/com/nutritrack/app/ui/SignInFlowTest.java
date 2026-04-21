package com.nutritrack.app.ui;

import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.Status;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SignInFlowTest {

    @Test
    public void developerErrorCode_shouldBe10() {
        // Verify the DEVELOPER_ERROR constant matches expected value
        // This is the code returned when OAuth client ID is not configured
        assertEquals(10, CommonStatusCodes.DEVELOPER_ERROR);
    }

    @Test
    public void apiException_shouldContainStatusCode() {
        ApiException exception = new ApiException(new Status(CommonStatusCodes.DEVELOPER_ERROR));

        assertEquals(CommonStatusCodes.DEVELOPER_ERROR, exception.getStatusCode());
    }

    @Test
    public void canceledCode_shouldBe16() {
        assertEquals(16, CommonStatusCodes.CANCELED);
    }

    @Test
    public void signInRequiredCode_shouldBe4() {
        assertEquals(4, CommonStatusCodes.SIGN_IN_REQUIRED);
    }
}
