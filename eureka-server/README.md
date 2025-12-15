# Eureka Discovery Server

A Spring Cloud Eureka Server for service discovery, registration, and health monitoring with an enabled dashboard.

## Features

### 1. Service Registration
- **Automatic Registration**: Services automatically register themselves with Eureka
- **Service Discovery**: Services can discover other services by name
- **Load Balancing**: Eureka integrates with Spring Cloud LoadBalancer for client-side load balancing
- **Multiple Instances**: Support for multiple instances of the same service

### 2. Health Monitoring
- **Health Checks**: Monitor health status of registered services
- **Status Tracking**: Track UP, DOWN, OUT_OF_SERVICE statuses
- **Heartbeat Monitoring**: Services send heartbeats to Eureka
- **Automatic Eviction**: Remove unhealthy instances automatically
- **Self-Preservation Mode**: Protect against network partitions

### 3. Dashboard
- **Web UI**: Accessible at http://localhost:8761
- **Service List**: View all registered services
- **Instance Details**: View detailed information about each service instance
- **Status Monitoring**: Real-time status updates
- **REST API**: Programmatic access to registry information

## Project Structure

```
eureka-server/
├── src/main/java/com/offket/eurekaserver/
│   ├── EurekaServerApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java
│   │   └── EurekaServerConfig.java
│   ├── controller/
│   │   └── HealthController.java
│   └── exception/
│       └── GlobalExceptionHandler.java
└── src/main/resources/
    ├── application.yml
    ├── application-dev.yml
    ├── application-prod.yml
    └── static/css/
        └── custom.css
```

## Configuration

### application.yml

```yaml
spring:
  application:
    name: eureka-server

server:
  port: 8761

eureka:
  instance:
    hostname: localhost
  server:
    enable-self-preservation: true
    eviction-interval-timer-in-ms: 60000
  client:
    register-with-eureka: false
    fetch-registry: false
    service-url:
      defaultZone: http://localhost:8761/eureka/
```

## Setup and Running

1. **Build the Project**
   ```bash
   cd eureka-server
   mvn clean install
   ```

2. **Run the Server**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the Dashboard**
   - Web UI: http://localhost:8761
   - Health API: http://localhost:8761/api/health/server
   - Services API: http://localhost:8761/api/health/services

## Service Registration

To register a service with Eureka, add the following to your service's `application.yml`:

```yaml
spring:
  application:
    name: your-service-name

eureka:
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://localhost:8761/eureka/
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 30
    lease-expiration-duration-in-seconds: 90
```

Add dependency to your service's `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

Add `@EnableEurekaClient` annotation to your main application class:

```java
@SpringBootApplication
@EnableEurekaClient
public class YourServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(YourServiceApplication.class, args);
    }
}
```

## Health Monitoring

### Health Check Endpoints

- **Server Health**: `GET /api/health/server`
- **Services Summary**: `GET /api/health/services`
- **All Applications**: `GET /api/health/applications`

### Health Check Configuration

Services should expose a health check endpoint:

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health
  endpoint:
    health:
      show-details: always
```

Eureka will use `/actuator/health` by default for health checks.

## Dashboard Features

### Main Dashboard (http://localhost:8761)

- **System Status**: Overall system health
- **DS Replicas**: Eureka server replicas
- **Instances**: Currently registered instances
- **General Info**: Server information
- **Instance Info**: Detailed instance information

### Service List

- View all registered services
- See instance count per service
- Filter by service name
- View instance details

### Instance Details

- Instance ID
- Hostname and IP address
- Port information
- Status (UP, DOWN, OUT_OF_SERVICE)
- Health check URL
- Metadata

## Eureka Server Configuration

### Self-Preservation Mode

When enabled (default), Eureka will not evict instances if more than 15% of instances are not renewing. This protects against network partitions.

To disable (for development):
```yaml
eureka:
  server:
    enable-self-preservation: false
```

### Eviction Interval

How often Eureka checks for expired instances:
```yaml
eureka:
  server:
    eviction-interval-timer-in-ms: 60000  # 60 seconds
```

### Renewal Threshold

Percentage of instances that must be renewing:
```yaml
eureka:
  server:
    renewal-percent-threshold: 0.85  # 85%
```

## Production Configuration

### High Availability Setup

For production, run multiple Eureka servers:

1. **Server 1** (`application-peer1.yml`):
```yaml
eureka:
  instance:
    hostname: eureka-server-1
  client:
    service-url:
      defaultZone: http://eureka-server-2:8762/eureka/
```

2. **Server 2** (`application-peer2.yml`):
```yaml
server:
  port: 8762
eureka:
  instance:
    hostname: eureka-server-2
  client:
    register-with-eureka: true
    fetch-registry: true
    service-url:
      defaultZone: http://eureka-server-1:8761/eureka/
```

### Security

Enable security in production:

```yaml
spring:
  security:
    user:
      name: admin
      password: ${EUREKA_PASSWORD}
```

Update `SecurityConfig.java` to require authentication:

```java
.anyRequest().authenticated()
```

## API Endpoints

### Health Endpoints

- `GET /api/health/server` - Get server health status
- `GET /api/health/services` - Get services summary
- `GET /api/health/applications` - Get all registered applications

### Eureka REST API

- `GET /eureka/apps` - Get all applications
- `GET /eureka/apps/{appName}` - Get application by name
- `GET /eureka/apps/{appName}/{instanceId}` - Get instance details

## Monitoring

### Metrics

Eureka exposes metrics via Actuator:

- `GET /actuator/metrics` - All metrics
- `GET /actuator/health` - Health status
- `GET /actuator/info` - Server information

### Key Metrics

- `eureka.server.registry.size` - Number of registered instances
- `eureka.server.eviction.count` - Number of evicted instances
- `eureka.server.renewal.count` - Number of renewals

## Troubleshooting

### Services Not Registering

1. Check service configuration:
   - `eureka.client.register-with-eureka: true`
   - Correct `defaultZone` URL
   - Service name is set

2. Check network connectivity:
   - Can service reach Eureka server?
   - Firewall rules allow communication?

3. Check logs:
   - Look for registration errors
   - Check heartbeat failures

### Services Not Discovering Each Other

1. Verify service is registered:
   - Check Eureka dashboard
   - Verify in `/eureka/apps` endpoint

2. Check client configuration:
   - `eureka.client.fetch-registry: true`
   - Correct `defaultZone` URL

3. Use service name in URLs:
   ```java
   @LoadBalanced
   @Bean
   public RestTemplate restTemplate() {
       return new RestTemplate();
   }
   
   // Use service name instead of IP
   String url = "http://service-name/api/endpoint";
   ```

## Next Steps

1. Set up multiple Eureka servers for high availability
2. Enable authentication for production
3. Configure monitoring and alerting
4. Set up service mesh integration (optional)
5. Configure custom health check intervals
6. Implement service discovery caching
7. Set up Eureka server clustering
