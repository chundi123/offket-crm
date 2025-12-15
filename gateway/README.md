# API Gateway for CRM System

This is a Spring Cloud Gateway implementation that serves as the entry point for all CRM microservices.

## Features

1. **Route Configuration**:
   - Routes requests to appropriate microservices based on path patterns
   - Supports load balancing between service instances
   - Configurable retry policies for resilient communication

2. **JWT Validation**:
   - Validates JWT tokens for secure access to protected endpoints
   - Extracts user information and roles from tokens
   - Enforces role-based access control for certain services

3. **Load Balancing**:
   - Client-side load balancing using Spring Cloud LoadBalancer
   - Integration with Eureka service discovery
   - Automatic failover to healthy service instances

4. **Additional Features**:
   - Rate limiting to prevent abuse
   - Circuit breaker pattern for fault tolerance
   - Request/response logging
   - Fallback mechanisms for service failures

## Configuration

The gateway is configured through `application.yml` with the following key sections:

### Routes
Routes define how incoming requests are forwarded to downstream services:
```yaml
- id: user-service
  uri: lb://user-service
  predicates:
    - Path=/api/users/**
  filters:
    - JwtAuthenticationFilter
    - RateLimitingFilter
    - name: CircuitBreaker
      args:
        name: userCircuitBreaker
        fallbackUri: forward:/fallback/user
```

### Security
JWT validation is performed by the `JwtAuthenticationFilter` which:
- Checks for valid Bearer tokens in the Authorization header
- Verifies token signatures using a secret key
- Extracts user ID and roles from the token claims
- Adds user information to request headers for downstream services
- Enforces role-based access control for protected endpoints

### Resilience
Circuit breaker and retry mechanisms provide fault tolerance:
- Circuit breaker opens when failure rate exceeds threshold
- Automatic transition to half-open state for testing recovery
- Fallback responses for degraded service scenarios
- Configurable retry policies for transient failures

## Services

The gateway routes to the following services:
- CRM Service (`/api/**`)
- User Service (`/api/users/**`)
- Authentication Service (`/api/auth/**`)
- Lead Service (`/api/leads/**`)
- Deal Service (`/api/deals/**`)
- Contact Service (`/api/contacts/**`)
- Task Service (`/api/tasks/**`)
- Ticket Service (`/api/tickets/**`)
- Report Service (`/api/reports/**`)
- Notification Service (`/api/notifications/**`)
- Audit Service (`/api/audit-logs/**`)

## Running the Gateway

1. Make sure Eureka server is running
2. Configure the JWT secret in `application.yml`
3. Run the gateway application:
   ```bash
   ./mvnw spring-boot:run
   ```

The gateway will start on port 8080 and automatically register with Eureka.