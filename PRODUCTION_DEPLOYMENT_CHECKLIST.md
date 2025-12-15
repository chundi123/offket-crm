# PRODUCTION DEPLOYMENT CHECKLIST
**Based on SRE + QA Verification**

---

## ✅ PRE-DEPLOYMENT VERIFICATION

### Infrastructure Setup
- [ ] MySQL database running and accessible
- [ ] Kafka cluster running (with DLQ topics created)
- [ ] Redis server running (optional but recommended)
- [ ] Eureka server running
- [ ] All environment variables set

### Environment Variables (CRITICAL)
```bash
# Database
export DB_USERNAME=your_production_db_username
export DB_PASSWORD=your_secure_production_password

# JWT
export JWT_SECRET=your_very_secure_jwt_secret_min_32_chars

# Frontend URL (for OAuth redirects)
export FRONTEND_URL=https://your-production-domain.com

# Redis (if using)
export REDIS_HOST=your-redis-host
export REDIS_PORT=6379
export REDIS_PASSWORD=your-redis-password

# OAuth2 (if using)
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret
export GITHUB_CLIENT_ID=your-github-client-id
export GITHUB_CLIENT_SECRET=your-github-client-secret
```

### Kafka Topics Creation
```bash
# Main topics (if not auto-created)
kafka-topics.sh --create --topic crm-notifications --partitions 3 --replication-factor 2

# CRITICAL: Dead Letter Topics
kafka-topics.sh --create --topic crm-notifications-dlq --partitions 3 --replication-factor 2
```

### Database Migration
- [ ] Flyway enabled in `application.yml`
- [ ] Migration V9 (indexes) will run automatically
- [ ] Verify indexes created: `SHOW INDEXES FROM leads;`

---

## ✅ VERIFICATION TESTS

### Automated Tests
```bash
# Run verification test suite
chmod +x test-scripts/verification-test-suite.sh
./test-scripts/verification-test-suite.sh
```

### Manual Tests
1. **Role-Based Access:**
   - Login as ADMIN - verify sees all data
   - Login as SALES user 1 - verify only sees own data
   - Login as SALES user 2 - verify cannot see user 1's data
   - Login as SUPPORT - verify cannot access Sales endpoints

2. **External API Failures:**
   - Simulate WhatsApp API failure - verify retry works
   - Simulate Email failure - verify retry works
   - Verify core CRM operations continue

3. **Kafka Failure:**
   - Stop consumer, produce events
   - Restart consumer - verify message replay
   - Verify failed messages go to DLQ

4. **Load Testing:**
   - Test with 10k+ records
   - Verify pagination works
   - Check query performance

---

## ✅ MONITORING SETUP

### Health Checks
- [ ] `/actuator/health` accessible
- [ ] `/actuator/health/readiness` configured for Kubernetes
- [ ] `/actuator/health/liveness` configured for Kubernetes

### Metrics
- [ ] Prometheus metrics enabled
- [ ] Metrics endpoint accessible: `/actuator/prometheus`
- [ ] Set up Grafana dashboards (optional)

### Logging
- [ ] Log levels configured appropriately
- [ ] No sensitive data in logs
- [ ] Log aggregation configured (optional)

---

## ✅ SECURITY CHECKLIST

- [ ] All hardcoded credentials removed
- [ ] JWT secret uses environment variable
- [ ] Database credentials use environment variables
- [ ] Actuator endpoints restricted to ADMIN
- [ ] CORS configured for production domain
- [ ] HTTPS enabled (if applicable)

---

## ✅ PERFORMANCE CHECKLIST

- [ ] Connection pool configured (20 max connections)
- [ ] Database indexes created
- [ ] Pagination verified on all list endpoints
- [ ] Rate limiting configured
- [ ] Timeout values appropriate

---

## 🚀 DEPLOYMENT STEPS

1. **Start Infrastructure:**
   ```bash
   # Start MySQL
   # Start Kafka
   # Start Redis (if using)
   # Start Eureka Server
   ```

2. **Set Environment Variables:**
   ```bash
   export DB_USERNAME=...
   export DB_PASSWORD=...
   export JWT_SECRET=...
   export FRONTEND_URL=...
   ```

3. **Create Kafka DLQ Topics:**
   ```bash
   kafka-topics.sh --create --topic crm-notifications-dlq --partitions 3 --replication-factor 2
   ```

4. **Start Services (in order):**
   ```bash
   # 1. Eureka Server
   # 2. API Gateway
   # 3. Auth Service
   # 4. All other services
   ```

5. **Verify Health:**
   ```bash
   curl http://localhost:8080/actuator/health
   curl http://localhost:8080/actuator/health/readiness
   curl http://localhost:8080/actuator/health/liveness
   ```

6. **Verify Eureka Registration:**
   - Open http://localhost:8761
   - Verify all services registered

7. **Run Verification Tests:**
   ```bash
   ./test-scripts/verification-test-suite.sh
   ```

---

## 📊 POST-DEPLOYMENT MONITORING

### First 24 Hours:
- [ ] Monitor error rates
- [ ] Monitor response times
- [ ] Monitor Kafka consumer lag
- [ ] Monitor Redis memory usage
- [ ] Monitor database connection pool
- [ ] Monitor CPU and memory usage

### First Week:
- [ ] Review logs for errors
- [ ] Check automation rule execution
- [ ] Verify external API retry success rates
- [ ] Monitor rate limiting effectiveness
- [ ] Review security logs

---

## 🎯 SUCCESS CRITERIA

✅ All services start successfully  
✅ All services register in Eureka  
✅ Health endpoints return UP  
✅ Role-based access working correctly  
✅ External API retries working  
✅ No hardcoded URLs or credentials  
✅ Database indexes created  
✅ Kafka DLQ topics created  

---

**READY FOR PRODUCTION** ✅

