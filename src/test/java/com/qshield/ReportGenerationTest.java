package com.qshield;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import com.qshield.service.AppContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests CSV and PDF report generation using live SQLite data and OpenPDF verification.
 */
class ReportGenerationTest {

    @TempDir
    Path tempDir;

    @Test
    void exportsValidCsvAndPdfReportsContainingAllRequiredSections() throws Exception {
        AppContext ctx = new AppContext(tempDir.resolve("qshield-reports.db"));

        Path csvFile = tempDir.resolve("qshield-export.csv");
        ctx.getReportService().exportCsv(csvFile);
        assertTrue(Files.exists(csvFile));
        String csvContent = Files.readString(csvFile, StandardCharsets.UTF_8);
        assertTrue(csvContent.contains("QShield Quantum-Aware Cybersecurity Risk Assessment Report"));
        assertTrue(csvContent.contains("AST-0001"));
        assertTrue(csvContent.contains("RSA-2048"));
        assertTrue(csvContent.contains("PRIORITIZED 7-STEP PQC MIGRATION ROADMAP"));
        assertTrue(csvContent.contains("Continuous Monitoring"));

        Path pdfFile = tempDir.resolve("qshield-export.pdf");
        ctx.getReportService().exportPdf(pdfFile);
        assertTrue(Files.exists(pdfFile));
        assertTrue(Files.size(pdfFile) > 2000, "Generated PDF should be non-trivial");

        try (PdfReader reader = new PdfReader(Files.readAllBytes(pdfFile))) {
            assertTrue(reader.getNumberOfPages() >= 1);
            StringBuilder extracted = new StringBuilder();
            PdfTextExtractor extractor = new PdfTextExtractor(reader);
            for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                extracted.append(extractor.getTextFromPage(page)).append('\n');
            }
            String pdfText = extracted.toString();
            assertTrue(pdfText.contains("QShield"));
            assertTrue(pdfText.contains("Overall Assessment Summary"));
            assertTrue(pdfText.contains("AST-0001"));
            assertTrue(pdfText.contains("ML-KEM"));
            assertTrue(pdfText.contains("7-Step PQC Migration Roadmap"));
        }
    }
}
