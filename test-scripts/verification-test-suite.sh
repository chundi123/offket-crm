#!/bin/bash

# SRE + QA VERIFICATION TEST SUITE
# This script performs comprehensive verification of the CRM system

set -e

echo "=========================================="
echo "SRE + QA VERIFICATION TEST SUITE"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

PASS_COUNT=0
FAIL_COUNT=0
WARN_COUNT=0

# Test result tracking
test_pass() {
    echo -e "${GREEN}✓ PASS${NC}: $1"
    ((PASS_COUNT++))
}

test_fail() {
    echo -e "${RED}✗ FAIL${NC}: $1"
    ((FAIL_COUNT++))
}

test_warn() {
    echo -e "${YELLOW}⚠ WARN${NC}: $1"
    ((WARN_COUNT++))
}

# STEP 1: STARTUP & HEALTH VERIFICATION
echo "STEP 1: STARTUP & HEALTH VERIFICATION"
echo "--------------------------------------"

# Check if services are running
if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    test_pass "API Gateway health endpoint accessible"
else
    test_fail "API Gateway health endpoint not accessible"
fi

# Check Eureka
if curl -s http://localhost:8761 > /dev/null 2>&1; then
    test_pass "Eureka server accessible"
else
    test_fail "Eureka server not accessible"
fi

# Check readiness
if curl -s http://localhost:8080/actuator/health/readiness > /dev/null 2>&1; then
    test_pass "Readiness probe accessible"
else
    test_fail "Readiness probe not accessible"
fi

# Check liveness
if curl -s http://localhost:8080/actuator/health/liveness > /dev/null 2>&1; then
    test_pass "Liveness probe accessible"
else
    test_fail "Liveness probe not accessible"
fi

echo ""

# STEP 2: ROLE-BASED ACCESS TESTING
echo "STEP 2: ROLE-BASED ACCESS TESTING"
echo "----------------------------------"
test_warn "Manual testing required: Login as ADMIN, SALES, SUPPORT and verify data isolation"
echo ""

# STEP 3: KAFKA FAILURE SIMULATION
echo "STEP 3: KAFKA FAILURE SIMULATION"
echo "--------------------------------"
test_warn "Manual testing required: Stop Kafka consumers, produce events, restart and verify replay"
test_warn "Create DLQ topic: kafka-topics.sh --create --topic crm-notifications-dlq"
echo ""

# STEP 4: REDIS FAILURE & MEMORY TEST
echo "STEP 4: REDIS FAILURE & MEMORY TEST"
echo "-----------------------------------"
if command -v redis-cli &> /dev/null; then
    if redis-cli ping > /dev/null 2>&1; then
        test_pass "Redis is running"
        # Check TTL on keys
        test_warn "Manual verification needed: Check TTL on all Redis keys"
    else
        test_warn "Redis not running - graceful degradation should work"
    fi
else
    test_warn "Redis CLI not found - cannot verify Redis"
fi
echo ""

# STEP 5: EXTERNAL API FAILURE SIMULATION
echo "STEP 5: EXTERNAL API FAILURE SIMULATION"
echo "---------------------------------------"
test_warn "Manual testing required: Simulate WhatsApp/Email API failures and verify retry"
echo ""

# STEP 6: DATABASE LOAD & QUERY SAFETY
echo "STEP 6: DATABASE LOAD & QUERY SAFETY"
echo "------------------------------------"
test_warn "Manual testing required: Test with 10k+ records, verify pagination"
test_warn "Check database indexes: SHOW INDEXES FROM leads;"
echo ""

# STEP 7: AUTOMATION & AI RULE EXECUTION SAFETY
echo "STEP 7: AUTOMATION & AI RULE EXECUTION SAFETY"
echo "---------------------------------------------"
test_warn "Manual testing required: Test rapid triggers, verify loop prevention"
echo ""

# STEP 8: API GATEWAY STRESS & RATE LIMITING
echo "STEP 8: API GATEWAY STRESS & RATE LIMITING"
echo "------------------------------------------"
test_warn "Manual testing required: Send burst traffic, verify rate limiting"
echo ""

# STEP 9: SECURITY VALIDATION
echo "STEP 9: SECURITY VALIDATION"
echo "---------------------------"
test_warn "Manual testing required: Test expired JWT, invalid roles, malformed input"
echo ""

# STEP 10: OBSERVABILITY & LOGGING
echo "STEP 10: OBSERVABILITY & LOGGING"
echo "--------------------------------"
if curl -s http://localhost:8080/actuator/metrics > /dev/null 2>&1; then
    test_pass "Metrics endpoint accessible"
else
    test_fail "Metrics endpoint not accessible"
fi

if curl -s http://localhost:8080/actuator/prometheus > /dev/null 2>&1; then
    test_pass "Prometheus endpoint accessible"
else
    test_warn "Prometheus endpoint not accessible (may not be enabled)"
fi
echo ""

# SUMMARY
echo "=========================================="
echo "VERIFICATION SUMMARY"
echo "=========================================="
echo -e "${GREEN}PASS:${NC} $PASS_COUNT"
echo -e "${RED}FAIL:${NC} $FAIL_COUNT"
echo -e "${YELLOW}WARN:${NC} $WARN_COUNT"
echo ""

if [ $FAIL_COUNT -eq 0 ]; then
    echo -e "${GREEN}All automated tests passed!${NC}"
    exit 0
else
    echo -e "${RED}Some tests failed. Please review above.${NC}"
    exit 1
fi

