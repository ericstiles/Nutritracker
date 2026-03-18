package com.nutritrack.app.repository;

import com.nutritrack.app.model.CleanupCandidate;
import com.nutritrack.app.model.CleanupResult;

import java.util.List;

public interface SheetCleanupRepository {

    List<CleanupCandidate> findCleanupCandidates(int tabDeleteCount) throws Exception;

    CleanupResult deleteSheets(List<CleanupCandidate> candidates) throws Exception;
}
