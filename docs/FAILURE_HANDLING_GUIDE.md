# ENTERPRISE FAILURE HANDLING GUIDE

**Version:** 1.0  
**Target Audience:** DevOps, SRE, Operations Team

---

## OVERVIEW

This guide explains how the CRM system handles failures and ensures **zero data loss** and **graceful degradation**.

---

## KAFKA FAILURE HANDLING

### What Happens If Kafka Goes Down?

**Scenario:** Kafka cluster becomes unavailable

**System Behavior:**
1. **Producers**: Messages are buffered in memory (configurable buffer size)
2. **Services**: Continue operating normally
3. **No Data Loss**: Producer uses `acks=all` (waits for all replicas)
4. **Recovery**: Messages automatically sent when Kafka recovers

**Configuration:**
```yaml
spring:
  kafka:
    producer:
      acks: all  # Wait for all replicas
      retries: 3  # Retry failed sends
      enable-idempotence: true  # Prevent duplicates
```

**Monitoring:**
- **Metric**: `kafka.producer.record-error-rate`
- **Alert**: If error rate > 5% for 5 minutes
- **Action**: Check Kafka cluster health

### Dead Letter Topics (DLQ)

**Purpose:** Handle messages that fail after all retries

**Configuration:**
- **Retry Count**: 3 attempts
- **Backoff**: 1s, 2s, 4s (exponential)
- **DLQ Topic**: `{original-topic}-dlq`

**DLQ Consumer:**
- Consumes from DLQ topics
- Logs failed messages with full context
- Stores in database for manual review
- **Never blocks**: Always acknowledges to prevent infinite loops

**Manual Recovery:**
1. Review DLQ messages in database
2. Fix root cause
3. Replay messages from DLQ

**Monitoring:**
- **Metric**: `kafka.consumer.dlq.messages.count`
- **Alert**: If DLQ messages > 100
- **Action**: Review and fix failed messages

### Consumer Lag

**What It Means:** Number of unprocessed messages

**Monitoring:**
- **Metric**: `kafka.consumer.records.lag.max`
- **Alert**: If lag > 1000 messages
- **Action**: Scale consumers or investigate slow processing

**Recovery:**
1. Scale consumers horizontally
2. Optimize processing logic
3. Increase consumer concurrency

---

## REDIS FAILURE HANDLING

### What Happens If Redis Goes Down?

**Scenario:** Redis server becomes unavailable

**System Behavior:**
1. **Rate Limiting**: Falls back to in-memory rate limiting
2. **Cache**: Cache misses (acceptable, not critical)
3. **Services**: Continue operating normally
4. **No Data Loss**: Redis is not primary storage

**Configuration:**
```java
// Graceful degradation in RedisRateLimitingFilter
.onErrorResume(e -> {
    // Fallback to in-memory rate limiting
    return new RateLimitingFilter().apply(config).filter(exchange, chain);
})
```

**Monitoring:**
- **Metric**: `redis.connection.errors`
- **Alert**: If connection errors > 10/minute
- **Action**: Check Redis server health

---

## DATABASE FAILURE HANDLING

### What Happens If Database Goes Down?

**Scenario:** MySQL database becomes unavailable

**System Behavior:**
1. **Health Check**: Fails immediately
2. **Readiness Probe**: Returns DOWN
3. **Services**: Stop accepting new requests
4. **Existing Requests**: Complete or timeout
5. **Recovery**: Automatic when DB recovers

**Connection Pooling:**
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

**Monitoring:**
- **Metric**: `hikari.connections.active`
- **Alert**: If active connections > 80% of max
- **Action**: Increase pool size or scale database

**Recovery:**
1. Database automatically recovers
2. Connection pool reconnects
3. Health check passes
4. Services resume normal operation

---

## EXTERNAL API FAILURE HANDLING

### WhatsApp API Failure

**Scenario:** WhatsApp API returns error or times out

**System Behavior:**
1. **Retry**: 3 attempts with exponential backoff (1s, 2s, 4s)
2. **If All Retries Fail**: Message logged, operation continues
3. **No Blocking**: Core CRM operations not affected
4. **User Experience**: User sees success, message queued for retry

**Configuration:**
```java
@Retry(name = "whatsappApi")
public String sendTextMessage(WhatsappMessageRequestDto requestDto) {
    // Retry logic handled by Resilience4j
}
```

**Monitoring:**
- **Metric**: `resilience4j.retry.calls.failed`
- **Alert**: If failure rate > 10%
- **Action**: Check WhatsApp API status, review API credentials

