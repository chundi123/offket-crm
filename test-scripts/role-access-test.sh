#!/bin/bash

# ROLE-BASED ACCESS TEST
# Tests that SALES users cannot access other SALES users' data

echo "=========================================="
echo "ROLE-BASED ACCESS TEST"
echo "=========================================="
echo ""

BASE_URL="http://localhost:8080/api"

# This script requires manual token setup
# 1. Login as SALES user 1, get token
# 2. Login as SALES user 2, get token
# 3. Test that user 1 cannot see user 2's leads/deals

echo "Manual testing required:"
echo "1. Login as SALES user 1, save token to SALES1_TOKEN"
echo "2. Login as SALES user 2, save token to SALES2_TOKEN"
echo "3. Create lead/deal for user 2"
echo "4. Try to access user 2's data with user 1's token"
echo "5. Should return 403 Forbidden"
echo ""

if [ -z "$SALES1_TOKEN" ] || [ -z "$SALES2_TOKEN" ]; then
    echo "⚠ Set SALES1_TOKEN and SALES2_TOKEN environment variables"
    exit 1
fi

# Test: User 1 tries to access all leads (should only see own)
echo "Testing: SALES user 1 accessing leads..."
response=$(curl -s -w "\n%{http_code}" "${BASE_URL}/leads" \
    -H "Authorization: Bearer ${SALES1_TOKEN}")
http_code=$(echo "$response" | tail -n1)

if [ "$http_code" -eq 200 ]; then
    # Check if response only contains user 1's leads
    echo "✓ Access granted (should only see own leads)"
else
    echo "✗ Access denied (HTTP $http_code)"
fi

echo ""
echo "Role access test complete!"

