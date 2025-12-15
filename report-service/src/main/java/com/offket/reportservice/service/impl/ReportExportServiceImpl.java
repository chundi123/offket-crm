package com.offket.reportservice.service.impl;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.offket.reportservice.dto.*;
import com.offket.reportservice.service.ReportExportService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class ReportExportServiceImpl implements ReportExportService {

    @Value("${report.export.pdf.title-font-size:18}")
    private int titleFontSize;

    @Value("${report.export.pdf.header-font-size:12}")
    private int headerFontSize;

    @Value("${report.export.pdf.default-font-size:10}")
    private int defaultFontSize;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // PDF Export Methods

    @Override
    public ByteArrayOutputStream exportToPdf(SalesReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // Title
            document.add(new Paragraph("Sales Report").setFontSize(titleFontSize).setBold());
            if (report.getStartDate() != null && report.getEndDate() != null) {
                document.add(new Paragraph("Period: " + formatDate(report.getStartDate()) + " to " + formatDate(report.getEndDate())));
            }

            // Summary metrics
            document.add(new Paragraph("\nSummary Metrics").setFontSize(headerFontSize).setBold());
            Table summaryTable = new Table(2);
            summaryTable.addCell("Total Deals").setBold();
            summaryTable.addCell(String.valueOf(report.getTotalDeals()));
            summaryTable.addCell("Won Deals").setBold();
            summaryTable.addCell(String.valueOf(report.getWonDeals()));
            summaryTable.addCell("Total Revenue").setBold();
            summaryTable.addCell(formatCurrency(report.getTotalRevenue()));
            summaryTable.addCell("Average Deal Value").setBold();
            summaryTable.addCell(formatCurrency(report.getAverageDealValue()));
            summaryTable.addCell("Conversion Rate").setBold();
            summaryTable.addCell(formatPercentage(report.getConversionRate()));
            document.add(summaryTable);

            // Deals by stage
            if (report.getDealsByStage() != null && !report.getDealsByStage().isEmpty()) {
                document.add(new Paragraph("\nDeals by Stage").setFontSize(headerFontSize).setBold());
                Table stageTable = new Table(2);
                stageTable.addCell("Stage").setBold();
                stageTable.addCell("Count").setBold();
                report.getDealsByStage().forEach((stage, count) -> {
                    stageTable.addCell(stage);
                    stageTable.addCell(String.valueOf(count));
                });
                document.add(stageTable);
            }

            document.close();
        } catch (Exception e) {
            log.error("Error exporting sales report to PDF", e);
            throw new RuntimeException("Failed to export PDF", e);
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportToPdf(SupportReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("Support Report").setFontSize(titleFontSize).setBold());
            if (report.getStartDate() != null && report.getEndDate() != null) {
                document.add(new Paragraph("Period: " + formatDate(report.getStartDate()) + " to " + formatDate(report.getEndDate())));
            }

            document.add(new Paragraph("\nSummary Metrics").setFontSize(headerFontSize).setBold());
            Table summaryTable = new Table(2);
            summaryTable.addCell("Total Tickets").setBold();
            summaryTable.addCell(String.valueOf(report.getTotalTickets()));
            summaryTable.addCell("Open Tickets").setBold();
            summaryTable.addCell(String.valueOf(report.getOpenTickets()));
            summaryTable.addCell("Resolved Tickets").setBold();
            summaryTable.addCell(String.valueOf(report.getResolvedTickets()));
            summaryTable.addCell("Average Resolution Time (Hours)").setBold();
            summaryTable.addCell(formatDouble(report.getAverageResolutionTimeHours()));
            document.add(summaryTable);

            if (report.getTicketsByStatus() != null && !report.getTicketsByStatus().isEmpty()) {
                document.add(new Paragraph("\nTickets by Status").setFontSize(headerFontSize).setBold());
                Table statusTable = new Table(2);
                statusTable.addCell("Status").setBold();
                statusTable.addCell("Count").setBold();
                report.getTicketsByStatus().forEach((status, count) -> {
                    statusTable.addCell(status);
                    statusTable.addCell(String.valueOf(count));
                });
                document.add(statusTable);
            }

            document.close();
        } catch (Exception e) {
            log.error("Error exporting support report to PDF", e);
            throw new RuntimeException("Failed to export PDF", e);
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportToPdf(FinanceReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("Finance Report").setFontSize(titleFontSize).setBold());
            if (report.getStartDate() != null && report.getEndDate() != null) {
                document.add(new Paragraph("Period: " + formatDate(report.getStartDate()) + " to " + formatDate(report.getEndDate())));
            }

            document.add(new Paragraph("\nFinancial Summary").setFontSize(headerFontSize).setBold());
            Table summaryTable = new Table(2);
            summaryTable.addCell("Total Revenue").setBold();
            summaryTable.addCell(formatCurrency(report.getTotalRevenue()));
            summaryTable.addCell("Total Expenses").setBold();
            summaryTable.addCell(formatCurrency(report.getTotalExpenses()));
            summaryTable.addCell("Net Profit").setBold();
            summaryTable.addCell(formatCurrency(report.getNetProfit()));
            summaryTable.addCell("Profit Margin").setBold();
            summaryTable.addCell(formatPercentage(report.getProfitMargin()));
            document.add(summaryTable);

            document.close();
        } catch (Exception e) {
            log.error("Error exporting finance report to PDF", e);
            throw new RuntimeException("Failed to export PDF", e);
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportToPdf(ProductivityReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            document.add(new Paragraph("Productivity Report").setFontSize(titleFontSize).setBold());
            if (report.getStartDate() != null && report.getEndDate() != null) {
                document.add(new Paragraph("Period: " + formatDate(report.getStartDate()) + " to " + formatDate(report.getEndDate())));
            }

            document.add(new Paragraph("\nSummary Metrics").setFontSize(headerFontSize).setBold());
            Table summaryTable = new Table(2);
            summaryTable.addCell("Total Tasks").setBold();
            summaryTable.addCell(String.valueOf(report.getTotalTasks()));
            summaryTable.addCell("Completed Tasks").setBold();
            summaryTable.addCell(String.valueOf(report.getCompletedTasks()));
            summaryTable.addCell("Completion Rate").setBold();
            summaryTable.addCell(formatPercentage(BigDecimal.valueOf(report.getCompletionRate())));
            summaryTable.addCell("Average Task Duration (Hours)").setBold();
            summaryTable.addCell(formatDouble(report.getAverageTaskDurationHours()));
            document.add(summaryTable);

            document.close();
        } catch (Exception e) {
            log.error("Error exporting productivity report to PDF", e);
            throw new RuntimeException("Failed to export PDF", e);
        }
        return baos;
    }

    // Excel Export Methods

    @Override
    public ByteArrayOutputStream exportToExcel(SalesReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sales Report");

            int rowNum = 0;
            Row titleRow = sheet.createRow(rowNum++);
            titleRow.createCell(0).setCellValue("Sales Report");
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));

            if (report.getStartDate() != null && report.getEndDate() != null) {
                Row periodRow = sheet.createRow(rowNum++);
                periodRow.createCell(0).setCellValue("Period: " + formatDate(report.getStartDate()) + " to " + formatDate(report.getEndDate()));
            }

            rowNum++;
            Row headerRow = sheet.createRow(rowNum++);
            headerRow.createCell(0).setCellValue("Metric");
            headerRow.createCell(1).setCellValue("Value");

            Row totalDealsRow = sheet.createRow(rowNum++);
            totalDealsRow.createCell(0).setCellValue("Total Deals");
            totalDealsRow.createCell(1).setCellValue(report.getTotalDeals());

            Row wonDealsRow = sheet.createRow(rowNum++);
            wonDealsRow.createCell(0).setCellValue("Won Deals");
            wonDealsRow.createCell(1).setCellValue(report.getWonDeals());

            Row revenueRow = sheet.createRow(rowNum++);
            revenueRow.createCell(0).setCellValue("Total Revenue");
            revenueRow.createCell(1).setCellValue(report.getTotalRevenue() != null ? report.getTotalRevenue().doubleValue() : 0);

            Row avgDealRow = sheet.createRow(rowNum++);
            avgDealRow.createCell(0).setCellValue("Average Deal Value");
            avgDealRow.createCell(1).setCellValue(report.getAverageDealValue() != null ? report.getAverageDealValue().doubleValue() : 0);

            Row conversionRow = sheet.createRow(rowNum++);
            conversionRow.createCell(0).setCellValue("Conversion Rate");
            conversionRow.createCell(1).setCellValue(report.getConversionRate() != null ? report.getConversionRate().doubleValue() : 0);

            // Deals by stage
            if (report.getDealsByStage() != null && !report.getDealsByStage().isEmpty()) {
                rowNum += 2;
                Row stageHeaderRow = sheet.createRow(rowNum++);
                stageHeaderRow.createCell(0).setCellValue("Stage");
                stageHeaderRow.createCell(1).setCellValue("Count");
                for (Map.Entry<String, Long> entry : report.getDealsByStage().entrySet()) {
                    Row stageRow = sheet.createRow(rowNum++);
                    stageRow.createCell(0).setCellValue(entry.getKey());
                    stageRow.createCell(1).setCellValue(entry.getValue());
                }
            }

            // Auto-size columns
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            workbook.write(baos);
        } catch (Exception e) {
            log.error("Error exporting sales report to Excel", e);
            throw new RuntimeException("Failed to export Excel", e);
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportToExcel(SupportReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Support Report");

            int rowNum = 0;
            Row titleRow = sheet.createRow(rowNum++);
            titleRow.createCell(0).setCellValue("Support Report");

            if (report.getStartDate() != null && report.getEndDate() != null) {
                Row periodRow = sheet.createRow(rowNum++);
                periodRow.createCell(0).setCellValue("Period: " + formatDate(report.getStartDate()) + " to " + formatDate(report.getEndDate()));
            }

            rowNum++;
            Row headerRow = sheet.createRow(rowNum++);
            headerRow.createCell(0).setCellValue("Metric");
            headerRow.createCell(1).setCellValue("Value");

            Row totalRow = sheet.createRow(rowNum++);
            totalRow.createCell(0).setCellValue("Total Tickets");
            totalRow.createCell(1).setCellValue(report.getTotalTickets());

            Row openRow = sheet.createRow(rowNum++);
            openRow.createCell(0).setCellValue("Open Tickets");
            openRow.createCell(1).setCellValue(report.getOpenTickets());

            Row resolvedRow = sheet.createRow(rowNum++);
            resolvedRow.createCell(0).setCellValue("Resolved Tickets");
            resolvedRow.createCell(1).setCellValue(report.getResolvedTickets());

            Row avgResRow = sheet.createRow(rowNum++);
            avgResRow.createCell(0).setCellValue("Average Resolution Time (Hours)");
            avgResRow.createCell(1).setCellValue(report.getAverageResolutionTimeHours() != null ? report.getAverageResolutionTimeHours() : 0);

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            workbook.write(baos);
        } catch (Exception e) {
            log.error("Error exporting support report to Excel", e);
            throw new RuntimeException("Failed to export Excel", e);
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportToExcel(FinanceReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Finance Report");

            int rowNum = 0;
            Row titleRow = sheet.createRow(rowNum++);
            titleRow.createCell(0).setCellValue("Finance Report");

            rowNum++;
            Row headerRow = sheet.createRow(rowNum++);
            headerRow.createCell(0).setCellValue("Metric");
            headerRow.createCell(1).setCellValue("Value");

            Row revenueRow = sheet.createRow(rowNum++);
            revenueRow.createCell(0).setCellValue("Total Revenue");
            revenueRow.createCell(1).setCellValue(report.getTotalRevenue() != null ? report.getTotalRevenue().doubleValue() : 0);

            Row expensesRow = sheet.createRow(rowNum++);
            expensesRow.createCell(0).setCellValue("Total Expenses");
            expensesRow.createCell(1).setCellValue(report.getTotalExpenses() != null ? report.getTotalExpenses().doubleValue() : 0);

            Row profitRow = sheet.createRow(rowNum++);
            profitRow.createCell(0).setCellValue("Net Profit");
            profitRow.createCell(1).setCellValue(report.getNetProfit() != null ? report.getNetProfit().doubleValue() : 0);

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            workbook.write(baos);
        } catch (Exception e) {
            log.error("Error exporting finance report to Excel", e);
            throw new RuntimeException("Failed to export Excel", e);
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportToExcel(ProductivityReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Productivity Report");

            int rowNum = 0;
            Row titleRow = sheet.createRow(rowNum++);
            titleRow.createCell(0).setCellValue("Productivity Report");

            rowNum++;
            Row headerRow = sheet.createRow(rowNum++);
            headerRow.createCell(0).setCellValue("Metric");
            headerRow.createCell(1).setCellValue("Value");

            Row totalRow = sheet.createRow(rowNum++);
            totalRow.createCell(0).setCellValue("Total Tasks");
            totalRow.createCell(1).setCellValue(report.getTotalTasks());

            Row completedRow = sheet.createRow(rowNum++);
            completedRow.createCell(0).setCellValue("Completed Tasks");
            completedRow.createCell(1).setCellValue(report.getCompletedTasks());

            Row completionRateRow = sheet.createRow(rowNum++);
            completionRateRow.createCell(0).setCellValue("Completion Rate");
            completionRateRow.createCell(1).setCellValue(report.getCompletionRate());

            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            workbook.write(baos);
        } catch (Exception e) {
            log.error("Error exporting productivity report to Excel", e);
            throw new RuntimeException("Failed to export Excel", e);
        }
        return baos;
    }

    // Helper methods
    private String formatDate(Instant instant) {
        return instant != null ? instant.atZone(java.time.ZoneId.systemDefault()).format(DATE_FORMATTER) : "";
    }

    private String formatCurrency(BigDecimal value) {
        return value != null ? "$" + value.setScale(2, java.math.RoundingMode.HALF_UP) : "$0.00";
    }

    private String formatPercentage(BigDecimal value) {
        return value != null ? value.setScale(2, java.math.RoundingMode.HALF_UP) + "%" : "0%";
    }

    private String formatDouble(Double value) {
        return value != null ? String.format("%.2f", value) : "0.00";
    }
}

