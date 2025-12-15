package com.offket.crm.serviceimpl;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.offket.crm.dto.*;
import com.offket.crm.service.ReportExportService;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class ReportExportServiceImpl implements ReportExportService {

    // Sales/Deal Reports
    @Override
    public ByteArrayOutputStream exportSalesReportToPdf(SalesReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Title
            document.add(new Paragraph("Sales Report")
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20));

            // Timestamp
            document.add(new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(20));

            // Summary table
            float[] columnWidths = {3, 2};
            Table summaryTable = new Table(columnWidths);
            summaryTable.addHeaderCell(createHeaderCell("Metric"));
            summaryTable.addHeaderCell(createHeaderCell("Value"));

            summaryTable.addCell(createCell("Total Deals"));
            summaryTable.addCell(createCell(String.valueOf(report.getTotalDeals())));

            summaryTable.addCell(createCell("Total Open Value"));
            summaryTable.addCell(createCell(String.format("$%.2f", report.getTotalOpenValue())));

            summaryTable.addCell(createCell("Total Won Value"));
            summaryTable.addCell(createCell(String.format("$%.2f", report.getTotalWonValue())));

            summaryTable.addCell(createCell("Total Lost Value"));
            summaryTable.addCell(createCell(String.format("$%.2f", report.getTotalLostValue())));

            document.add(summaryTable);

            // Deals by stage table
            if (report.getDealsByStage() != null && !report.getDealsByStage().isEmpty()) {
                document.add(new Paragraph("Deals by Stage")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));

                Table stageTable = new Table(columnWidths);
                stageTable.addHeaderCell(createHeaderCell("Stage"));
                stageTable.addHeaderCell(createHeaderCell("Count"));

                for (Map.Entry<String, Long> entry : report.getDealsByStage().entrySet()) {
                    stageTable.addCell(createCell(entry.getKey()));
                    stageTable.addCell(createCell(String.valueOf(entry.getValue())));
                }

                document.add(stageTable);
            }

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportSalesReportToExcel(SalesReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Sales Report");

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Sales Report");
            titleCell.setCellStyle(createTitleStyle(workbook));

            // Timestamp row
            Row timestampRow = sheet.createRow(1);
            Cell timestampCell = timestampRow.createCell(0);
            timestampCell.setCellValue("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            // Header row
            Row headerRow = sheet.createRow(3);
            Cell header1 = headerRow.createCell(0);
            header1.setCellValue("Metric");
            header1.setCellStyle(createHeaderStyle(workbook));

            Cell header2 = headerRow.createCell(1);
            header2.setCellValue("Value");
            header2.setCellStyle(createHeaderStyle(workbook));

            // Data rows
            int rowNum = 4;
            Row row1 = sheet.createRow(rowNum++);
            row1.createCell(0).setCellValue("Total Deals");
            row1.createCell(1).setCellValue(report.getTotalDeals());

            Row row2 = sheet.createRow(rowNum++);
            row2.createCell(0).setCellValue("Total Open Value");
            row2.createCell(1).setCellValue(report.getTotalOpenValue());

            Row row3 = sheet.createRow(rowNum++);
            row3.createCell(0).setCellValue("Total Won Value");
            row3.createCell(1).setCellValue(report.getTotalWonValue());

            Row row4 = sheet.createRow(rowNum++);
            row4.createCell(0).setCellValue("Total Lost Value");
            row4.createCell(1).setCellValue(report.getTotalLostValue());

            // Deals by stage
            if (report.getDealsByStage() != null && !report.getDealsByStage().isEmpty()) {
                rowNum++;
                Row stageHeader = sheet.createRow(rowNum++);
                Cell stageHeader1 = stageHeader.createCell(0);
                stageHeader1.setCellValue("Stage");
                stageHeader1.setCellStyle(createHeaderStyle(workbook));

                Cell stageHeader2 = stageHeader.createCell(1);
                stageHeader2.setCellValue("Count");
                stageHeader2.setCellStyle(createHeaderStyle(workbook));

                for (Map.Entry<String, Long> entry : report.getDealsByStage().entrySet()) {
                    Row stageRow = sheet.createRow(rowNum++);
                    stageRow.createCell(0).setCellValue(entry.getKey());
                    stageRow.createCell(1).setCellValue(entry.getValue());
                }
            }

            // Auto-size columns
            for (int i = 0; i < 2; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    // Lead Reports
    @Override
    public ByteArrayOutputStream exportLeadReportToPdf(LeadReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Title
            document.add(new Paragraph("Lead Report")
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20));

            // Timestamp
            document.add(new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(20));

            // Summary table
            float[] columnWidths = {3, 2};
            Table summaryTable = new Table(columnWidths);
            summaryTable.addHeaderCell(createHeaderCell("Metric"));
            summaryTable.addHeaderCell(createHeaderCell("Value"));

            summaryTable.addCell(createCell("Total Leads"));
            summaryTable.addCell(createCell(String.valueOf(report.getTotalLeads())));

            document.add(summaryTable);

            // Leads by status table
            if (report.getLeadsByStatus() != null && !report.getLeadsByStatus().isEmpty()) {
                document.add(new Paragraph("Leads by Status")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));

                Table statusTable = new Table(columnWidths);
                statusTable.addHeaderCell(createHeaderCell("Status"));
                statusTable.addHeaderCell(createHeaderCell("Count"));

                for (Map.Entry<String, Long> entry : report.getLeadsByStatus().entrySet()) {
                    statusTable.addCell(createCell(entry.getKey()));
                    statusTable.addCell(createCell(String.valueOf(entry.getValue())));
                }

                document.add(statusTable);
            }

            // Leads by source table
            if (report.getLeadsBySource() != null && !report.getLeadsBySource().isEmpty()) {
                document.add(new Paragraph("Leads by Source")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));

                Table sourceTable = new Table(columnWidths);
                sourceTable.addHeaderCell(createHeaderCell("Source"));
                sourceTable.addHeaderCell(createHeaderCell("Count"));

                for (Map.Entry<String, Long> entry : report.getLeadsBySource().entrySet()) {
                    sourceTable.addCell(createCell(entry.getKey()));
                    sourceTable.addCell(createCell(String.valueOf(entry.getValue())));
                }

                document.add(sourceTable);
            }

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportLeadReportToExcel(LeadReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Lead Report");

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Lead Report");
            titleCell.setCellStyle(createTitleStyle(workbook));

            // Timestamp row
            Row timestampRow = sheet.createRow(1);
            Cell timestampCell = timestampRow.createCell(0);
            timestampCell.setCellValue("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            // Header row
            Row headerRow = sheet.createRow(3);
            Cell header1 = headerRow.createCell(0);
            header1.setCellValue("Metric");
            header1.setCellStyle(createHeaderStyle(workbook));

            Cell header2 = headerRow.createCell(1);
            header2.setCellValue("Value");
            header2.setCellStyle(createHeaderStyle(workbook));

            // Data rows
            int rowNum = 4;
            Row row1 = sheet.createRow(rowNum++);
            row1.createCell(0).setCellValue("Total Leads");
            row1.createCell(1).setCellValue(report.getTotalLeads());

            // Leads by status
            if (report.getLeadsByStatus() != null && !report.getLeadsByStatus().isEmpty()) {
                rowNum++;
                Row statusHeader = sheet.createRow(rowNum++);
                Cell statusHeader1 = statusHeader.createCell(0);
                statusHeader1.setCellValue("Status");
                statusHeader1.setCellStyle(createHeaderStyle(workbook));

                Cell statusHeader2 = statusHeader.createCell(1);
                statusHeader2.setCellValue("Count");
                statusHeader2.setCellStyle(createHeaderStyle(workbook));

                for (Map.Entry<String, Long> entry : report.getLeadsByStatus().entrySet()) {
                    Row statusRow = sheet.createRow(rowNum++);
                    statusRow.createCell(0).setCellValue(entry.getKey());
                    statusRow.createCell(1).setCellValue(entry.getValue());
                }
            }

            // Leads by source
            if (report.getLeadsBySource() != null && !report.getLeadsBySource().isEmpty()) {
                rowNum++;
                Row sourceHeader = sheet.createRow(rowNum++);
                Cell sourceHeader1 = sourceHeader.createCell(0);
                sourceHeader1.setCellValue("Source");
                sourceHeader1.setCellStyle(createHeaderStyle(workbook));

                Cell sourceHeader2 = sourceHeader.createCell(1);
                sourceHeader2.setCellValue("Count");
                sourceHeader2.setCellStyle(createHeaderStyle(workbook));

                for (Map.Entry<String, Long> entry : report.getLeadsBySource().entrySet()) {
                    Row sourceRow = sheet.createRow(rowNum++);
                    sourceRow.createCell(0).setCellValue(entry.getKey());
                    sourceRow.createCell(1).setCellValue(entry.getValue());
                }
            }

            // Auto-size columns
            for (int i = 0; i < 2; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    // Ticket Reports
    @Override
    public ByteArrayOutputStream exportTicketReportToPdf(TicketReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            // Title
            document.add(new Paragraph("Ticket Report")
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20));

            // Timestamp
            document.add(new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(20));

            // Summary table
            float[] columnWidths = {3, 2};
            Table summaryTable = new Table(columnWidths);
            summaryTable.addHeaderCell(createHeaderCell("Metric"));
            summaryTable.addHeaderCell(createHeaderCell("Value"));

            summaryTable.addCell(createCell("Total Tickets"));
            summaryTable.addCell(createCell(String.valueOf(report.getTotalTickets())));

            if (report.getAvgResolutionTimeHours() != null) {
                summaryTable.addCell(createCell("Average Resolution Time (Hours)"));
                summaryTable.addCell(createCell(String.format("%.2f", report.getAvgResolutionTimeHours())));
            }

            document.add(summaryTable);

            // Tickets by status table
            if (report.getTicketsByStatus() != null && !report.getTicketsByStatus().isEmpty()) {
                document.add(new Paragraph("Tickets by Status")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));

                Table statusTable = new Table(columnWidths);
                statusTable.addHeaderCell(createHeaderCell("Status"));
                statusTable.addHeaderCell(createHeaderCell("Count"));

                for (Map.Entry<String, Long> entry : report.getTicketsByStatus().entrySet()) {
                    statusTable.addCell(createCell(entry.getKey()));
                    statusTable.addCell(createCell(String.valueOf(entry.getValue())));
                }

                document.add(statusTable);
            }

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportTicketReportToExcel(TicketReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Ticket Report");

            // Title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Ticket Report");
            titleCell.setCellStyle(createTitleStyle(workbook));

            // Timestamp row
            Row timestampRow = sheet.createRow(1);
            Cell timestampCell = timestampRow.createCell(0);
            timestampCell.setCellValue("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            // Header row
            Row headerRow = sheet.createRow(3);
            Cell header1 = headerRow.createCell(0);
            header1.setCellValue("Metric");
            header1.setCellStyle(createHeaderStyle(workbook));

            Cell header2 = headerRow.createCell(1);
            header2.setCellValue("Value");
            header2.setCellStyle(createHeaderStyle(workbook));

            // Data rows
            int rowNum = 4;
            Row row1 = sheet.createRow(rowNum++);
            row1.createCell(0).setCellValue("Total Tickets");
            row1.createCell(1).setCellValue(report.getTotalTickets());

            if (report.getAvgResolutionTimeHours() != null) {
                Row row2 = sheet.createRow(rowNum++);
                row2.createCell(0).setCellValue("Average Resolution Time (Hours)");
                row2.createCell(1).setCellValue(report.getAvgResolutionTimeHours());
            }

            // Tickets by status
            if (report.getTicketsByStatus() != null && !report.getTicketsByStatus().isEmpty()) {
                rowNum++;
                Row statusHeader = sheet.createRow(rowNum++);
                Cell statusHeader1 = statusHeader.createCell(0);
                statusHeader1.setCellValue("Status");
                statusHeader1.setCellStyle(createHeaderStyle(workbook));

                Cell statusHeader2 = statusHeader.createCell(1);
                statusHeader2.setCellValue("Count");
                statusHeader2.setCellStyle(createHeaderStyle(workbook));

                for (Map.Entry<String, Long> entry : report.getTicketsByStatus().entrySet()) {
                    Row statusRow = sheet.createRow(rowNum++);
                    statusRow.createCell(0).setCellValue(entry.getKey());
                    statusRow.createCell(1).setCellValue(entry.getValue());
                }
            }

            // Auto-size columns
            for (int i = 0; i < 2; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(baos);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    // Dashboard/Combined Reports
    @Override
    public ByteArrayOutputStream exportDashboardReportToPdf(DashboardReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            PdfWriter writer = new PdfWriter(baos);
            PdfDocument pdfDoc = new PdfDocument(writer);
            Document document = new Document(pdfDoc);

            document.add(new Paragraph("Dashboard Report")
                    .setFontSize(20)
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20));

            document.add(new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.RIGHT)
                    .setMarginBottom(20));

            // Add each section
            if (report.getLeads() != null) {
                document.add(new Paragraph("Lead Report Summary")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));
                
                float[] columnWidths = {3, 2};
                Table leadTable = new Table(columnWidths);
                leadTable.addHeaderCell(createHeaderCell("Metric"));
                leadTable.addHeaderCell(createHeaderCell("Value"));
                
                leadTable.addCell(createCell("Total Leads"));
                leadTable.addCell(createCell(String.valueOf(report.getLeads().getTotalLeads())));
                
                document.add(leadTable);
            }

            if (report.getSales() != null) {
                document.add(new Paragraph("Sales Report Summary")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));
                
                float[] columnWidths = {3, 2};
                Table salesTable = new Table(columnWidths);
                salesTable.addHeaderCell(createHeaderCell("Metric"));
                salesTable.addHeaderCell(createHeaderCell("Value"));
                
                salesTable.addCell(createCell("Total Deals"));
                salesTable.addCell(createCell(String.valueOf(report.getSales().getTotalDeals())));
                
                salesTable.addCell(createCell("Total Won Value"));
                salesTable.addCell(createCell(String.format("$%.2f", report.getSales().getTotalWonValue())));
                
                document.add(salesTable);
            }

            if (report.getTasks() != null) {
                document.add(new Paragraph("Task Report Summary")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));
                
                float[] columnWidths = {3, 2};
                Table taskTable = new Table(columnWidths);
                taskTable.addHeaderCell(createHeaderCell("Metric"));
                taskTable.addHeaderCell(createHeaderCell("Value"));
                
                taskTable.addCell(createCell("Total Tasks"));
                taskTable.addCell(createCell(String.valueOf(report.getTasks().getTotalTasks())));
                
                taskTable.addCell(createCell("Overdue Tasks"));
                taskTable.addCell(createCell(String.valueOf(report.getTasks().getOverdueTasks())));
                
                document.add(taskTable);
            }

            if (report.getSupport() != null) {
                document.add(new Paragraph("Support Report Summary")
                        .setFontSize(16)
                        .setMarginTop(20)
                        .setMarginBottom(10));
                
                float[] columnWidths = {3, 2};
                Table supportTable = new Table(columnWidths);
                supportTable.addHeaderCell(createHeaderCell("Metric"));
                supportTable.addHeaderCell(createHeaderCell("Value"));
                
                supportTable.addCell(createCell("Total Tickets"));
                supportTable.addCell(createCell(String.valueOf(report.getSupport().getTotalTickets())));
                
                if (report.getSupport().getAvgResolutionTimeHours() != null) {
                    supportTable.addCell(createCell("Avg Resolution Time (Hours)"));
                    supportTable.addCell(createCell(String.format("%.2f", report.getSupport().getAvgResolutionTimeHours())));
                }
                
                document.add(supportTable);
            }

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    @Override
    public ByteArrayOutputStream exportDashboardReportToExcel(DashboardReportResponse report) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            // Create separate sheets for each report type
            if (report.getLeads() != null) {
                Sheet leadSheet = workbook.createSheet("Leads");
                Row leadHeader = leadSheet.createRow(0);
                Cell leadHeaderCell = leadHeader.createCell(0);
                leadHeaderCell.setCellValue("Lead Report");
                leadHeaderCell.setCellStyle(createTitleStyle(workbook));
                
                Row leadDataRow = leadSheet.createRow(2);
                leadDataRow.createCell(0).setCellValue("Total Leads");
                leadDataRow.createCell(1).setCellValue(report.getLeads().getTotalLeads());
                
                // Style header row
                Row leadMetricHeader = leadSheet.createRow(1);
                Cell metricHeader1 = leadMetricHeader.createCell(0);
                metricHeader1.setCellValue("Metric");
                metricHeader1.setCellStyle(createHeaderStyle(workbook));
                
                Cell metricHeader2 = leadMetricHeader.createCell(1);
                metricHeader2.setCellValue("Value");
                metricHeader2.setCellStyle(createHeaderStyle(workbook));
                
                leadSheet.autoSizeColumn(0);
                leadSheet.autoSizeColumn(1);
            }

            if (report.getSales() != null) {
                Sheet salesSheet = workbook.createSheet("Sales");
                Row salesHeader = salesSheet.createRow(0);
                Cell salesHeaderCell = salesHeader.createCell(0);
                salesHeaderCell.setCellValue("Sales Report");
                salesHeaderCell.setCellStyle(createTitleStyle(workbook));
                
                Row salesDataRow1 = salesSheet.createRow(2);
                salesDataRow1.createCell(0).setCellValue("Total Deals");
                salesDataRow1.createCell(1).setCellValue(report.getSales().getTotalDeals());
                
                Row salesDataRow2 = salesSheet.createRow(3);
                salesDataRow2.createCell(0).setCellValue("Total Won Value");
                salesDataRow2.createCell(1).setCellValue(report.getSales().getTotalWonValue());
                
                // Style header row
                Row salesMetricHeader = salesSheet.createRow(1);
                Cell metricHeader1 = salesMetricHeader.createCell(0);
                metricHeader1.setCellValue("Metric");
                metricHeader1.setCellStyle(createHeaderStyle(workbook));
                
                Cell metricHeader2 = salesMetricHeader.createCell(1);
                metricHeader2.setCellValue("Value");
                metricHeader2.setCellStyle(createHeaderStyle(workbook));
                
                salesSheet.autoSizeColumn(0);
                salesSheet.autoSizeColumn(1);
            }

            if (report.getTasks() != null) {
                Sheet taskSheet = workbook.createSheet("Tasks");
                Row taskHeader = taskSheet.createRow(0);
                Cell taskHeaderCell = taskHeader.createCell(0);
                taskHeaderCell.setCellValue("Task Report");
                taskHeaderCell.setCellStyle(createTitleStyle(workbook));
                
                Row taskDataRow1 = taskSheet.createRow(2);
                taskDataRow1.createCell(0).setCellValue("Total Tasks");
                taskDataRow1.createCell(1).setCellValue(report.getTasks().getTotalTasks());
                
                Row taskDataRow2 = taskSheet.createRow(3);
                taskDataRow2.createCell(0).setCellValue("Overdue Tasks");
                taskDataRow2.createCell(1).setCellValue(report.getTasks().getOverdueTasks());
                
                // Style header row
                Row taskMetricHeader = taskSheet.createRow(1);
                Cell metricHeader1 = taskMetricHeader.createCell(0);
                metricHeader1.setCellValue("Metric");
                metricHeader1.setCellStyle(createHeaderStyle(workbook));
                
                Cell metricHeader2 = taskMetricHeader.createCell(1);
                metricHeader2.setCellValue("Value");
                metricHeader2.setCellStyle(createHeaderStyle(workbook));
                
                taskSheet.autoSizeColumn(0);
                taskSheet.autoSizeColumn(1);
            }

            if (report.getSupport() != null) {
                Sheet supportSheet = workbook.createSheet("Support");
                Row supportHeader = supportSheet.createRow(0);
                Cell supportHeaderCell = supportHeader.createCell(0);
                supportHeaderCell.setCellValue("Support Report");
                supportHeaderCell.setCellStyle(createTitleStyle(workbook));
                
                Row supportDataRow1 = supportSheet.createRow(2);
                supportDataRow1.createCell(0).setCellValue("Total Tickets");
                supportDataRow1.createCell(1).setCellValue(report.getSupport().getTotalTickets());
                
                if (report.getSupport().getAvgResolutionTimeHours() != null) {
                    Row supportDataRow2 = supportSheet.createRow(3);
                    supportDataRow2.createCell(0).setCellValue("Avg Resolution Time (Hours)");
                    supportDataRow2.createCell(1).setCellValue(report.getSupport().getAvgResolutionTimeHours());
                }
                
                // Style header row
                Row supportMetricHeader = supportSheet.createRow(1);
                Cell metricHeader1 = supportMetricHeader.createCell(0);
                metricHeader1.setCellValue("Metric");
                metricHeader1.setCellStyle(createHeaderStyle(workbook));
                
                Cell metricHeader2 = supportMetricHeader.createCell(1);
                metricHeader2.setCellValue("Value");
                metricHeader2.setCellStyle(createHeaderStyle(workbook));
                
                supportSheet.autoSizeColumn(0);
                supportSheet.autoSizeColumn(1);
            }

            workbook.write(baos);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return baos;
    }

    // Helper methods for PDF creation
    private com.itextpdf.layout.element.Cell createHeaderCell(String text) {
        com.itextpdf.layout.element.Cell cell = new com.itextpdf.layout.element.Cell().add(new Paragraph(text));
        cell.setBackgroundColor(ColorConstants.LIGHT_GRAY);
        return cell;
    }

    private com.itextpdf.layout.element.Cell createCell(String text) {
        return new com.itextpdf.layout.element.Cell().add(new Paragraph(text));
    }

    // Helper methods for Excel creation
    private CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 16);
        style.setFont(font);
        return style;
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