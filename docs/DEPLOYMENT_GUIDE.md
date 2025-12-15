# ENTERPRISE DEPLOYMENT GUIDE

**Version:** 1.0  
**Target Audience:** DevOps, Infrastructure Team

---

## OVERVIEW

This guide provides step-by-step instructions for deploying the CRM system in an enterprise environment.

---

## PREREQUISITES

### Infrastructure Requirements

**Minimum:**
- **CPU**: 4 cores per service
- **RAM**: 4GB per service
- **Disk**: 50GB per service
- **Network**: 1Gbps

**Recommended:**
- **CPU**: 8 cores per service
- **RAM**: 8GB per service
- **Disk**: 100GB per service (SSD)
- **Network**: 10Gbps

### Software Requirements

- **Java**: 17+
- **MySQL**: 8.0+
- **Kafka**: 2.8+
- **Redis**: 6.0+ (optional)
- **Docker**: 20.10+ (if using containers)
- **Kubernetes**: 1.20+ (if using K8s)

---

## ENVIRONMENT SETUP

### 1. Database Setup

**Create Database:**
```sql
CREATE DATABASE crm_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'crm_user'@'%' IDENTIFIED BY 'secure_password';
GRANT ALL PRIVILEGES ON crm_db.* TO 'crm_user'@'%';
FLUSH PRIVILEGES;
```

**Connection Pool Configuration:**
```yaml
spring:
  datasource:
    url: jdbc:mysql://${DB_HOST:localhost}:3306/crm_db
    username: ${DB_USERNAME:crm_user}
    password: ${DB_PASSWORD:secure_password}
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
```

### 2. Kafka Setup

**Create Topics:**
```bash
# Main topics
kafka-topics.sh --create --topic crm-notifications --partitions 3 --replication-factor 2

# CRITICAL: Dead Letter Topics
kafka-topics.sh --create --topic crm-notifications-dlq --partitions 3 --replication-factor 2
```

**Configuration:**
```yaml
spring:
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:localhost:9092}
    consumer:
      group-id: crm-group
      auto-offset-reset: earliest
```

### 3. Redis Setup (Optional)

**Configuration:**
```yaml
spring:
  redis:
    host: ${REDIS_HOST:localhost}
    port: ${REDIS_PORT:6379}
    password: ${REDIS_PASSWORD:}
```

**Note:** System gracefully degrades if Redis is unavailable.

---

## ENVIRONMENT VARIABLES

### Required Variables

```bash
# Database
export DB_HOST=your-db-host
export DB_USERNAME=your-db-username
export DB_PASSWORD=your-secure-password

# JWT
export JWT_SECRET=your-very-secure-jwt-secret-min-32-chars

# Frontend URL (for OAuth redirects)
export FRONTEND_URL=https://your-production-domain.com

# Kafka
export KAFKA_BOOTSTRAP_SERVERS=kafka1:9092,kafka2:9092,kafka3:9092

# Redis (optional)
export REDIS_HOST=your-redis-host
export REDIS_PORT=6379
export REDIS_PASSWORD=your-redis-password

# OAuth2 (if using)
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
```

### Security Best Practices

1. **Never commit secrets** to version control
2. **Use secret management** (HashiCorp Vault, AWS Secrets Manager, etc.)
3. **Rotate secrets** regularly
4. **Use different secrets** for each environment

---

## DEPLOYMENT STEPS

### Step 1: Start Infrastructure

**Order:**
1. MySQL Database
2. Kafka Cluster
3. Redis (optional)
4. Eureka Server

**Commands:**
```bash
# Start MySQL
docker run -d --name mysql -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=crm_db -p 3306:3306 mysql:8.0

# Start Kafka
docker-compose up -d kafka zookeeper

# Start Redis (optional)
docker run -d --name redis -p 6379:6379 redis:6.0

# Start Eureka Server
cd eureka-server && mvn spring-boot:run
```

### Step 2: Create Kafka Topics

