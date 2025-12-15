# Quick Start Guide - CRM System

## Prerequisites Check

```bash
# Verify Java 17+
java -version

# Verify Maven
mvn -version

# Verify Node.js 18+
node -v
npm -v

# Verify MySQL
mysql --version
```

## 1. MySQL Setup (5 minutes)

### Windows
```bash
# Start MySQL service
net start MySQL80

# Create database
mysql -u root -p
CREATE DATABASE crm_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
EXIT;
```

### Docker (Alternative)
```bash
docker run --name mysql-crm \
  -e MYSQL_ROOT_PASSWORD=chandra@123 \
  -e MYSQL_DATABASE=crm_db \
  -p 3306:3306 \
  -d mysql:8.0
```

## 2. Kafka Setup (Optional - 2 minutes)

```bash
# Using Docker
docker-compose up -d
```

Or create `docker-compose-kafka.yml`:
```yaml
version: '3.8'
services:
  zookeeper:
    image: confluentinc/cp-zookeeper:latest
    ports:
      - "2181:2181"
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
  
  kafka:
    image: confluentinc/cp-kafka:latest
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
```

## 3. Backend Services (10 minutes)

### Option A: Automated Script (Windows)
```bash
start-all-services.bat
```

### Option B: Manual Start

**Terminal 1 - Eureka Server:**
```bash
cd eureka-server
mvn spring-boot:run
# Wait for "Started EurekaServerApplication"
```

**Terminal 2 - Auth Service:**
```bash
cd auth-service
mvn spring-boot:run
```

**Terminal 3 - API Gateway:**
```bash
cd gateway
mvn spring-boot:run
```

**Terminal 4 - Main CRM Service:**
```bash
mvn spring-boot:run
```

**Terminal 5+ - Other Services (can run in parallel):**
```bash
# Lead Service
cd lead-service && mvn spring-boot:run

# Deal Service  
cd deal-service && mvn spring-boot:run

# Contact Service
cd contact-service && mvn spring-boot:run

# Ticket Service
cd ticket-service && mvn spring-boot:run

# Task Service
cd task-service && mvn spring-boot:run

# Notification Service
cd notification-service && mvn spring-boot:run

# Report Service
cd report-service && mvn spring-boot:run

# AI Service
cd ai-service && mvn spring-boot:run

# Audit Service
cd audit-service && mvn spring-boot:run

# WhatsApp Service
cd whatsapp-service && mvn spring-boot:run
```

## 4. Frontend (2 minutes)

```bash
cd frontend
npm install
npm run dev
```

## 5. Verify Everything is Running

### Check Eureka Dashboard
- Open: http://localhost:8761
- Login: `admin` / `admin123`
- All services should appear (may take 30-60 seconds)

### Check Frontend
- Open: http://localhost:5173
- Should see login page

### Test API
```bash
# Health check
curl http://localhost:8080/actuator/health

# Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123"}'
```

## Service Ports Reference

| Service | Port | URL |
|---------|------|-----|
| Frontend | 5173 | http://localhost:5173 |
| API Gateway | 8080 | http://localhost:8080 |
| Eureka | 8761 | http://localhost:8761 |
| Main CRM | 8081 | http://localhost:8081 |
| Auth | 8082 | http://localhost:8082 |
| Lead | 8083 | http://localhost:8083 |
| Deal | 8084 | http://localhost:8084 |
| Contact | 8085 | http://localhost:8085 |
| Ticket | 8086 | http://localhost:8086 |
| Task | 8087 | http://localhost:8087 |
| Notification | 8088 | http://localhost:8088 |
| Report | 8089 | http://localhost:8089 |
| AI | 8090 | http://localhost:8090 |
| Audit | 8091 | http://localhost:8091 |
| WhatsApp | 8092 | http://localhost:8092 |

## Common Issues & Quick Fixes

### Port Already in Use
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

### MySQL Connection Failed
```bash
# Check MySQL is running
net start MySQL80  # Windows
sudo systemctl start mysql  # Linux

# Test connection
mysql -u root -p
```

### Service Not Registering in Eureka
- Wait 30-60 seconds
- Check service logs for errors
- Verify Eureka URL in service's `application.yml`

### Frontend Can't Connect
- Verify API Gateway is running (port 8080)
- Check browser console for errors
- Verify proxy in `vite.config.js`

## Stop All Services

### Windows
```bash
# Stop all Java processes
taskkill /F /IM java.exe

# Or use stop script if available
stop-all.bat
```

### Linux/Mac
```bash
# Find and kill Java processes
jps -l
kill -9 <PID>

# Or
pkill -f spring-boot
```

## Next Steps

1. **Test with Postman**
   - Import `CRM_API_Collection.postman_collection.json`
   - Test authentication and API endpoints

2. **Explore Frontend**
   - Register a new user
   - Login and explore dashboards
   - Test CRUD operations

3. **Configure Email** (for notifications)
   - Update SMTP in `application.yml`
   - Use Gmail App Password

4. **Read Full Documentation**
   - See `LOCAL_RUN_GUIDE.md` for detailed instructions

---

**Total Setup Time:** ~20 minutes (first time)
**Subsequent Starts:** ~5 minutes

