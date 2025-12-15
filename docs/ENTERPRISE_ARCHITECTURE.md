# ENTERPRISE ARCHITECTURE OVERVIEW

**Version:** 1.0  
**Date:** 2025-01-XX  
**Target Audience:** CTO, DevOps, Backend Engineers

---

## EXECUTIVE SUMMARY

This CRM system is built as an **enterprise-grade, production-ready** microservices architecture designed for:
- **High Availability**: 99.9% uptime target
- **Scalability**: Handles 1k+ concurrent users
- **Security**: Role-based access control, audit logging, PII protection
- **Resilience**: Graceful degradation, circuit breakers, retry mechanisms
- **Observability**: Comprehensive metrics, structured logging, correlation IDs

**Technology Stack:**
- **Backend**: Java 17, Spring Boot 3.5.7
- **Database**: MySQL 8.0+ with connection pooling
- **Message Queue**: Apache Kafka with Dead Letter Topics
- **Cache**: Redis (optional, graceful degradation)
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway with rate limiting
- **Monitoring**: Spring Actuator, Prometheus metrics
- **Frontend**: React 18, Redux Toolkit

---

## ARCHITECTURE DIAGRAM

```
┌─────────────────┐
│   Frontend      │
│   (React)       │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  API Gateway    │◄─── Rate Limiting, Circuit Breakers
│  (Port 8080)    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Eureka Server   │◄─── Service Discovery
│  (Port 8761)     │
└─────────────────┘
         │
         ├─────────────────────────────────────┐
         │                                     │
         ▼                                     ▼
┌─────────────────┐                  ┌─────────────────┐
│  CRM Service    │                  │  Auth Service   │
│  (Port 8081)    │                  │  (Port 8082)    │
└────────┬────────┘                  └─────────────────┘
         │
         ├─── MySQL Database
         │
         ├─── Kafka (Events)
         │
         └─── Redis (Cache, Rate Limiting)
```

---

## MICROSERVICES ARCHITECTURE

### Core Services

1. **API Gateway** (Port 8080)
   - Single entry point for all requests
   - Rate limiting (100 req/min per IP)
   - Circuit breakers for resilience
   - JWT authentication
   - Request/response logging

2. **CRM Service** (Port 8081)
   - Main business logic
   - Leads, Deals, Contacts, Tasks, Tickets
   - Role-based access control
   - Audit logging

3. **Auth Service** (Port 8082)
   - Authentication & authorization
   - JWT token generation
   - OAuth2 (Google, GitHub)
   - Refresh token management

4. **Eureka Server** (Port 8761)
   - Service discovery
   - Health monitoring
   - Load balancing

### Supporting Services

- **Lead Service** (Port 8083)
- **Deal Service** (Port 8084)
- **Contact Service** (Port 8085)
- **Ticket Service** (Port 8086)
- **Task Service** (Port 8087)
- **Notification Service** (Port 8088)
- **Report Service** (Port 8089)
- **AI Service** (Port 8090)
- **Audit Service** (Port 8091)
- **WhatsApp Service** (Port 8092)

---

## DATA FLOW

### Request Flow
1. Client → API Gateway
2. API Gateway → JWT validation
3. API Gateway → Rate limiting check
4. API Gateway → Service discovery (Eureka)
5. API Gateway → Target service
6. Service → Database/Redis/Kafka
7. Response → Client

### Event Flow (Kafka)
1. Service publishes event → Kafka topic
2. Kafka → Consumer service
3. Consumer processes event
4. On failure → Retry (3x) → DLQ

---

## SECURITY ARCHITECTURE

### Authentication
- **JWT Tokens**: Stateless authentication
- **Refresh Tokens**: Long-lived tokens for session management
- **OAuth2**: Social login (Google, GitHub)
- **Token Blacklisting**: Logout support

### Authorization
- **Role-Based Access Control (RBAC)**
  - ADMIN: Full access
  - SALES: Own data only
  - SUPPORT: Tickets and tasks only
- **Backend Enforcement**: All authorization checks in service layer
- **403 Forbidden**: Proper HTTP status codes

### Data Protection
- **PII Masking**: Email, phone numbers masked in logs
- **Audit Logging**: All sensitive operations logged
- **Input Validation**: All inputs validated
- **SQL Injection Prevention**: Parameterized queries (JPA)

---

## RESILIENCE PATTERNS

### 1. Circuit Breaker
- **Location**: API Gateway
- **Threshold**: 50% failure rate
- **Recovery**: 10 seconds wait
- **Fallback**: Graceful error messages

