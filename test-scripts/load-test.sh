#!/bin/bash

# DATABASE LOAD TEST
# Tests pagination and query performance with large datasets

echo "=========================================="
echo "DATABASE LOAD TEST"
echo "=========================================="
echo ""

BASE_URL="http://localhost:8080/api"

# Test pagination on leads endpoint
echo "Testing Leads pagination..."
for page in {0..10}; do
    response=$(curl -s -w "\n%{http_code}" "${BASE_URL}/leads?page=${page}&size=20" \
        -H "Authorization: Bearer YOUR_TOKEN_HERE")
    http_code=$(echo "$response" | tail -n1)
    if [ "$http_code" -eq 200 ]; then
        echo "✓ Page $page: OK"
    else
        echo "✗ Page $page: FAILED (HTTP $http_code)"
    fi
done

echo ""
echo "Testing Deals pagination..."
for page in {0..10}; do
    response=$(curl -s -w "\n%{http_code}" "${BASE_URL}/deals?page=${page}&size=20" \
        -H "Authorization: Bearer YOUR_TOKEN_HERE")
    http_code=$(echo "$response" | tail -n1)
    if [ "$http_code" -eq 200 ]; then
        echo "✓ Page $page: OK"
    else
        echo "✗ Page $page: FAILED (HTTP $http_code)"
    fi
done

echo ""
echo "Load test complete!"

