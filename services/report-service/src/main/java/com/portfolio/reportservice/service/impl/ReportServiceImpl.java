package com.portfolio.reportservice.service.impl;

import com.portfolio.reportservice.entity.ReportMetadata;
import com.portfolio.reportservice.exception.custom.ResourceNotFoundException;
import com.portfolio.reportservice.factory.ReportGenerator;
import com.portfolio.reportservice.factory.ReportGeneratorFactory;
import com.portfolio.reportservice.feign.PortfolioFeignClient;
import com.portfolio.reportservice.repository.ReportMetadataRepository;
import com.portfolio.reportservice.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final ReportMetadataRepository reportMetadataRepository;
    private final PortfolioFeignClient portfolioFeignClient;
    private final ReportGeneratorFactory reportGeneratorFactory;

    public ReportServiceImpl(ReportMetadataRepository reportMetadataRepository,
                             PortfolioFeignClient portfolioFeignClient,
                             ReportGeneratorFactory reportGeneratorFactory) {
        this.reportMetadataRepository = reportMetadataRepository;
        this.portfolioFeignClient = portfolioFeignClient;
        this.reportGeneratorFactory = reportGeneratorFactory;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPortfolioSummary(Long portfolioId, Long userId) {
        return portfolioFeignClient.getPortfolioSummary(portfolioId, userId);
    }

    @Override
    @Transactional
    public byte[] exportReport(Long portfolioId, Long userId, String type) {
        Map<String, Object> summary = portfolioFeignClient.getPortfolioSummary(portfolioId, userId);
        List<Map<String, Object>> holdings = portfolioFeignClient.getHoldings(portfolioId, userId);

        ReportGenerator generator = reportGeneratorFactory.getGenerator(type);
        byte[] reportBytes = generator.generate(summary, holdings);

        String ext = type.equalsIgnoreCase("PDF") ? ".pdf" : ".xlsx";
        String fileName = "portfolio_" + portfolioId + "_" + LocalDateTime.now().toString().replace(":", "-") + ext;

        ReportMetadata metadata = ReportMetadata.builder()
                .userId(userId)
                .portfolioId(portfolioId)
                .reportType(type.toUpperCase())
                .fileName(fileName)
                .reportData(reportBytes)
                .build();
        reportMetadataRepository.save(metadata);

        log.info("Report generated: type={}, portfolioId={}, userId={}, fileName={}", type, portfolioId, userId, fileName);
        return reportBytes;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportMetadata> getReportHistory(Long userId) {
        return reportMetadataRepository.findByUserIdOrderByGeneratedAtDesc(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] downloadReport(Long reportId) {
        ReportMetadata metadata = reportMetadataRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + reportId));
        return metadata.getReportData();
    }
}