### 2. Retry with Exponential Backoff
- **WhatsApp API**: 3 retries (1s, 2s, 4s)
- **Email Service**: 3 retries (1s, 2s, 4s)
- **Kafka Consumers**: 3 retries (1s, 2s, 4s)

### 3. Dead Letter Topics (DLQ)
- **Purpose**: Handle permanently failed messages
- **Topics**: `crm-notifications-dlq`
- **Strategy**: Manual review and recovery

### 4. Graceful Degradation
- **Redis Failure**: Falls back to in-memory rate limiting
- **Email Failure**: Logs to console, doesn't block operations
- **Kafka Failure**: Messages queued, processed when available

---

## OBSERVABILITY

### Metrics (Prometheus)
- **Kafka Consumer Lag**: `kafka.consumer.records.lag.max`
- **Redis Memory**: `redis.memory.used`
- **JVM Heap**: `jvm.memory.used`
- **API Latency**: `http.server.requests.duration`
- **Error Rate**: `http.server.requests.errors`

### Logging
- **Structured Logs**: JSON format
- **Correlation IDs**: Request tracing
- **PII Masking**: Automatic masking in logs
- **Log Levels**: INFO (production), DEBUG (development)

### Health Checks
- **Liveness**: `/actuator/health/liveness`
- **Readiness**: `/actuator/health/readiness`
- **Full Health**: `/actuator/health`

---

## SCALABILITY

### Horizontal Scaling
- **Stateless Services**: All services are stateless
- **Database**: Connection pooling (20 max connections)
- **Kafka**: Consumer groups for parallel processing
- **Redis**: Distributed cache

### Performance Optimizations
- **Database Indexes**: All frequently queried columns indexed
- **Pagination**: All list endpoints paginated
- **Lazy Loading**: Optimized entity loading
- **Connection Pooling**: HikariCP (20 max connections)

---

## DEPLOYMENT ARCHITECTURE

### Environment Separation
- **Development**: Local development
- **Test**: Integration testing
- **Production**: Production deployment

### Configuration Management
- **Environment Variables**: All secrets via env vars
- **No Hardcoded Secrets**: Verified in code review
- **Config Profiles**: Spring profiles for different environments

### Startup Order
1. MySQL Database
2. Kafka Cluster
3. Redis (optional)
4. Eureka Server
5. API Gateway
6. All Services

---

## FAILURE HANDLING

### What Happens If...

**Kafka Goes Down:**
- Messages are queued in producer
- Services continue operating
- Messages processed when Kafka recovers
- No data loss (acks=all)

**Redis Goes Down:**
- Falls back to in-memory rate limiting
- Cache misses (acceptable)
- Services continue operating
- No data loss

**Database Goes Down:**
- Health check fails
- Readiness probe fails
- Services stop accepting requests
- Automatic recovery when DB recovers

**WhatsApp API Fails:**
- Retry 3 times with exponential backoff
- If all retries fail, message logged
- Core CRM operations continue
- No blocking of user requests

**Email Service Fails:**
- Retry 3 times with exponential backoff
- If all retries fail, logs to console
- Core CRM operations continue
- No blocking of user requests

---

## MONITORING & ALERTING

### Key Metrics to Monitor
1. **Kafka Consumer Lag**: > 1000 messages = alert
2. **API Error Rate**: > 5% = alert
3. **Response Time**: > 2 seconds = alert
4. **JVM Heap**: > 80% = alert
5. **Database Connections**: > 80% = alert

### Alert Actions
- **Kafka Lag**: Scale consumers
- **Error Rate**: Check logs, investigate
- **Response Time**: Check database, optimize queries
- **JVM Heap**: Increase heap size or scale
- **DB Connections**: Increase pool size or scale

---

## COMPLIANCE & SECURITY

### Audit Logging
- **Login Events**: All login attempts logged
- **Role Changes**: All role modifications logged
- **Sensitive Operations**: CREATE, UPDATE, DELETE logged
- **Retention**: Configurable (default: 1 year)

### Data Protection
- **PII Masking**: Automatic in logs
- **Encryption**: HTTPS in production
- **Access Control**: RBAC enforced
- **Input Validation**: All inputs validated

---

## NEXT STEPS

1. **Deployment**: Follow `DEPLOYMENT_GUIDE.md`
2. **Monitoring**: Set up Prometheus + Grafana
3. **Alerting**: Configure alerts for key metrics
4. **Load Testing**: Verify 1k concurrent users
5. **Security Audit**: Perform penetration testing

---

**END OF ARCHITECTURE OVERVIEW**

