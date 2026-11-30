package com.qshield.report;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.qshield.model.CryptoAsset;
import com.qshield.model.MigrationPlan;
import com.qshield.model.MigrationRecommendation;
import com.qshield.model.QuantumThreatCategory;
import com.qshield.model.RiskAssessment;
import com.qshield.service.PqcRecommendationService.RoadmapStep;
import com.qshield.util.AppConfig;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

/**
 * Generates structured multi-section PDF cryptographic assessment reports via OpenPDF.
 */
public class PdfReportGenerator {

    private static final DateTimeFormatter DATE_TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final Color HEADER_DARK = new Color(15, 23, 42);
    private static final Color TABLE_ALT = new Color(241, 245, 249);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color BORDER_GRAY = new Color(203, 213, 225);

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, HEADER_DARK);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
    private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, ACCENT_BLUE);
    private static final Font TABLE_HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
    private static final Font CELL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, Color.BLACK);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, Color.BLACK);
    private static final Font BOLD_BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.BLACK);

    public void export(ReportData data, Path outputPath) throws IOException {
        Path parent = outputPath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Document document = new Document(PageSize.A4.rotate(), 32, 32, 32, 32);
        try (OutputStream out = Files.newOutputStream(outputPath)) {
            PdfWriter.getInstance(document, out);
            document.open();

            addHeaderSection(document, data);
            addExecutiveSummarySection(document, data);
            addQuantumClassificationSection(document, data);
            addInventoryAndRiskTable(document, data);
            addDetailedScoringAndRecommendations(document, data);
            addRoadmapSection(document, data);
            addDisclaimerSection(document);

            document.close();
        } catch (DocumentException e) {
            throw new IOException("Failed to build PDF report: " + e.getMessage(), e);
        }
    }

    private void addHeaderSection(Document doc, ReportData data) throws DocumentException {
        Paragraph title = new Paragraph("QShield — Quantum-Aware Cybersecurity Risk Assessment Report", TITLE_FONT);
        title.setSpacingAfter(4);
        doc.add(title);

        Paragraph meta = new Paragraph(
                String.format("Organization: %s   |   Assessment Date: %s   |   HNDL Horizon: %d Years",
                        data.organizationName(),
                        data.generatedAt().format(DATE_TIME_FMT),
                        data.quantumHorizonYears()),
                SUBTITLE_FONT
        );
        meta.setSpacingAfter(12);
        doc.add(meta);
    }

    private void addExecutiveSummarySection(Document doc, ReportData data) throws DocumentException {
        addSectionTitle(doc, "1. Overall Assessment Summary");

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);
        addTableHeaders(table, "Total Assets", "Quantum-Vulnerable", "Urgent Migration",
                "NIST PQC Adopted", "Avg Risk Score", "Migration Progress");

        addCell(table, String.valueOf(data.summary().totalAssets()), false);
        addCell(table, String.valueOf(data.summary().quantumVulnerableAssets()), false);
        addCell(table, String.valueOf(data.summary().urgentMigrationAssets()), false);
        addCell(table, String.valueOf(data.summary().pqcSafeAssets()), false);
        addCell(table, String.format("%.1f / 100", data.summary().averageRiskScore()), false);
        addCell(table, String.format("%.0f%%", data.summary().migrationProgressRatio() * 100.0), false);
        doc.add(table);
    }

    private void addQuantumClassificationSection(Document doc, ReportData data) throws DocumentException {
        addSectionTitle(doc, "2. Quantum Vulnerability Classification Summary");

        PdfPTable table = new PdfPTable(new float[]{2.5f, 1.0f, 5.5f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);
        addTableHeaders(table, "Quantum Classification", "Asset Count", "Technical Threat Summary");

        boolean alt = false;
        for (QuantumThreatCategory cat : QuantumThreatCategory.values()) {
            addCell(table, cat.getDisplayName(), alt);
            addCell(table, String.valueOf(data.summary().threatDistribution().getOrDefault(cat, 0)), alt);
            addCell(table, cat.getSummary(), alt);
            alt = !alt;
        }
        doc.add(table);
    }

    private void addInventoryAndRiskTable(Document doc, ReportData data) throws DocumentException {
        addSectionTitle(doc, "3. Cryptographic Asset Inventory & Risk Summary");

        PdfPTable table = new PdfPTable(new float[]{1.0f, 2.2f, 1.3f, 1.4f, 0.8f, 1.1f, 1.0f, 1.3f, 1.0f, 1.4f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(14);
        addTableHeaders(table, "Asset ID", "Asset Name", "Category", "Algorithm", "Key",
                "Sensitivity", "Lifetime", "Exposure", "Score", "Plan Status");

        boolean alt = false;
        for (CryptoAsset asset : data.assets()) {
            RiskAssessment r = data.assessmentsByAssetId().get(asset.getId());
            MigrationPlan plan = data.plansByAssetId().get(asset.getId());
            String scoreLabel = r != null ? r.getTotalScore() + " (" + r.getRiskLevel().getDisplayName() + ")" : "N/A";
            String statusLabel = plan != null ? plan.getStatus().getDisplayName() : "Not Started";

            addCell(table, asset.getAssetCode(), alt);
            addCell(table, asset.getAssetName(), alt);
            addCell(table, asset.getAssetType().getDisplayName(), alt);
            addCell(table, asset.getAlgorithm(), alt);
            addCell(table, String.valueOf(asset.getKeySize()), alt);
            addCell(table, asset.getDataSensitivity().getDisplayName(), alt);
            addCell(table, asset.getDataLifetimeYears() + " yr", alt);
            addCell(table, asset.getExposureLevel().getDisplayName(), alt);
            addCell(table, scoreLabel, alt);
            addCell(table, statusLabel, alt);
            alt = !alt;
        }
        doc.add(table);
    }

    private void addDetailedScoringAndRecommendations(Document doc, ReportData data) throws DocumentException {
        addSectionTitle(doc, "4. Detailed Risk Scoring & PQC Migration Recommendations");

        for (MigrationRecommendation rec : data.recommendations()) {
            RiskAssessment r = data.assessmentsByAssetId().get(rec.getAssetId());
            Paragraph itemHeader = new Paragraph(
                    String.format("%s — %s (%s) | Score: %d/100 (%s) | Priority: %s",
                            rec.getAssetCode(), rec.getAssetName(), rec.getCurrentAlgorithm(),
                            rec.getRiskScore(), rec.getRiskLevel().getDisplayName(),
                            rec.getSuggestedPriority().getDisplayName()),
                    BOLD_BODY_FONT
            );
            itemHeader.setSpacingBefore(4);
            doc.add(itemHeader);

            if (r != null) {
                Paragraph factors = new Paragraph(
                        String.format("Scoring Breakdown: Algo Base (%d) + Key Adj (%+d) + Sensitivity (%d) + Lifetime (%d) + Exposure (%d) + HNDL (%d) = %d/100",
                                r.getAlgorithmBaseScore(), r.getKeySizeAdjustment(), r.getSensitivityScore(),
                                r.getLifetimeScore(), r.getExposureScore(), r.getHndlBonusScore(), r.getTotalScore()),
                        BODY_FONT
                );
                doc.add(factors);
            }

            Paragraph recDetails = new Paragraph(
                    String.format("Target: %s | Complexity: %s%nRationale: %s%nTrade-offs: %s",
                            rec.getRecommendedTarget(),
                            rec.getMigrationComplexity(),
                            rec.getRationale(),
                            rec.getSizeAndPerformanceImpact()),
                    BODY_FONT
            );
            recDetails.setSpacingAfter(6);
            doc.add(recDetails);
        }
    }

    private void addRoadmapSection(Document doc, ReportData data) throws DocumentException {
        addSectionTitle(doc, "5. Prioritized 7-Step PQC Migration Roadmap");

        PdfPTable table = new PdfPTable(new float[]{0.6f, 1.8f, 3.3f, 4.3f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);
        addTableHeaders(table, "Step", "Phase", "Objective", "Key Engineering Activities");

        boolean alt = false;
        for (RoadmapStep step : data.roadmapSteps()) {
            addCell(table, String.valueOf(step.stepNumber()), alt);
            addCell(table, step.phaseName(), alt);
            addCell(table, step.objective(), alt);
            addCell(table, step.keyActivities(), alt);
            alt = !alt;
        }
        doc.add(table);
    }

    private void addDisclaimerSection(Document doc) throws DocumentException {
        Paragraph notice = new Paragraph("Methodology & Scope Disclaimer: " + AppConfig.ADVISORY_DISCLAIMER, SUBTITLE_FONT);
        notice.setSpacingBefore(6);
        doc.add(notice);
    }

    private static void addSectionTitle(Document doc, String text) throws DocumentException {
        Paragraph p = new Paragraph(text, SECTION_FONT);
        p.setSpacingBefore(8);
        p.setSpacingAfter(6);
        doc.add(p);
    }

    private static void addTableHeaders(PdfPTable table, String... headers) {
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, TABLE_HEADER_FONT));
            cell.setBackgroundColor(HEADER_DARK);
            cell.setBorderColor(BORDER_GRAY);
            cell.setPadding(6);
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
        }
    }

    private static void addCell(PdfPTable table, String text, boolean shaded) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", CELL_FONT));
        if (shaded) {
            cell.setBackgroundColor(TABLE_ALT);
        }
        cell.setBorderColor(BORDER_GRAY);
        cell.setPadding(5);
        table.addCell(cell);
    }
}
