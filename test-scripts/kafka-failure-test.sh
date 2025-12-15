#!/bin/bash

# KAFKA FAILURE SIMULATION TEST
# Tests retry, DLQ, and idempotency

echo "=========================================="
echo "KAFKA FAILURE SIMULATION TEST"
echo "=========================================="
echo ""

echo "This test requires:"
echo "1. Kafka running on localhost:9092"
echo "2. Kafka consumer service running"
echo "3. DLQ topic created: crm-notifications-dlq"
echo ""

# Check if Kafka is running
if command -v kafka-topics.sh &> /dev/null; then
    echo "✓ Kafka tools found"
    
    # List topics
    echo "Listing Kafka topics..."
    kafka-topics.sh --list --bootstrap-server localhost:9092
    
    # Check if DLQ topic exists
    if kafka-topics.sh --list --bootstrap-server localhost:9092 | grep -q "crm-notifications-dlq"; then
        echo "✓ DLQ topic exists"
    else
        echo "✗ DLQ topic not found. Create it with:"
        echo "  kafka-topics.sh --create --topic crm-notifications-dlq --partitions 3 --replication-factor 2 --bootstrap-server localhost:9092"
    fi
else
    echo "⚠ Kafka tools not found in PATH"
fi

echo ""
echo "Manual testing steps:"
echo "1. Stop Kafka consumer service"
echo "2. Produce test events to crm-notifications topic"
echo "3. Restart consumer service"
echo "4. Verify messages are replayed"
echo "5. Simulate consumer crash mid-processing"
echo "6. Verify failed messages go to DLQ"
echo ""

