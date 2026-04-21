package com.nutritrack.app.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CleanupCandidateTest {

    @Test
    public void shouldStoreAndReturnFields() {
        CleanupCandidate candidate = new CleanupCandidate("3/18", 42, 5);

        assertEquals("3/18", candidate.getTabName());
        assertEquals(42, candidate.getSheetId());
        assertEquals(5, candidate.getPosition());
    }
}
