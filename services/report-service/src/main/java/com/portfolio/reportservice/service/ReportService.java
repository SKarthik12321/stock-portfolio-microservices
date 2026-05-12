package com.portfolio.reportservice.service;

import com.portfolio.reportservice.entity.ReportMetadata;

import java.util.List;
import java.util.Map;

public interface ReportService {
    Map<String, Object> getPortfolioSummary(Long portfolioId, Long userId);
    byte[] exportReport(Long portfolioId, Long userId, String type);
    List<ReportMetadata> getReportHistory(Long userId);
    byte[] downloadReport(Long reportId);
}
