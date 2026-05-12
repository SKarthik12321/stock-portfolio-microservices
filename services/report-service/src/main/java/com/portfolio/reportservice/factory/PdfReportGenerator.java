package com.portfolio.reportservice.factory;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class PdfReportGenerator implements ReportGenerator {

    @Override
    public String getReportType() {
        return "PDF";
    }

    @Override
    public byte[] generate(Map<String, Object> summary, List<Map<String, Object>> holdings) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Title
            document.add(new Paragraph("Stock Portfolio Report")
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("Generated: " + LocalDateTime.now())
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER));

            document.add(new Paragraph("\n"));

            // Summary Section
            document.add(new Paragraph("Portfolio Summary").setFontSize(14).setBold());
            document.add(new Paragraph("Portfolio Name: " + summary.getOrDefault("name", "N/A")));
            document.add(new Paragraph("Total Invested: $" + summary.getOrDefault("totalInvestedValue", "0.00")));
            document.add(new Paragraph("Current Value:  $" + summary.getOrDefault("totalCurrentValue", "0.00")));
            document.add(new Paragraph("Total Gain/Loss: $" + summary.getOrDefault("totalGainLoss", "0.00")
                    + " (" + summary.getOrDefault("totalGainLossPercent", "0.00") + "%)"));
            document.add(new Paragraph("Holdings Count: " + summary.getOrDefault("holdingCount", 0)));

            document.add(new Paragraph("\n"));

            // Holdings Table
            document.add(new Paragraph("Holdings Detail").setFontSize(14).setBold());

            Table table = new Table(UnitValue.createPercentArray(new float[]{2, 2, 2, 2, 2, 2}))
                    .useAllAvailableWidth();

            // Header row
            String[] headers = {"Symbol", "Quantity", "Buy Price", "Current Price", "Gain/Loss", "G/L %"};
            for (String header : headers) {
                table.addHeaderCell(new Cell()
                        .add(new Paragraph(header).setBold())
                        .setBackgroundColor(ColorConstants.LIGHT_GRAY));
            }

            // Data rows
            for (Map<String, Object> holding : holdings) {
                table.addCell(String.valueOf(holding.getOrDefault("stockSymbol", "")));
                table.addCell(String.valueOf(holding.getOrDefault("quantity", "")));
                table.addCell("$" + holding.getOrDefault("buyPrice", ""));
                table.addCell("$" + holding.getOrDefault("currentPrice", ""));
                table.addCell("$" + holding.getOrDefault("gainLoss", ""));
                table.addCell(holding.getOrDefault("gainLossPercent", "") + "%");
            }

            document.add(table);
            document.close();

            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Error generating PDF report: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate PDF report", e);
        }
    }
}
