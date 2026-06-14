package com.nutritrack.app.cache;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential;
import com.nutritrack.app.repository.SheetsEntryRepository;

/**
 * Manages background write-through sync operations with automatic retry.
 * Each operation is retried up to 3 times with a 1-second delay between attempts.
 * On exhaustion, invokes SyncFailureCallback on the main thread and marks the cache date as DIRTY.
 */
public class BackgroundSyncManager {

    private static final String TAG = "BackgroundSyncManager";
    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 1000;

    /** Interface for testable sync execution — production code passes a real repo-based executor. */
    interface SyncExecutor {
        void execute(int attempt) throws Exception;
    }

    public static void enqueue(SyncOperation op,
                               GoogleAccountCredential credential,
                               Context context,
                               SyncFailureCallback failureCallback,
                               DailyDataCache cache) {
        // Wrap callback to dispatch on main thread in production
        SyncFailureCallback mainThreadCallback = failureCallback == null ? null :
                (date, type) -> new Handler(Looper.getMainLooper()).post(
                        () -> failureCallback.onSyncFailed(date, type));
        enqueueForTest(op, attempt -> executeWithRepo(op, new SheetsEntryRepository(
                com.nutritrack.app.ui.SettingsActivity.getSpreadsheetId(context), credential)),
                mainThreadCallback, cache);
    }

    /**
     * Package-private for unit testing — allows injecting a custom executor.
     * Calls failureCallback directly (no Handler dispatch) so tests can use a CountDownLatch.
     */
    static void enqueueForTest(SyncOperation op,
                                SyncExecutor executor,
                                SyncFailureCallback failureCallback,
                                DailyDataCache cache) {
        new Thread(() -> {
            for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
                try {
                    executor.execute(attempt);
                    Log.d(TAG, "enqueue: sync SUCCESS for " + op.getDate()
                            + " op=" + op.getType() + " attempt=" + attempt);
                    return; // success — done
                } catch (Exception e) {
                    Log.w(TAG, "enqueue: sync FAILED for " + op.getDate()
                            + " op=" + op.getType() + " attempt=" + attempt, e);
                    if (attempt < MAX_RETRIES) {
                        try {
                            Thread.sleep(RETRY_DELAY_MS);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            return;
                        }
                    }
                }
            }

            // All retries exhausted
            Log.e(TAG, "enqueue: all retries exhausted for " + op.getDate() + " op=" + op.getType());
            cache.invalidate(op.getDate());

            if (failureCallback != null) {
                failureCallback.onSyncFailed(op.getDate(), op.getType());
            }
        }).start();
    }

    private static void executeWithRepo(SyncOperation op, SheetsEntryRepository repo) throws Exception {
        switch (op.getType()) {
            case ADD:
                repo.ensureDailyTabExists(op.getDate());
                repo.insertEntry(op.getFoodEntry(), op.getDate());
                break;
            case EDIT:
                repo.updateEntry(op.getDate(), op.getOldEntry(), op.getNewServings(), op.getNewMeal());
                break;
            case DELETE:
                repo.deleteEntry(op.getDate(), op.getOldEntry());
                break;
        }
    }
}
