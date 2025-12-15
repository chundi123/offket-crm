# Enterprise CRM System

A full-featured Customer Relationship Management (CRM) system built with modern web technologies. This enterprise-grade application provides role-based dashboards with strict data isolation for administrators, sales representatives, and support agents.

## Features

### Role-Based Dashboards
- **Administrator Dashboard**: Full system control, user management, analytics, and reporting
- **Sales Dashboard**: Lead management, deal tracking, contact management, and performance metrics
- **Support Dashboard**: Ticket management, SLA monitoring, and customer support tools

### Core Functionality
- **User Management**: Role-based access control with authentication and authorization
- **Lead Management**: Track and manage potential customers through the sales pipeline
- **Contact Management**: Centralized customer database with detailed information
- **Deal Tracking**: Visual pipeline management with deal stages and forecasting
- **Task Management**: Assign and track tasks for sales and support teams
- **Ticketing System**: Customer support ticket management with SLA tracking
- **Reporting & Analytics**: Real-time dashboards with key performance indicators
- **Data Isolation**: Strict data separation between roles for security and privacy
- **Admin Impersonation**: Switch between users for troubleshooting and support
- **Backend Health Monitoring**: Automatic detection of backend issues with fix suggestions
- **Mock Mode**: Full application functionality even when backend is unavailable
- **Auto-Fix Suggestions**: Generated backend implementation suggestions for missing modules

### Technical Highlights
- **Frontend**: React + TypeScript + Vite with Tailwind CSS
- **Backend**: Spring Boot with Java
- **Database**: MySQL
- **Authentication**: JWT-based security with role-based access control
- **UI/UX**: Modern, responsive design with light/dark mode support
- **API**: RESTful services with comprehensive documentation
- **Error Handling**: Graceful degradation with mock fallbacks
- **Testing**: Comprehensive test coverage for RBAC and data isolation

## Prerequisites

- Java 17+
- Node.js 16+
- MySQL 8.0+
- Maven 3.8+

## Installation

### Backend Setup

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd crm
   ```

2. Configure the database in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/crm_db?useSSL=false&serverTimezone=UTC
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

3. Build and run the backend:
   ```bash
   ./mvnw spring-boot:run
   ```

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies:
   ```bash
   npm install
   ```

3. Configure environment variables by copying `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
   
   Update the values as needed:
   ```env
   VITE_API_URL=http://localhost:8080
   VITE_USE_MOCK=false
   ```

4. Start the development server:
   ```bash
   npm run dev
   ```

## Usage

1. Access the application at `http://localhost:3000`
2. Register a new account or log in with:
   - Admin: `admin@crm.com` (any password)
   - Sales: `sales1@crm.com` (any password)
   - Support: `support1@crm.com` (any password)

## Project Structure

### Backend (Spring Boot)
```
src/main/java/com/offket/crm/
├── config/          # Security and application configuration
├── controller/      # REST API controllers
├── dto/            # Data Transfer Objects
├── exception/       # Custom exceptions and handlers
├── model/          # JPA entities
├── repository/      # Spring Data JPA repositories
├── service/         # Business logic interfaces
├── serviceimpl/     # Business logic implementations
└── util/           # Utility classes
```

### Frontend (React + TypeScript)
```
src/
├── api/             # API clients and health check utilities
├── components/      # Reusable UI components
├── context/         # React context providers
├── dev-stubs/       # Auto-generated backend fix suggestions
├── hooks/           # Custom React hooks
├── mocks/           # Mock Service Worker for development
├── pages/           # Page components organized by role
├── routes/          # Application routing configuration
├── styles/          # Global styles and Tailwind configuration
├── types/           # TypeScript type definitions
└── utils/           # Utility functions
```

## Security

- JWT-based authentication with secure token handling
- Role-based access control with method-level security
- Password encryption using BCrypt
- CSRF protection
- CORS configuration
- SQL injection prevention through parameterized queries
- Data isolation through ownership and team-based access controls

## API Documentation

The backend API is documented using Swagger/OpenAPI. Access the documentation at:
```
http://localhost:8080/swagger-ui.html
```

## Health Monitoring

The frontend includes a comprehensive health monitoring system that:
- Automatically detects backend connectivity issues
- Identifies missing API endpoints
- Provides auto-generated fix suggestions for missing modules
- Falls back to mock data when backend is unavailable
- Displays backend issues in the dashboard with visual indicators

Access the backend issues dashboard at `/backend-issues` when problems are detected.

## Mock Mode

To run the application in mock mode (without backend):
1. Set `VITE_USE_MOCK=true` in your `.env` file
2. Run `npm run dev`

This enables the Mock Service Worker (MSW) to simulate backend responses, allowing full application functionality during development or when the backend is unavailable.

## Testing

Run the test suite with:
```bash
npm test
```

Tests include:
- Role-based access control validation
- Data isolation enforcement
- UI component rendering
- API integration tests
- Error handling scenarios

## Deployment

### Backend
```bash
./mvnw clean package
java -jar target/crm-0.0.1-SNAPSHOT.jar
```

### Frontend
```bash
npm run build
npm start
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Acknowledgments

- Thanks to the open-source community for the amazing tools and libraries
- Inspired by leading CRM platforms like Salesforce, HubSpot, and Zoho CRM