package com.portfolio.reportservice.controller;

import com.portfolio.reportservice.entity.ReportMetadata;
import com.portfolio.reportservice.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Portfolio report generation and export")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/portfolio-summary")
    @Operation(summary = "Get portfolio summary data (JSON)")
    public ResponseEntity<Map<String, Object>> getPortfolioSummary(
            @RequestParam Long portfolioId,
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(reportService.getPortfolioSummary(portfolioId, userId));
    }

    @GetMapping("/export")
    @Operation(summary = "Export portfolio report as PDF or Excel")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam Long portfolioId,
            @RequestParam(defaultValue = "PDF") String type,
            @RequestHeader("X-User-Id") Long userId) {

        byte[] report = reportService.exportReport(portfolioId, userId, type);

        MediaType mediaType = type.equalsIgnoreCase("PDF")
                ? MediaType.APPLICATION_PDF
                : MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        String ext = type.equalsIgnoreCase("PDF") ? ".pdf" : ".xlsx";
        String filename = "portfolio_report" + ext;

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(report);
    }

    @GetMapping("/history")
    @Operation(summary = "View previously generated reports")
    public ResponseEntity<List<ReportMetadata>> getReportHistory(@RequestHeader("X-User-Id") Long userId) {
        // Avoid sending full binary data in list — return metadata only
        List<ReportMetadata> history = reportService.getReportHistory(userId);
        history.forEach(r -> r.setReportData(null)); // strip binary for listing
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Re-download a previously generated report")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long id) {
        byte[] data = reportService.downloadReport(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"report_" + id + ".bin\"")
                .body(data);
    }
}
