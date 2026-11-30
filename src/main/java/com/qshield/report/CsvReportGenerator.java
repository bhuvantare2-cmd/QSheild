package com.qshield.report;

import com.qshield.model.CryptoAsset;
import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.service.PqcRecommendationService.RoadmapStep;
import com.qshield.util.AppConfig;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

/**
 * Generates RFC-4180 compliant CSV assessment reports containing summary metrics,
 * inventory, risk breakdowns, PQC recommendations, and the 7-step roadmap.
 */
public class CsvReportGenerator {

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void export(ReportData data, Path outputPath) throws IOException {
        Path parent = outputPath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputPath, StandardCharsets.UTF_8)) {
            writeRow(writer, "QShield Quantum-Aware Cybersecurity Risk Assessment Report");
            writeRow(writer, "Organization", data.organizationName());
            writeRow(writer, "Assessment Date", data.generatedAt().format(DATE_TIME_FMT));
            writeRow(writer, "HNDL Threat Horizon (Years)", String.valueOf(data.quantumHorizonYears()));
            writeRow(writer, "Total Assets", String.valueOf(data.summary().totalAssets()));
            writeRow(writer, "Quantum-Vulnerable Assets", String.valueOf(data.summary().quantumVulnerableAssets()));
            writeRow(writer, "Urgent Migration Assets", String.valueOf(data.summary().urgentMigrationAssets()));
            writeRow(writer, "NIST PQC Adopted Assets", String.valueOf(data.summary().pqcSafeAssets()));
            writeRow(writer, "Overall Average Risk Score", String.format("%.1f / 100", data.summary().averageRiskScore()));
            writeRow(writer, "Migration Progress", String.format("%.0f%%", data.summary().migrationProgressRatio() * 100.0));
            writeRow(writer, "Disclaimer", AppConfig.ADVISORY_DISCLAIMER);
            writer.newLine();

            // Quantum Vulnerability Summary
            writeRow(writer, "QUANTUM VULNERABILITY CLASSIFICATION SUMMARY");
            writeRow(writer, "Classification", "Asset Count");
            for (QuantumThreatCategory cat : QuantumThreatCategory.values()) {
                writeRow(writer, cat.getDisplayName(), String.valueOf(data.summary().threatDistribution().getOrDefault(cat, 0)));
            }
            writer.newLine();

            // Asset Inventory, Risk Scoring & Recommendations
            writeRow(writer, "ASSET INVENTORY, RISK SCORING & MIGRATION RECOMMENDATIONS");
            writeRow(writer,
                    "Asset ID", "Asset Name", "Type", "Algorithm", "Key Size",
                    "Sensitivity", "Lifetime (Years)", "Exposure", "Owner/Dept",
                    "Quantum Classification", "Risk Score (0-100)", "Risk Level",
                    "Algo Base", "Key Adj", "Sensitivity Pts", "Lifetime Pts", "Exposure Pts", "HNDL Pts",
                    "Recommended PQC Target", "Migration Priority", "Migration Status", "Target Deadline",
                    "Complexity", "Scoring Explanation"
            );

            for (CryptoAsset asset : data.assets()) {
                RiskAssessment r = data.assessmentsByAssetId().get(asset.getId());
                MigrationRecommendation rec = data.recommendations().stream()
                        .filter(item -> item.getAssetId() == asset.getId())
                        .findFirst()
                        .orElse(null);
                MigrationPlan plan = data.plansByAssetId().get(asset.getId());

                writeRow(writer,
                        asset.getAssetCode(),
                        asset.getAssetName(),
                        asset.getAssetType().getDisplayName(),
                        asset.getAlgorithm(),
                        String.valueOf(asset.getKeySize()),
                        asset.getDataSensitivity().getDisplayName(),
                        String.valueOf(asset.getDataLifetimeYears()),
                        asset.getExposureLevel().getDisplayName(),
                        asset.getOwnerDepartment(),
                        r != null ? r.getQuantumThreatCategory().getDisplayName() : "Unassessed",
                        r != null ? String.valueOf(r.getTotalScore()) : "",
                        r != null ? r.getRiskLevel().getDisplayName() : "",
                        r != null ? String.valueOf(r.getAlgorithmBaseScore()) : "",
                        r != null ? String.valueOf(r.getKeySizeAdjustment()) : "",
                        r != null ? String.valueOf(r.getSensitivityScore()) : "",
                        r != null ? String.valueOf(r.getLifetimeScore()) : "",
                        r != null ? String.valueOf(r.getExposureScore()) : "",
                        r != null ? String.valueOf(r.getHndlBonusScore()) : "",
                        rec != null ? rec.getRecommendedTarget() : "",
                        plan != null ? plan.getPriority().getDisplayName() : (rec != null ? rec.getSuggestedPriority().getDisplayName() : ""),
                        plan != null ? plan.getStatus().getDisplayName() : "Not Started",
                        plan != null && plan.getDeadline() != null ? plan.getDeadline().toString() : "",
                        rec != null ? rec.getMigrationComplexity() : "",
                        r != null ? r.getExplanation() : ""
                );
            }
            writer.newLine();

            // Prioritized 7-Step Migration Roadmap
            writeRow(writer, "PRIORITIZED 7-STEP PQC MIGRATION ROADMAP");
            writeRow(writer, "Step", "Phase", "Objective", "Key Activities");
            for (RoadmapStep step : data.roadmapSteps()) {
                writeRow(writer,
                        String.valueOf(step.stepNumber()),
                        step.phaseName(),
                        step.objective(),
                        step.keyActivities()
                );
            }
        }
    }

    private static void writeRow(BufferedWriter writer, String... values) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(values[i]));
        }
        writer.write(sb.toString());
        writer.newLine();
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "\"\"";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
