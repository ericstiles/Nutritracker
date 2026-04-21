package com.nutritrack.app.cache;

import com.nutritrack.app.model.MealCategory;
import com.nutritrack.app.model.SheetEntry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

public class BackgroundSyncManagerTest {

    private DailyDataCache cache;

    @BeforeEach
    public void setUp() {
        cache = new DailyDataCache();
    }

    @Test
    public void enqueue_successOnFirstAttempt_noFailureCallback() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> failedDate = new AtomicReference<>(null);

        SyncOperation op = SyncOperation.forDelete("3/21",
                new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5));

        BackgroundSyncManager.enqueueForTest(op, attempt -> {
            // success on first attempt
            latch.countDown();
        }, (date, type) -> {
            failedDate.set(date);
        }, cache);

        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertNull(failedDate.get(), "Failure callback should not have been called");
    }

    @Test
    public void enqueue_successOnThirdAttempt_noFailureCallback() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> failedDate = new AtomicReference<>(null);
        AtomicInteger attempts = new AtomicInteger(0);

        SyncOperation op = SyncOperation.forDelete("3/21",
                new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5));

        BackgroundSyncManager.enqueueForTest(op, attempt -> {
            int count = attempts.incrementAndGet();
            if (count < 3) {
                throw new RuntimeException("Simulated failure " + count);
            }
            latch.countDown();
        }, (date, type) -> {
            failedDate.set(date);
        }, cache);

        assertTrue(latch.await(10, TimeUnit.SECONDS), "Should complete within reasonable time");
        assertNull(failedDate.get(), "Failure callback should not have been called");
        assertEquals(3, attempts.get());
    }

    @Test
    public void enqueue_threeFailures_callsOnSyncFailed() throws InterruptedException {
        CountDownLatch failLatch = new CountDownLatch(1);
        AtomicReference<String> failedDate = new AtomicReference<>(null);
        AtomicReference<SyncOperationType> failedType = new AtomicReference<>(null);

        SyncOperation op = SyncOperation.forDelete("3/21",
                new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5));

        BackgroundSyncManager.enqueueForTest(op, attempt -> {
            throw new RuntimeException("Always fails");
        }, (date, type) -> {
            failedDate.set(date);
            failedType.set(type);
            failLatch.countDown();
        }, cache);

        assertTrue(failLatch.await(15, TimeUnit.SECONDS),
                "Failure callback should fire within reasonable time");
        assertEquals("3/21", failedDate.get());
        assertEquals(SyncOperationType.DELETE, failedType.get());
    }

    @Test
    public void enqueue_threeFailures_invalidatesCache() throws InterruptedException {
        CountDownLatch failLatch = new CountDownLatch(1);
        cache.putForTest("3/21",
                DailyCacheEntry.ready("3/21",
                        com.nutritrack.app.model.DailyTotals.zero(),
                        java.util.Collections.emptyList()));

        SyncOperation op = SyncOperation.forDelete("3/21",
                new SheetEntry("Chicken", 1.0, MealCategory.LUNCH, 5));

        BackgroundSyncManager.enqueueForTest(op, attempt -> {
            throw new RuntimeException("Always fails");
        }, (date, type) -> {
            failLatch.countDown();
        }, cache);

        failLatch.await(15, TimeUnit.SECONDS);
        assertEquals(CacheState.DIRTY, cache.getCached("3/21").getState());
        assertFalse(cache.isReady("3/21"));
    }
}
