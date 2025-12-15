# Complete Local Run Guide - CRM System

This guide provides step-by-step instructions to set up and run the entire CRM system locally, including MySQL, all backend microservices, and the React frontend.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [MySQL Setup](#mysql-setup)
3. [Kafka Setup (Optional)](#kafka-setup-optional)
4. [Backend Services Setup](#backend-services-setup)
5. [Frontend Setup](#frontend-setup)
6. [Running the Complete System](#running-the-complete-system)
7. [Verification](#verification)
8. [Troubleshooting](#troubleshooting)

---

## Prerequisites

### Required Software

1. **Java Development Kit (JDK) 17 or higher**
   - Download: https://adoptium.net/ or https://www.oracle.com/java/technologies/downloads/
   - Verify installation:
     ```bash
     java -version
     javac -version
     ```
   - Should show Java 17 or higher

2. **Maven 3.6+**
   - Download: https://maven.apache.org/download.cgi
   - Verify installation:
     ```bash
     mvn -version
     ```
   - Should show Maven 3.6 or higher

3. **MySQL 8.0+**
   - Download: https://dev.mysql.com/downloads/mysql/
   - Or use MySQL via Docker (see below)

4. **Node.js 18+ and npm**
   - Download: https://nodejs.org/
   - Verify installation:
     ```bash
     node -v
     npm -v
     ```
   - Should show Node.js 18+ and npm 9+

5. **Git** (for cloning the repository)
   - Download: https://git-scm.com/downloads

### Optional Software

- **Kafka** (for event-driven features)
- **Docker** (for easier MySQL/Kafka setup)
- **Postman** (for API testing)

---

## MySQL Setup

### Option 1: MySQL Installation (Recommended for Windows)

1. **Download and Install MySQL**
   - Download MySQL Community Server from: https://dev.mysql.com/downloads/mysql/
   - Run the installer
   - Choose "Developer Default" setup type
   - Complete the installation wizard

2. **Configure MySQL**
   - During installation, set root password: `chandra@123` (or update in application.yml)
   - Ensure MySQL service is running:
     ```bash
     # Windows
     net start MySQL80
     
     # Or check Services app
     services.msc
     ```

3. **Create Database**
   ```sql
   -- Connect to MySQL
   mysql -u root -p
   -- Enter password: chandra@123
   
   -- Create database
   CREATE DATABASE IF NOT EXISTS crm_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   
   -- Verify
   SHOW DATABASES;
   USE crm_db;
   
   -- Exit
   EXIT;
   ```

4. **Update Configuration (if using different credentials)**
   - Edit `src/main/resources/application.yml`
   - Update database connection:
     ```yaml
     spring:
       datasource:
         url: jdbc:mysql://localhost:3306/crm_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
         username: root
         password: your_password_here
     ```

### Option 2: MySQL via Docker

1. **Install Docker Desktop**
   - Download: https://www.docker.com/products/docker-desktop/

2. **Run MySQL Container**
   ```bash
   docker run --name mysql-crm \
     -e MYSQL_ROOT_PASSWORD=chandra@123 \
     -e MYSQL_DATABASE=crm_db \
     -p 3306:3306 \
     -d mysql:8.0
   ```

3. **Verify MySQL is Running**
   ```bash
   docker ps
   docker logs mysql-crm
   ```

4. **Connect to MySQL**
   ```bash
   docker exec -it mysql-crm mysql -u root -p
   # Password: chandra@123
   ```

### Verify MySQL Connection

```bash
# Test connection
mysql -u root -pchandra@123 -e "SELECT 1"

# Or
mysql -u root -p
# Enter password when prompted
```

---

## Kafka Setup (Optional)

Kafka is required for event-driven features like notifications, audit logs, and WhatsApp integration.

### Option 1: Kafka via Docker (Recommended)

1. **Create docker-compose.yml for Kafka**
   ```yaml
   version: '3.8'
   services:
     zookeeper:
       image: confluentinc/cp-zookeeper:latest
       environment:
         ZOOKEEPER_CLIENT_PORT: 2181
         ZOOKEEPER_TICK_TIME: 2000
       ports:
         - "2181:2181"
     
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
         KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
   ```

2. **Start Kafka**
   ```bash
   docker-compose up -d
   ```

3. **Verify Kafka is Running**
   ```bash
   docker ps
   # Should see zookeeper and kafka containers
   ```

### Option 2: Kafka Manual Installation

1. **Download Kafka**
   - Download from: https://kafka.apache.org/downloads
   - Extract to a directory (e.g., `C:\kafka`)

2. **Start Zookeeper**
   ```bash
   cd C:\kafka
   .\bin\windows\zookeeper-server-start.bat .\config\zookeeper.properties
   ```

3. **Start Kafka** (in a new terminal)
   ```bash
   cd C:\kafka
   .\bin\windows\kafka-server-start.bat .\config\server.properties
   ```

### Verify Kafka Connection

```bash
# List topics
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092
```

---

## Backend Services Setup

### Service Architecture

The CRM system consists of the following microservices:

| Service | Port | Description |
|---------|------|-------------|
| Eureka Server | 8761 | Service Discovery |
| API Gateway | 8080 | API Gateway (Entry Point) |
| Auth Service | 8082 | Authentication & Authorization |
| Main CRM Service | 8081 | Core CRM functionality |
| Lead Service | 8083 | Lead Management |
| Deal Service | 8084 | Deal Management |
| Contact Service | 8085 | Contact Management |
| Ticket Service | 8086 | Support Tickets |
| Task Service | 8087 | Task Management |
| Notification Service | 8088 | Notifications |
| Report Service | 8089 | Reporting |
| AI Service | 8090 | AI Features |
| Audit Service | 8091 | Audit Logging |
| WhatsApp Service | 8092 | WhatsApp Integration |

### Step 1: Clone/Download the Repository

```bash
# If using Git
git clone <repository-url>
cd crm

# Or extract the project folder
```

### Step 2: Build All Services

1. **Build Parent Project**
   ```bash
   # From project root
   mvn clean install -DskipTests
   ```

2. **Build Individual Services** (if needed)
   ```bash
   # Build Eureka Server
   cd eureka-server
   mvn clean install -DskipTests
   cd ..
   
   # Build API Gateway
   cd gateway
   mvn clean install -DskipTests
   cd ..
   
   # Build other services similarly
   ```

### Step 3: Configure Services

#### Main CRM Service Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/crm_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: root
    password: chandra@123  # Update if different
    
  kafka:
    bootstrap-servers: localhost:9092  # Update if Kafka is on different host
    
  mail:
    host: smtp.gmail.com
    port: 587
    username: your-email@gmail.com  # Update with your email
    password: your-app-password      # Update with app password
```

#### Service-Specific Ports

Each service has its own `application.yml`. Verify ports match the table above.

### Step 4: Start Services

#### Option 1: Automated Script (Windows)

```bash
# Run the startup script
start-all-services.bat
```

This script will:
- Check MySQL connection
- Start Eureka Server first
- Start all microservices in order
- Open separate windows for each service

#### Option 2: Manual Start (Recommended for Debugging)

**Start in this order:**

1. **Eureka Server** (Must start first)
   ```bash
   cd eureka-server
   mvn spring-boot:run
   # Wait for "Started EurekaServerApplication" message
   # Access: http://localhost:8761
   ```

2. **Auth Service**
   ```bash
   cd auth-service
   mvn spring-boot:run
   # Wait for service to register with Eureka
   ```

3. **API Gateway**
   ```bash
   cd gateway
   mvn spring-boot:run
   # Wait for service to register with Eureka
   ```

4. **Main CRM Service**
   ```bash
   # From project root
   mvn spring-boot:run
   # Wait for service to register with Eureka
   ```

5. **Other Microservices** (can start in parallel)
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

#### Option 3: Using Maven Multi-Module Build

```bash
# From project root
mvn spring-boot:run -pl eureka-server
# Wait, then in new terminals:
mvn spring-boot:run -pl auth-service
mvn spring-boot:run -pl gateway
# etc.
```

### Step 5: Verify Services are Running

1. **Check Eureka Dashboard**
   - Open: http://localhost:8761
   - Login: `admin` / `admin123`
   - Verify all services are registered (may take 30-60 seconds)

2. **Check Service Health**
   ```bash
   # API Gateway
   curl http://localhost:8080/actuator/health
   
   # Main CRM Service
   curl http://localhost:8081/actuator/health
   
   # Other services (replace port)
   curl http://localhost:8082/actuator/health
   ```

3. **Check Service Logs**
   - Each service should show "Started [ServiceName]Application"
   - No critical errors in logs

---

## Frontend Setup

### Step 1: Navigate to Frontend Directory

```bash
cd frontend
```

### Step 2: Install Dependencies

```bash
npm install
```

This will install all required packages:
- React 18
- Vite
- Tailwind CSS
- Redux Toolkit
- React Router
- Axios
- And other dependencies

### Step 3: Configure API Endpoint

Edit `frontend/src/config/env.js` or create `.env` file:

```javascript
// .env file
VITE_API_BASE_URL=http://localhost:8080
```

Or update `frontend/vite.config.js` proxy settings:

```javascript
export default defineConfig({
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      }
    }
  }
})
```

### Step 4: Start Development Server

```bash
npm run dev
```

The frontend will start on: **http://localhost:5173** (or next available port)

### Step 5: Build for Production (Optional)

```bash
npm run build
```

This creates an optimized production build in the `dist` folder.

---

## Running the Complete System

### Quick Start Checklist

- [ ] MySQL is running and database `crm_db` exists
- [ ] Kafka is running (optional, for event-driven features)
- [ ] Eureka Server is running on port 8761
- [ ] All backend services are running and registered with Eureka
- [ ] Frontend dependencies are installed
- [ ] Frontend development server is running

### Startup Sequence

1. **Start Infrastructure**
   ```bash
   # MySQL (if not running as service)
   # Windows: net start MySQL80
   # Linux/Mac: sudo systemctl start mysql
   
   # Kafka (if using)
   docker-compose up -d
   ```

2. **Start Backend Services**
   ```bash
   # Option 1: Use automated script
   start-all-services.bat
   
   # Option 2: Start manually (see Backend Services Setup)
   ```

3. **Start Frontend**
   ```bash
   cd frontend
   npm run dev
   ```

### Access Points

| Service | URL | Credentials |
|---------|-----|-------------|
| Frontend | http://localhost:5173 | - |
| API Gateway | http://localhost:8080 | - |
| Eureka Dashboard | http://localhost:8761 | admin / admin123 |
| Swagger UI | http://localhost:8080/swagger-ui.html | - |
| Main CRM Service | http://localhost:8081 | - |

---

## Verification

### 1. Verify Backend Services

**Check Eureka Dashboard:**
- Open http://localhost:8761
- Login with `admin` / `admin123`
- All services should appear in "Instances currently registered with Eureka"

**Test API Endpoints:**
```bash
# Health check
curl http://localhost:8080/actuator/health

# Test authentication (should return 401 without token)
curl http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"test123"}'
```

### 2. Verify Frontend

1. Open http://localhost:5173
2. You should see the login page
3. Check browser console for errors
4. Verify API calls are being made to correct endpoints

### 3. Test Complete Flow

1. **Register a User**
   - Use Postman or frontend registration
   - Endpoint: `POST http://localhost:8080/api/auth/register`

2. **Login**
   - Endpoint: `POST http://localhost:8080/api/auth/login`
   - Should return JWT token

3. **Access Protected Endpoint**
   - Use token in Authorization header
   - Example: `GET http://localhost:8080/api/users`
   - Should return user list (if admin)

---

## Troubleshooting

### Common Issues

#### 1. MySQL Connection Failed

**Error:** `Communications link failure` or `Access denied`

**Solutions:**
- Verify MySQL is running:
  ```bash
  # Windows
  net start MySQL80
  
  # Check status
  mysql -u root -p
  ```
- Verify credentials in `application.yml`
- Check MySQL port (default: 3306)
- Ensure database `crm_db` exists
- Check firewall settings

#### 2. Port Already in Use

**Error:** `Port 8080 is already in use`

**Solutions:**
- Find process using the port:
  ```bash
  # Windows
  netstat -ano | findstr :8080
  taskkill /PID <PID> /F
  
  # Linux/Mac
  lsof -i :8080
  kill -9 <PID>
  ```
- Change port in `application.yml`:
  ```yaml
  server:
    port: 8081  # Change to available port
  ```

#### 3. Eureka Service Not Registering

**Error:** Service doesn't appear in Eureka dashboard

**Solutions:**
- Verify Eureka Server is running first
- Check service `application.yml` has correct Eureka URL:
  ```yaml
  eureka:
    client:
      service-url:
        defaultZone: http://localhost:8761/eureka/
  ```
- Wait 30-60 seconds for registration
- Check service logs for connection errors
- Verify service port is not conflicting

#### 4. Kafka Connection Failed

**Error:** `Connection refused` or `Bootstrap broker not available`

**Solutions:**
- Verify Kafka is running:
  ```bash
  docker ps  # Should see kafka container
  ```
- Check Kafka port (default: 9092)
- Verify `application.yml` has correct Kafka URL:
  ```yaml
  spring:
    kafka:
      bootstrap-servers: localhost:9092
  ```
- If Kafka is not needed, services will still work (some features disabled)

#### 5. Frontend Cannot Connect to Backend

**Error:** `Network Error` or `CORS error`

**Solutions:**
- Verify API Gateway is running on port 8080
- Check `vite.config.js` proxy configuration
- Verify CORS is enabled in backend
- Check browser console for specific error
- Try accessing API directly: http://localhost:8080/api/health

#### 6. Maven Build Fails

**Error:** `Could not resolve dependencies`

**Solutions:**
- Update Maven:
  ```bash
  mvn -version
  ```
- Clean Maven cache:
  ```bash
  mvn clean
  rm -rf ~/.m2/repository  # Linux/Mac
  # Or delete C:\Users\<user>\.m2\repository on Windows
  ```
- Build with offline mode disabled:
  ```bash
  mvn clean install -o false
  ```

#### 7. Node/npm Issues

**Error:** `npm install` fails or package errors

**Solutions:**
- Clear npm cache:
  ```bash
  npm cache clean --force
  ```
- Delete `node_modules` and reinstall:
  ```bash
  rm -rf node_modules package-lock.json
  npm install
  ```
- Update Node.js to latest LTS version
- Use `npm install --legacy-peer-deps` if peer dependency issues

#### 8. JWT Token Issues

**Error:** `401 Unauthorized` or token validation fails

**Solutions:**
- Verify JWT secret matches in all services
- Check token expiration time
- Ensure token is included in Authorization header:
  ```
  Authorization: Bearer <token>
  ```
- Try refreshing token or logging in again

### Service-Specific Issues

#### Eureka Server
- **Port 8761 in use:** Change port or stop conflicting service
- **Dashboard not accessible:** Check security configuration

#### API Gateway
- **Routes not working:** Verify services are registered in Eureka
- **CORS errors:** Check CORS configuration in gateway

#### Database Services
- **Schema not created:** Check Hibernate `ddl-auto` setting
- **Migration errors:** Review Flyway migration files

### Getting Help

1. **Check Logs**
   - Each service outputs logs to console
   - Look for ERROR or WARN messages
   - Check stack traces for root cause

2. **Verify Configuration**
   - Double-check all `application.yml` files
   - Ensure ports don't conflict
   - Verify database credentials

3. **Test Individual Components**
   - Test MySQL connection separately
   - Test Kafka connection separately
   - Test each service independently

4. **Check Documentation**
   - Review service-specific README files
   - Check API documentation (Swagger)

---

## Additional Resources

### Useful Commands

```bash
# Check all running Java processes
jps -l

# Check port usage
netstat -ano | findstr :8080  # Windows
lsof -i :8080                # Linux/Mac

# View MySQL databases
mysql -u root -p -e "SHOW DATABASES;"

# Check Kafka topics
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092

# Maven commands
mvn clean install -DskipTests          # Build without tests
mvn spring-boot:run                    # Run Spring Boot app
mvn dependency:tree                    # View dependency tree

# Frontend commands
npm run dev                            # Start dev server
npm run build                          # Build for production
npm run preview                        # Preview production build
```

### Environment Variables

You can use environment variables to override configuration:

```bash
# Windows
set SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/crm_db
set SPRING_DATASOURCE_USERNAME=root
set SPRING_DATASOURCE_PASSWORD=yourpassword

# Linux/Mac
export SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/crm_db
export SPRING_DATASOURCE_USERNAME=root
export SPRING_DATASOURCE_PASSWORD=yourpassword
```

### Performance Tips

1. **Increase JVM Memory** (for large services)
   ```bash
   export MAVEN_OPTS="-Xmx2048m -Xms1024m"
   ```

2. **Use Maven Wrapper** (if available)
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Skip Tests During Development**
   ```bash
   mvn clean install -DskipTests
   ```

---

## Next Steps

After successfully running the system:

1. **Test API Endpoints**
   - Use Postman collection: `CRM_API_Collection.postman_collection.json`
   - Import into Postman and test all endpoints

2. **Explore Frontend**
   - Login with test credentials
   - Navigate through different dashboards
   - Test CRUD operations

3. **Configure Email** (for notifications)
   - Update SMTP settings in `application.yml`
   - Use Gmail App Password for Gmail

4. **Set Up WhatsApp Integration** (optional)
   - Configure WhatsApp Business API
   - Update WhatsApp service configuration

5. **Review Documentation**
   - Check service-specific README files
   - Review API documentation

---

## Support

For issues or questions:
1. Check service logs for error messages
2. Review this troubleshooting section
3. Check individual service README files
4. Verify all prerequisites are installed correctly

---

**Last Updated:** January 2025
**Version:** 1.0
