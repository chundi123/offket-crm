# Report and BI Service

A comprehensive microservice for generating reports, creating BI dashboards, and exporting data in multiple formats (PDF, Excel).

## Features

### Report Types

1. **Sales Reports**
   - Deal metrics (total, won, lost, open)
   - Revenue analysis
   - Conversion rates
   - Pipeline analysis
   - Top performers
   - Revenue and deal trends

2. **Support Reports**
   - Ticket volume metrics
   - Resolution time analysis
   - SLA compliance
   - Tickets by status and priority
   - Top agents
   - Resolution trends

3. **Finance Reports**
   - Revenue and expenses
   - Profit analysis
   - Profit margins
   - Revenue by source
   - Monthly summaries
   - Financial trends

4. **Productivity Reports**
   - Task completion metrics
   - Completion rates
   - Task duration analysis
   - Tasks by status and priority
   - Top performers
   - Productivity trends

### BI Dashboards

- **Customizable Dashboards**: Create personalized dashboards with multiple widgets
- **Widget Types**: Line charts, bar charts, pie charts, area charts, tables, KPI cards, funnel charts, heatmaps, gauge charts, scatter plots
- **Data Sources**: Sales, Support, Finance, Productivity metrics
- **Auto-refresh**: Configurable refresh intervals for widgets
- **Layout Management**: Drag-and-drop layout configuration
- **Public/Private Dashboards**: Share dashboards with teams or keep them private

### Export Formats

- **PDF Export**: Professional PDF reports with formatted tables and charts
- **Excel Export**: Excel files with auto-sized columns and formatted data
- **CSV Export**: Raw data export (planned)
- **JSON Export**: API response format

## Project Structure

```
report-service/
├── src/main/java/com/offket/reportservice/
│   ├── model/
│   │   ├── BaseEntity.java
│   │   ├── Report.java
│   │   ├── ReportType.java
│   │   ├── Dashboard.java
│   │   ├── DashboardWidget.java
│   │   ├── WidgetType.java
│   │   └── ExportFormat.java
│   ├── dto/
│   │   ├── SalesReportRequest.java / SalesReportResponse.java
│   │   ├── SupportReportRequest.java / SupportReportResponse.java
│   │   ├── FinanceReportRequest.java / FinanceReportResponse.java
│   │   ├── ProductivityReportRequest.java / ProductivityReportResponse.java
│   │   ├── DashboardRequest.java / DashboardResponse.java
│   │   └── WidgetRequest.java / WidgetResponse.java
│   ├── repository/
│   │   ├── ReportRepository.java
│   │   ├── DashboardRepository.java
│   │   └── DashboardWidgetRepository.java
│   ├── service/
│   │   ├── SalesReportService.java
│   │   ├── SupportReportService.java
│   │   ├── FinanceReportService.java
│   │   ├── ProductivityReportService.java
│   │   ├── DashboardService.java
│   │   ├── ReportExportService.java
│   │   └── ExternalServiceClient.java
│   ├── controller/
│   │   ├── ReportController.java
│   │   └── DashboardController.java
│   ├── security/
│   │   ├── JwtService.java
│   │   └── JwtAuthenticationFilter.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── WebClientConfig.java
│   └── exception/
│       ├── ResourceNotFoundException.java
│       ├── ApiErrorResponse.java
│       └── GlobalExceptionHandler.java
└── src/main/resources/
    └── application.yml
```

## Key Features

### Report Generation

- **Flexible Date Ranges**: Generate reports for any time period
- **Filtering**: Filter by user, team, organization, status, priority, etc.
- **Grouping**: Group data by day, week, month, quarter, or year
- **Real-time Data**: Fetches latest data from other microservices
- **Caching**: Optional caching for improved performance

### Dashboard Widgets

- **KPI Cards**: Display key metrics
- **Charts**: Visualize trends and comparisons
- **Tables**: Detailed data views
- **Customizable**: Configure colors, sizes, positions
- **Auto-refresh**: Automatic data updates

### Export Capabilities

- **PDF**: Professional formatted reports
- **Excel**: Data analysis ready spreadsheets
- **Multiple Formats**: Support for various export formats

## API Endpoints

### Reports

- `POST /api/reports/sales` - Generate sales report
- `POST /api/reports/support` - Generate support report
- `POST /api/reports/finance` - Generate finance report
- `POST /api/reports/productivity` - Generate productivity report
- `POST /api/reports/sales/export/pdf` - Export sales report to PDF
- `POST /api/reports/sales/export/excel` - Export sales report to Excel
- `POST /api/reports/support/export/pdf` - Export support report to PDF
- `POST /api/reports/support/export/excel` - Export support report to Excel
- `POST /api/reports/finance/export/pdf` - Export finance report to PDF
- `POST /api/reports/finance/export/excel` - Export finance report to Excel
- `POST /api/reports/productivity/export/pdf` - Export productivity report to PDF
- `POST /api/reports/productivity/export/excel` - Export productivity report to Excel

### Dashboards

- `POST /api/dashboards` - Create dashboard
- `GET /api/dashboards` - Get all dashboards
- `GET /api/dashboards/{id}` - Get dashboard by ID
- `PUT /api/dashboards/{id}` - Update dashboard
- `DELETE /api/dashboards/{id}` - Delete dashboard
- `POST /api/dashboards/{dashboardId}/widgets` - Add widget
- `PUT /api/dashboards/{dashboardId}/widgets/{widgetId}` - Update widget
- `DELETE /api/dashboards/{dashboardId}/widgets/{widgetId}` - Delete widget
- `POST /api/dashboards/{id}/refresh` - Refresh dashboard data
- `POST /api/dashboards/{dashboardId}/widgets/refresh` - Refresh widgets

## Configuration

### application.yml

```yaml
spring:
  application:
    name: report-service
  datasource:
    url: jdbc:mysql://localhost:3306/report_service
    username: root
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update

server:
  port: 8089

services:
  lead-service: http://localhost:8083
  deal-service: http://localhost:8084
  contact-service: http://localhost:8085
  ticket-service: http://localhost:8086
  task-service: http://localhost:8087
```

## Dependencies

- Spring Boot 3.5.7
- Spring Data JPA
- Spring Security with JWT
- MySQL Connector
- iText PDF (for PDF export)
- Apache POI (for Excel export)
- WebFlux (for external service calls)
- OpenAPI/Swagger

## Setup and Running

1. **Database Setup**
   ```sql
   CREATE DATABASE report_service;
   ```

2. **Update Configuration**
   - Update `application.yml` with your database credentials
   - Update service URLs if different

3. **Build and Run**
   ```bash
   cd report-service
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access Swagger UI**
   - http://localhost:8089/swagger-ui.html

## Integration with Other Services

The Report Service integrates with:
- **Deal Service**: For sales and finance data
- **Lead Service**: For lead conversion metrics
- **Ticket Service**: For support metrics
- **Task Service**: For productivity metrics
- **Contact Service**: For customer-related metrics

## Scheduled Reports

Reports can be scheduled for automatic generation:
- Configure cron expressions
- Automatic email delivery (planned)
- Automatic export generation (planned)

## Next Steps

1. Implement report scheduling with cron jobs
2. Add email delivery for scheduled reports
3. Implement CSV export
4. Add more visualization types
5. Implement report templates
6. Add report sharing and collaboration features
7. Implement data caching for better performance
8. Add report versioning

