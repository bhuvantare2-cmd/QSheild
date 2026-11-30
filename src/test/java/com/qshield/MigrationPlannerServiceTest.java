package com.qshield;

import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationPriority;
import com.qshield.model.MigrationStatus;
import com.qshield.service.AppContext;
import com.qshield.service.MigrationPlannerService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for Module 8: Migration Planner persistence and progress calculations.
 */
class MigrationPlannerServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void syncsPlansUpdatesStatusAndComputesWeightedProgressAcrossRestarts() {
        Path dbFile = tempDir.resolve("qshield-planner.db");
        AppContext ctx = new AppContext(dbFile);
        MigrationPlannerService planner = ctx.getMigrationPlannerService();

        List<MigrationPlan> plans = planner.getAllPlans();
        assertEquals(8, plans.size(), "Initial seed should create 8 migration plans");

        MigrationPlan first = plans.get(0);
        first.setPriority(MigrationPriority.CRITICAL);
        first.setStatus(MigrationStatus.COMPLETED);
        first.setTargetAlgorithm("ML-KEM-768");
        first.setDeadline(LocalDate.now().plusMonths(3));
        first.setImplementationNotes("Completed hybrid TLS rollout.");
        planner.savePlan(first, first.getAssetName());

        // Reload in fresh AppContext to confirm SQLite persistence
        AppContext restarted = new AppContext(dbFile);
        MigrationPlan reloaded = restarted.getMigrationPlannerService()
                .getPlanForAsset(first.getAssetId())
                .orElseThrow();
        assertEquals(MigrationStatus.COMPLETED, reloaded.getStatus());
        assertEquals("ML-KEM-768", reloaded.getTargetAlgorithm());
        assertEquals("Completed hybrid TLS rollout.", reloaded.getImplementationNotes());

        var summary = restarted.getMigrationPlannerService().calculateProgress();
        assertEquals(8, summary.totalPlans());
        assertTrue(summary.completedCount() >= 1);
        assertTrue(summary.progressRatio() > 0.0 && summary.progressRatio() <= 1.0);
    }
}
