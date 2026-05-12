package com.portfolio.reportservice.factory;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ExcelReportGenerator implements ReportGenerator {

    @Override
    public String getReportType() {
        return "EXCEL";
    }

    @Override
    public byte[] generate(Map<String, Object> summary, List<Map<String, Object>> holdings) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            // ─── Summary Sheet ────────────────────────────────────────────────
            Sheet summarySheet = workbook.createSheet("Portfolio Summary");
            CellStyle headerStyle = createHeaderStyle(workbook);

            Row titleRow = summarySheet.createRow(0);
            titleRow.createCell(0).setCellValue("Stock Portfolio Report");

            String[][] summaryData = {
                    {"Portfolio Name", String.valueOf(summary.getOrDefault("name", "N/A"))},
                    {"Total Invested ($)", String.valueOf(summary.getOrDefault("totalInvestedValue", "0.00"))},
                    {"Current Value ($)", String.valueOf(summary.getOrDefault("totalCurrentValue", "0.00"))},
                    {"Total Gain/Loss ($)", String.valueOf(summary.getOrDefault("totalGainLoss", "0.00"))},
                    {"Gain/Loss (%)", String.valueOf(summary.getOrDefault("totalGainLossPercent", "0.00"))},
                    {"Holdings Count", String.valueOf(summary.getOrDefault("holdingCount", 0))},
                    {"Currency", String.valueOf(summary.getOrDefault("currency", "USD"))},
            };

            for (int i = 0; i < summaryData.length; i++) {
                Row row = summarySheet.createRow(i + 2);
                Cell labelCell = row.createCell(0);
                labelCell.setCellValue(summaryData[i][0]);
                labelCell.setCellStyle(headerStyle);
                row.createCell(1).setCellValue(summaryData[i][1]);
            }
            summarySheet.autoSizeColumn(0);
            summarySheet.autoSizeColumn(1);

            // ─── Holdings Sheet ───────────────────────────────────────────────
            Sheet holdingsSheet = workbook.createSheet("Holdings");
            String[] columns = {"Symbol", "Quantity", "Buy Price ($)", "Current Price ($)", "Gain/Loss ($)", "G/L (%)"};

            Row headerRow = holdingsSheet.createRow(0);
            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNum = 1;
            for (Map<String, Object> holding : holdings) {
                Row row = holdingsSheet.createRow(rowNum++);
                row.createCell(0).setCellValue(String.valueOf(holding.getOrDefault("stockSymbol", "")));
                row.createCell(1).setCellValue(String.valueOf(holding.getOrDefault("quantity", "")));
                row.createCell(2).setCellValue(String.valueOf(holding.getOrDefault("buyPrice", "")));
                row.createCell(3).setCellValue(String.valueOf(holding.getOrDefault("currentPrice", "")));
                row.createCell(4).setCellValue(String.valueOf(holding.getOrDefault("gainLoss", "")));
                row.createCell(5).setCellValue(String.valueOf(holding.getOrDefault("gainLossPercent", "")));
            }

            for (int i = 0; i < columns.length; i++) {
                holdingsSheet.autoSizeColumn(i);
            }

            workbook.write(baos);
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Error generating Excel report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate Excel report", e);
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }
}
