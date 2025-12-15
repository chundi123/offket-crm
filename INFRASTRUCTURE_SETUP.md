# Infrastructure Setup Guide

This guide helps you set up MySQL and Kafka using Docker for easier local development.

## Prerequisites

- Docker Desktop installed and running
- Docker Compose installed (comes with Docker Desktop)

## Quick Start

### Start All Infrastructure

```bash
# Start MySQL and Kafka
docker-compose -f docker-compose-infrastructure.yml up -d

# Verify services are running
docker ps
```

### Stop All Infrastructure

```bash
docker-compose -f docker-compose-infrastructure.yml down

# To remove volumes (deletes data)
docker-compose -f docker-compose-infrastructure.yml down -v
```

## Services Included

### 1. MySQL Database
- **Container:** `crm-mysql`
- **Port:** 3306
- **Database:** `crm_db`
- **Root Password:** `chandra@123`
- **User:** `crm_user`
- **Password:** `crm_password`

### 2. Zookeeper
- **Container:** `crm-zookeeper`
- **Port:** 2181
- **Purpose:** Required for Kafka coordination

### 3. Kafka
- **Container:** `crm-kafka`
- **Port:** 9092 (external), 29092 (internal)
- **Purpose:** Message broker for event-driven features

### 4. Kafka UI (Optional)
- **Container:** `crm-kafka-ui`
- **Port:** 8080 (only if monitoring profile enabled)
- **Purpose:** Web UI for monitoring Kafka topics and messages

## Detailed Setup

### Step 1: Start Infrastructure

```bash
# Start services
docker-compose -f docker-compose-infrastructure.yml up -d

# View logs
docker-compose -f docker-compose-infrastructure.yml logs -f

# Check service status
docker-compose -f docker-compose-infrastructure.yml ps
```

### Step 2: Verify MySQL

```bash
# Connect to MySQL
docker exec -it crm-mysql mysql -u root -p
# Password: chandra@123

# Or from host machine
mysql -h 127.0.0.1 -P 3306 -u root -p
# Password: chandra@123

# Verify database exists
SHOW DATABASES;
USE crm_db;
```

### Step 3: Verify Kafka

```bash
# List Kafka topics
docker exec -it crm-kafka kafka-topics --list --bootstrap-server localhost:9092

# Create a test topic
docker exec -it crm-kafka kafka-topics --create \
  --bootstrap-server localhost:9092 \
  --replication-factor 1 \
  --partitions 1 \
  --topic test-topic

# Produce a test message
docker exec -it crm-kafka kafka-console-producer \
  --bootstrap-server localhost:9092 \
  --topic test-topic

# Consume messages (in another terminal)
docker exec -it crm-kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic test-topic \
  --from-beginning
```

### Step 4: Access Kafka UI (Optional)

```bash
# Start with monitoring profile
docker-compose -f docker-compose-infrastructure.yml --profile monitoring up -d

# Access Kafka UI
# Open: http://localhost:8080
```

## Configuration

### Update Database Credentials

If you need different credentials, edit `docker-compose-infrastructure.yml`:

```yaml
environment:
  MYSQL_ROOT_PASSWORD: your_password
  MYSQL_DATABASE: your_database
  MYSQL_USER: your_user
  MYSQL_PASSWORD: your_password
```

Then update `application.yml` in your services to match.

### Change Ports

If ports are already in use, update the port mappings:

```yaml
ports:
  - "3307:3306"  # Use 3307 instead of 3306
```

Then update `application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3307/crm_db
```

## Troubleshooting

### MySQL Connection Issues

```bash
# Check if container is running
docker ps | grep mysql

# Check MySQL logs
docker logs crm-mysql

# Restart MySQL
docker restart crm-mysql

# Check MySQL health
docker exec crm-mysql mysqladmin ping -h localhost -u root -pchandra@123
```

### Kafka Connection Issues

```bash
# Check if Kafka is running
docker ps | grep kafka

# Check Kafka logs
docker logs crm-kafka

# Restart Kafka
docker restart crm-kafka

# Verify Kafka is accessible
docker exec crm-kafka kafka-broker-api-versions --bootstrap-server localhost:9092
```

### Port Conflicts

If ports are already in use:

1. **Find process using port:**
   ```bash
   # Windows
   netstat -ano | findstr :3306
   
   # Linux/Mac
   lsof -i :3306
   ```

2. **Change port in docker-compose-infrastructure.yml:**
   ```yaml
   ports:
     - "3307:3306"  # Use different external port
   ```

3. **Update application.yml** to use new port

### Data Persistence

Data is stored in Docker volumes:

```bash
# List volumes
docker volume ls

# Inspect volume
docker volume inspect crm_mysql_data

# Backup data
docker exec crm-mysql mysqldump -u root -pchandra@123 crm_db > backup.sql

# Restore data
docker exec -i crm-mysql mysql -u root -pchandra@123 crm_db < backup.sql
```

## Clean Up

### Stop Services
```bash
docker-compose -f docker-compose-infrastructure.yml down
```

### Remove Volumes (Deletes All Data)
```bash
docker-compose -f docker-compose-infrastructure.yml down -v
```

### Remove Everything
```bash
# Stop and remove containers, networks, volumes
docker-compose -f docker-compose-infrastructure.yml down -v --remove-orphans

# Remove images (optional)
docker rmi mysql:8.0 confluentinc/cp-kafka:latest confluentinc/cp-zookeeper:latest
```

## Health Checks

All services include health checks. Check status:

```bash
# Check all services
docker-compose -f docker-compose-infrastructure.yml ps

# Check specific service health
docker inspect crm-mysql | grep Health -A 10
docker inspect crm-kafka | grep Health -A 10
```

## Integration with Backend Services

Once infrastructure is running, your backend services should connect automatically:

1. **MySQL:** Services will connect on `localhost:3306`
2. **Kafka:** Services will connect on `localhost:9092`

No additional configuration needed if using default ports.

## Monitoring

### View Logs

```bash
# All services
docker-compose -f docker-compose-infrastructure.yml logs -f

# Specific service
docker-compose -f docker-compose-infrastructure.yml logs -f mysql
docker-compose -f docker-compose-infrastructure.yml logs -f kafka
```

### Resource Usage

```bash
# Check resource usage
docker stats crm-mysql crm-kafka crm-zookeeper
```

## Production Considerations

For production, consider:

1. **Change default passwords**
2. **Use secrets management**
3. **Enable SSL/TLS**
4. **Set up backups**
5. **Configure resource limits**
6. **Use persistent volumes**
7. **Set up monitoring and alerting**

## Next Steps

After infrastructure is running:

1. Start backend services (see `LOCAL_RUN_GUIDE.md`)
2. Start frontend (see `LOCAL_RUN_GUIDE.md`)
3. Test the complete system

---

**Note:** This setup is for local development only. For production, use proper infrastructure management tools and follow security best practices.

