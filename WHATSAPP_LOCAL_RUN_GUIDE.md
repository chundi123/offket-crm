# WhatsApp Integration Local Run Guide

## Overview

This guide provides step-by-step instructions for setting up and running the WhatsApp Business API integration locally for development and testing purposes.

## Prerequisites

### Software Requirements

1. **Java 17** or higher
2. **MySQL 8.0** or higher
3. **Apache Kafka 3.0** or higher
4. **Node.js 18** or higher
5. **npm 9** or higher
6. **Docker** (optional, for containerized services)
7. **ngrok** or similar tunneling service (for webhook testing)

### System Resources

- Minimum 8GB RAM
- 20GB free disk space
- Quad-core processor recommended

## Environment Setup

### 1. Database Configuration

Create the WhatsApp database in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS crm_whatsapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'whatsapp_user'@'localhost' IDENTIFIED BY 'whatsapp_password';

GRANT ALL PRIVILEGES ON crm_whatsapp.* TO 'whatsapp_user'@'localhost';

FLUSH PRIVILEGES;
```

### 2. Kafka Setup

Start Kafka cluster:

```bash
# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Start Kafka server
bin/kafka-server-start.sh config/server.properties
```

Create required topics:

```bash
# WhatsApp service topics
bin/kafka-topics.sh --create --topic whatsapp.messages --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic whatsapp.webhooks --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic whatsapp.status.updates --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic whatsapp.broadcasts.completed --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic whatsapp.broadcasts.failed --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1

# CRM system topics (consumed by WhatsApp service)
bin/kafka-topics.sh --create --topic crm.leads.created --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic crm.tickets.status.changed --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic crm.tickets.sla.warning --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic crm.deals.won --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic crm.tasks.due.reminder --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
bin/kafka-topics.sh --create --topic crm.payments.overdue --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

### 3. Environment Variables

Create a `.env` file in the whatsapp-service directory:

```properties
# Database Configuration
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/crm_whatsapp?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
SPRING_DATASOURCE_USERNAME=whatsapp_user
SPRING_DATASOURCE_PASSWORD=whatsapp_password

# Kafka Configuration
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# JWT Configuration
JWT_SECRET_KEY=whatsapp_secret_key_for_jwt_signing

# WhatsApp API Configuration
WHATSAPP_ACCESS_TOKEN=your_whatsapp_access_token
WHATSAPP_PHONE_NUMBER_ID=your_phone_number_id
WHATSAPP_WEBHOOK_VERIFY_TOKEN=your_webhook_verify_token

# Server Configuration
SERVER_PORT=8085
```

## Starting Services

### 1. Start Backend Services

Navigate to the project root and start the services in order:

```bash
# Start Eureka Server (Service Registry)
cd eureka-server
./mvnw spring-boot:run

# Start Gateway (API Gateway)
cd ../gateway
./mvnw spring-boot:run

# Start WhatsApp Service
cd ../whatsapp-service
./mvnw spring-boot:run
```

Or use the provided batch script:

```bash
# Windows
start-all.bat

# Linux/Mac
./start-all.sh
```

### 2. Start Frontend Development Server

```bash
cd frontend
npm install
npm run dev
```

The frontend will be available at `http://localhost:3000`.

## WhatsApp Business API Setup

### 1. Create Facebook Developer Account

