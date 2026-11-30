package com.qshield;

import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskLevel;
import com.qshield.service.AppContext;
import com.qshield.service.DashboardAnalyticsService.DashboardSnapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests live SQLite aggregation in {@link com.qshield.service.DashboardAnalyticsService}.
 */
class DashboardAnalyticsTest {

    @TempDir
    Path tempDir;

    @Test
    void buildsAccurateMetricsAndBeforeAfterDataFromDatabase() {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-dashboard.db"));
        DashboardSnapshot snapshot = ctx.getDashboardAnalyticsService().buildSnapshot(10);

        assertEquals(8, snapshot.totalAssets());
        assertTrue(snapshot.quantumVulnerableAssets() >= 4);
        assertEquals(2, snapshot.pqcSafeAssets(), "Seed contains ML-KEM-768 and ML-DSA-65");
        assertTrue(snapshot.averageRiskScore() > 20.0 && snapshot.averageRiskScore() < 90.0);

        int riskSum = snapshot.riskDistribution().values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(8, riskSum);
        assertTrue(snapshot.riskDistribution().get(RiskLevel.CRITICAL) >= 1);

        int threatSum = snapshot.threatDistribution().values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(8, threatSum);
        assertTrue(snapshot.threatDistribution().get(QuantumThreatCategory.SHOR_VULNERABLE) >= 4);

        assertFalse(snapshot.beforeAfterComparison().isEmpty());
        assertTrue(snapshot.beforeAfterComparison().stream()
                .anyMatch(item -> item.projectedScore() < item.currentScore()));
    }
}