### Email Service Failure

**Scenario:** Email provider (SMTP) becomes unavailable

**System Behavior:**
1. **Retry**: 3 attempts with exponential backoff
2. **If All Retries Fail**: Logs to console, operation continues
3. **No Blocking**: Email sending is async, doesn't block requests
4. **User Experience**: No impact on core operations

**Configuration:**
```java
@Retry(name = "emailApi")
@Async("asyncExecutor")
public void sendSimpleMessage(String to, String subject, String text) {
    // Retry logic handled by Resilience4j
}
```

**Monitoring:**
- **Metric**: `resilience4j.retry.calls.failed`
- **Alert**: If failure rate > 10%
- **Action**: Check SMTP server, review email configuration

### OAuth Provider Failure

**Scenario:** Google/GitHub OAuth becomes unavailable

**System Behavior:**
1. **OAuth Login**: Fails gracefully
2. **Error Handling**: Redirects to login page with error message
3. **No System Impact**: Only affects OAuth login, not core system
4. **Fallback**: Users can use email/password login

**Configuration:**
```java
// OAuth2FailureHandler redirects to login with error
String errorUrl = frontendUrl + "/login?error=oauth_error&message=" + errorMessage;
```

---

## API GATEWAY FAILURE HANDLING

### Circuit Breaker

**Purpose:** Prevent cascading failures

**Configuration:**
```yaml
resilience4j:
  circuitbreaker:
    configs:
      default:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 10000
```

**Behavior:**
- **Closed**: Normal operation
- **Open**: Circuit open, returns fallback immediately
- **Half-Open**: Testing if service recovered

**Fallback:**
- Returns 503 Service Unavailable
- Message: "Service temporarily unavailable"

**Monitoring:**
- **Metric**: `resilience4j.circuitbreaker.state`
- **Alert**: If circuit opens
- **Action**: Check target service health

### Rate Limiting

**Purpose:** Prevent abuse and ensure fair usage

**Configuration:**
- **Window**: 60 seconds
- **Max Requests**: 100 per window per IP
- **Strategy**: Sliding window

**Behavior:**
- **Within Limit**: Request processed
- **Exceeded**: Returns 429 Too Many Requests
- **Fallback**: If Redis unavailable, uses in-memory limiter

**Monitoring:**
- **Metric**: `rate.limit.requests.exceeded`
- **Alert**: If rate limit exceeded > 100/minute
- **Action**: Review if legitimate traffic or attack

---

## AUTOMATION RULE FAILURE HANDLING

### Infinite Loop Prevention

**Protection:**
- **Max Depth**: 5 levels
- **Rate Limiting**: 10 seconds minimum between executions
- **Tracking**: Execution depth and timing tracked

**Configuration:**
```java
private static final int MAX_EXECUTION_DEPTH = 5;
private static final long MIN_EXECUTION_INTERVAL_SECONDS = 10;
```

**Behavior:**
- **Exceeds Depth**: Rule execution stopped
- **Too Frequent**: Rule execution skipped
- **Logging**: All prevention actions logged

---

## MONITORING & ALERTING

### Key Metrics

1. **Kafka Consumer Lag**: `kafka.consumer.records.lag.max`
   - **Alert**: > 1000 messages
   - **Action**: Scale consumers

2. **API Error Rate**: `http.server.requests.errors`
   - **Alert**: > 5% for 5 minutes
   - **Action**: Check logs, investigate

3. **Response Time**: `http.server.requests.duration`
   - **Alert**: P95 > 2 seconds
   - **Action**: Optimize queries, scale services

4. **JVM Heap**: `jvm.memory.used`
   - **Alert**: > 80% of max
   - **Action**: Increase heap or scale

5. **Database Connections**: `hikari.connections.active`
   - **Alert**: > 80% of max
   - **Action**: Increase pool size

### Alert Actions

**Immediate Actions:**
1. Check service health endpoints
2. Review error logs
3. Check external dependencies
4. Scale services if needed

**Long-term Actions:**
1. Root cause analysis
2. Optimize slow queries
3. Increase resource limits
4. Improve error handling

---

## BEST PRACTICES

1. **Always Retry**: Use exponential backoff
2. **Never Block**: Async processing for non-critical operations
3. **Graceful Degradation**: Fallback mechanisms
4. **Monitor Everything**: Comprehensive metrics
5. **Alert Early**: Proactive monitoring
6. **Document Failures**: Learn from incidents

---

**END OF FAILURE HANDLING GUIDE**