1. Go to [Facebook Developers](https://developers.facebook.com/)
2. Create a developer account
3. Create a new app for WhatsApp Business API

### 2. Configure WhatsApp Business Account

1. In the Facebook Developer Console, navigate to your app
2. Add the WhatsApp product
3. Obtain the following credentials:
   - Access Token
   - Phone Number ID
   - Business Account ID

### 3. Set Up Webhooks

For local development, use ngrok to expose your local server:

```bash
# Install ngrok
npm install -g ngrok

# Expose local port 8085
ngrok http 8085
```

This will provide a public URL like `https://abcd1234.ngrok.io` that forwards to your local server.

Configure the webhook in the Facebook Developer Console:
- Callback URL: `https://abcd1234.ngrok.io/webhook/whatsapp`
- Verify Token: Same as `WHATSAPP_WEBHOOK_VERIFY_TOKEN` in your environment variables

### 4. Verify Webhook

Test the webhook verification:

```bash
curl -X GET "https://abcd1234.ngrok.io/webhook/whatsapp?hub.mode=subscribe&hub.verify_token=your_webhook_verify_token&hub.challenge=123456789"
```

You should receive a response with the challenge value.

## Testing the Integration

### 1. API Testing with Swagger

Access the WhatsApp service API documentation:
- `http://localhost:8085/swagger-ui.html`

Test key endpoints:
- Send a text message
- Retrieve chat sessions
- Get message history
- Create templates

### 2. Manual Testing

1. Open the frontend at `http://localhost:3000`
2. Navigate to the WhatsApp section
3. Create a new chat or select an existing one
4. Send test messages
5. Verify message delivery status

### 3. Automation Testing

Trigger CRM events to test automations:
- Create a new lead in the CRM
- Change a ticket status
- Mark a deal as won
- Create an overdue payment

Verify that corresponding WhatsApp messages are sent.

## Common Issues and Troubleshooting

### Database Connection Issues

**Problem**: Unable to connect to MySQL database
**Solution**:
1. Verify MySQL is running: `mysqladmin -u root -p status`
2. Check database credentials in application.yml
3. Ensure the database and user exist
4. Verify firewall settings allow connections on port 3306

### Kafka Connection Issues

**Problem**: Unable to connect to Kafka
**Solution**:
1. Verify Kafka is running: `bin/kafka-topics.sh --list --bootstrap-server localhost:9092`
2. Check Kafka configuration in application.yml
3. Ensure Zookeeper is running
4. Verify firewall settings allow connections on port 9092

### Webhook Verification Failure

**Problem**: Webhook verification fails with "Verification failed"
**Solution**:
1. Verify the verify token matches in both Facebook Developer Console and application.yml
2. Ensure the webhook endpoint is publicly accessible
3. Check server logs for error messages
4. Test the endpoint manually with curl

### Message Sending Failures

**Problem**: Messages fail to send with API errors
**Solution**:
1. Verify access token is valid and not expired
2. Check phone number ID is correct
3. Ensure the recipient phone number is registered on WhatsApp
4. Verify template messages comply with WhatsApp policies

### Frontend Not Loading

**Problem**: Frontend displays blank page or connection errors
**Solution**:
1. Verify all backend services are running
2. Check the browser console for error messages
3. Ensure the API gateway is properly routing requests
4. Verify CORS settings in backend services

## Development Workflow

### Code Structure

```
whatsapp-service/
├── src/main/java/com/offket/crm/whatsapp/
│   ├── controller/          # REST API controllers
│   ├── service/             # Business logic
│   │   └── impl/            # Service implementations
│   ├── repository/          # Database repositories
│   ├── model/               # JPA entities
│   ├── dto/                 # Data transfer objects
│   ├── mapper/              # Entity-DTO mappers
│   ├── config/              # Configuration classes
│   ├── kafka/               # Kafka producers/consumers
│   ├── webhook/             # Webhook handlers
│   ├── ai/                  # AI service implementations
│   ├── util/                # Utility classes
│   └── scheduler/           # Scheduled tasks
├── src/main/resources/
│   ├── application.yml      # Configuration file
│   └── db/                  # Database migrations
└── pom.xml                 # Maven dependencies
```

### Making Code Changes

1. Create a feature branch: `git checkout -b feature/whatsapp-improvement`
2. Make code changes following established patterns
3. Run unit tests: `./mvnw test`
4. Run integration tests: `./mvnw verify`
5. Commit changes with descriptive messages
6. Push to remote repository
7. Create a pull request for code review

### Database Schema Changes

1. Update entity classes in `src/main/java/com/offket/crm/whatsapp/model/`
2. Create Flyway migration scripts in `src/main/resources/db/migration/`
3. Follow naming convention: `V1__initial_schema.sql`, `V2__add_indexes.sql`, etc.
4. Test migrations on a copy of production data

### Adding New Features

1. Create new entities in `model` package
2. Create corresponding repositories in `repository` package
3. Implement business logic in `service/impl` package
4. Add REST endpoints in `controller` package
5. Create DTOs in `dto` package
6. Add Kafka producers/consumers if needed
7. Update Swagger documentation
8. Write unit and integration tests

## Monitoring and Logging

### Log Files

Log files are located at:
- Application logs: `logs/whatsapp-service.log`
- Kafka logs: Kafka installation directory
- MySQL logs: MySQL data directory

### Health Checks

Monitor service health:
- `http://localhost:8085/actuator/health` - Overall health
- `http://localhost:8085/actuator/info` - Application info
- `http://localhost:8085/actuator/metrics` - Performance metrics

### Performance Monitoring

Key metrics to monitor:
- API response times
- Database query performance
- Kafka message processing latency
- Memory and CPU usage
- Thread pool utilization

## Security Considerations

### Credential Management

Never commit credentials to version control:
- Use environment variables for secrets
- Use encrypted property files in production
- Rotate credentials regularly
- Apply principle of least privilege

### Network Security

Secure network configuration:
- Use HTTPS for all external communications
- Restrict inbound connections to necessary ports only
- Implement network segmentation
- Use firewalls to control traffic flow

### Data Protection

Protect sensitive data:
- Encrypt data at rest
- Use TLS for data in transit
- Implement proper access controls
- Regularly backup data
- Test disaster recovery procedures

## Updating Dependencies

### Backend Dependencies

Update Maven dependencies:
```bash
./mvnw versions:display-dependency-updates
```

Update Spring Boot version:
```bash
./mvnw versions:update-parent
```

### Frontend Dependencies

Update npm packages:
```bash
cd frontend
npm outdated
npm update
```

## Backup and Recovery

### Database Backup

Create database backup:
```bash
mysqldump -u whatsapp_user -p crm_whatsapp > whatsapp_backup_$(date +%Y%m%d).sql
```

Restore database from backup:
```bash
mysql -u whatsapp_user -p crm_whatsapp < whatsapp_backup_20230101.sql
```

### Configuration Backup

Backup configuration files:
- `application.yml`
- Environment variable files
- SSL certificates
- Kafka configuration

## Scaling for Production

### Horizontal Scaling

Scale the WhatsApp service:
- Deploy multiple instances behind a load balancer
- Use sticky sessions for WebSocket connections
- Share session data through Redis or database
- Scale Kafka consumers for better throughput

### Database Optimization

Optimize database performance:
- Add appropriate indexes
- Partition large tables
- Use connection pooling
- Implement read replicas for reporting
- Monitor slow queries

### Caching Strategy

Implement caching layers:
- Use Redis for session data
- Cache frequently accessed templates
- Cache user preferences
- Implement cache warming strategies

## CI/CD Pipeline

### Build Process

Build the application:
```bash
./mvnw clean package
```

Run tests:
```bash
./mvnw test
./mvnw verify
```

### Deployment

Deploy to staging:
1. Build Docker images
2. Push to container registry
3. Deploy to staging environment
4. Run smoke tests

Deploy to production:
1. Promote staging images to production
2. Execute blue-green deployment
3. Monitor application health
4. Rollback if issues detected

## Conclusion

This guide provides a comprehensive overview of setting up and running the WhatsApp integration locally. Following these steps will allow developers to effectively contribute to the project and test new features in a realistic environment.

For production deployments, additional considerations around security, scalability, and monitoring should be addressed. Regular updates to dependencies and adherence to security best practices are essential for maintaining a robust and secure WhatsApp integration.