```bash
# Main topics
kafka-topics.sh --create --topic crm-notifications --partitions 3 --replication-factor 2

# CRITICAL: Dead Letter Topics
kafka-topics.sh --create --topic crm-notifications-dlq --partitions 3 --replication-factor 2
```

### Step 3: Start Services

**Order:**
1. Eureka Server
2. API Gateway
3. Auth Service
4. All other services

**Commands:**
```bash
# Start API Gateway
cd gateway && mvn spring-boot:run

# Start Auth Service
cd auth-service && mvn spring-boot:run

# Start CRM Service
cd . && mvn spring-boot:run

# Start other services...
```

### Step 4: Verify Deployment

**Health Checks:**
```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Eureka
curl http://localhost:8761

# Service Health
curl http://localhost:8081/actuator/health
```

**Eureka Registration:**
- Open http://localhost:8761
- Verify all services registered

**Metrics:**
```bash
# Prometheus metrics
curl http://localhost:8080/actuator/prometheus
```

---

## KUBERNETES DEPLOYMENT

### Deployment Files

**Example Deployment:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: crm-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: crm-service
  template:
    metadata:
      labels:
        app: crm-service
    spec:
      containers:
      - name: crm-service
        image: crm-service:latest
        env:
        - name: DB_HOST
          valueFrom:
            secretKeyRef:
              name: crm-secrets
              key: db-host
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: crm-secrets
              key: jwt-secret
        ports:
        - containerPort: 8081
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8081
          initialDelaySeconds: 60
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8081
          initialDelaySeconds: 30
          periodSeconds: 5
```

### Service Configuration

```yaml
apiVersion: v1
kind: Service
metadata:
  name: crm-service
spec:
  selector:
    app: crm-service
  ports:
  - port: 8081
    targetPort: 8081
  type: LoadBalancer
```

---

## CONFIGURATION PROFILES

### Development Profile

```yaml
spring:
  profiles:
    active: dev
  datasource:
    url: jdbc:mysql://localhost:3306/crm_db_dev
```

### Production Profile

```yaml
spring:
  profiles:
    active: prod
  datasource:
    url: jdbc:mysql://${DB_HOST}:3306/crm_db
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

---

## MONITORING SETUP

### Prometheus Configuration

```yaml
scrape_configs:
  - job_name: 'crm-services'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: ['localhost:8080', 'localhost:8081']
```

### Grafana Dashboards

**Recommended Dashboards:**
1. System Overview
2. API Performance
3. Kafka Consumer Lag
4. Database Performance
5. JVM Metrics

---

## DISASTER RECOVERY

### Backup Strategy

**Database:**
- Daily automated backups
- Retention: 30 days
- Test restore procedures monthly

**Configuration:**
- Version controlled
- Stored in secure location
- Documented recovery procedures

### Recovery Procedures

**Service Failure:**
1. Check health endpoints
2. Review logs
3. Restart service
4. Verify health

**Database Failure:**
1. Failover to replica (if configured)
2. Restore from backup if needed
3. Verify data integrity
4. Restart services

**Kafka Failure:**
1. Check Kafka cluster health
2. Verify topics exist
3. Check consumer lag
4. Restart consumers if needed

---

## SECURITY HARDENING

### Production Checklist

- [ ] All secrets in environment variables
- [ ] HTTPS enabled
- [ ] Security headers configured
- [ ] Rate limiting enabled
- [ ] Audit logging enabled
- [ ] PII masking enabled
- [ ] Input validation enabled
- [ ] SQL injection prevention verified

---

## TROUBLESHOOTING

### Common Issues

**Service Won't Start:**
- Check database connectivity
- Verify environment variables
- Check port availability
- Review logs

**Kafka Consumer Lag:**
- Scale consumers
- Optimize processing
- Check for errors

**High Memory Usage:**
- Increase JVM heap
- Check for memory leaks
- Optimize queries

---

**END OF DEPLOYMENT GUIDE**

