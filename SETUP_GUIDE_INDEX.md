# Setup Guides Index

This document provides an overview of all available setup and run guides for the CRM system.

## 📚 Available Guides

### 1. **LOCAL_RUN_GUIDE.md** ⭐ (Start Here)
**Complete step-by-step guide for setting up and running the entire system locally.**

- Prerequisites and software requirements
- MySQL setup (installation and Docker options)
- Kafka setup (optional)
- Backend services setup (all 13 microservices)
- Frontend setup (React + Vite)
- Verification steps
- Comprehensive troubleshooting section

**Best for:** First-time setup, detailed instructions

---

### 2. **QUICK_START.md** ⚡
**Fast reference guide for experienced developers.**

- Quick command reference
- Service ports table
- Common issues and quick fixes
- Minimal setup steps

**Best for:** Quick reference, experienced developers

---

### 3. **INFRASTRUCTURE_SETUP.md** 🐳
**Docker-based infrastructure setup guide.**

- Docker Compose setup for MySQL and Kafka
- Container management
- Health checks and monitoring
- Data persistence

**Best for:** Using Docker for infrastructure, consistent environments

---

### 4. **POSTMAN_API_DOCUMENTATION.md** 📡
**Complete API documentation for Postman.**

- Postman collection import instructions
- All API endpoints documented
- Request/response examples
- Authentication flow
- Error handling

**Best for:** API testing, integration development

---

## 🚀 Getting Started Paths

### Path 1: Complete Beginner
1. Read **LOCAL_RUN_GUIDE.md** (full setup)
2. Follow step-by-step instructions
3. Use **QUICK_START.md** for quick reference
4. Test with **POSTMAN_API_DOCUMENTATION.md**

### Path 2: Docker User
1. Read **INFRASTRUCTURE_SETUP.md** (infrastructure)
2. Follow **LOCAL_RUN_GUIDE.md** for services
3. Use **QUICK_START.md** for commands

### Path 3: Quick Setup
1. Use **QUICK_START.md** for commands
2. Refer to **LOCAL_RUN_GUIDE.md** if issues arise
3. Use **POSTMAN_API_DOCUMENTATION.md** for testing

## 📋 Setup Checklist

Use this checklist to track your setup progress:

### Prerequisites
- [ ] Java 17+ installed
- [ ] Maven 3.6+ installed
- [ ] Node.js 18+ installed
- [ ] MySQL 8.0+ installed (or Docker)
- [ ] Git installed

### Infrastructure
- [ ] MySQL running and database created
- [ ] Kafka running (optional)
- [ ] Infrastructure accessible

### Backend Services
- [ ] Eureka Server running (port 8761)
- [ ] Auth Service running (port 8082)
- [ ] API Gateway running (port 8080)
- [ ] Main CRM Service running (port 8081)
- [ ] All microservices running
- [ ] Services registered in Eureka

### Frontend
- [ ] Dependencies installed (`npm install`)
- [ ] Development server running (port 5173)
- [ ] Frontend accessible

### Verification
- [ ] Eureka Dashboard accessible
- [ ] API Gateway health check passes
- [ ] Frontend loads without errors
- [ ] Can login/register via API

## 🔗 Quick Links

### Service URLs
- **Frontend:** http://localhost:5173
- **API Gateway:** http://localhost:8080
- **Eureka Dashboard:** http://localhost:8761 (admin/admin123)
- **Swagger UI:** http://localhost:8080/swagger-ui.html

### Service Ports
| Service | Port |
|---------|------|
| Frontend | 5173 |
| API Gateway | 8080 |
| Eureka | 8761 |
| Main CRM | 8081 |
| Auth | 8082 |
| Lead | 8083 |
| Deal | 8084 |
| Contact | 8085 |
| Ticket | 8086 |
| Task | 8087 |
| Notification | 8088 |
| Report | 8089 |
| AI | 8090 |
| Audit | 8091 |
| WhatsApp | 8092 |

## 📖 Guide Details

### LOCAL_RUN_GUIDE.md
- **Length:** Comprehensive (detailed)
- **Time to Complete:** 30-45 minutes (first time)
- **Covers:** Everything from prerequisites to troubleshooting

### QUICK_START.md
- **Length:** Brief (reference)
- **Time to Complete:** 5-10 minutes
- **Covers:** Essential commands and quick fixes

### INFRASTRUCTURE_SETUP.md
- **Length:** Medium (focused)
- **Time to Complete:** 10-15 minutes
- **Covers:** Docker-based infrastructure setup

### POSTMAN_API_DOCUMENTATION.md
- **Length:** Comprehensive (API reference)
- **Time to Complete:** N/A (reference document)
- **Covers:** All API endpoints and testing

## 🆘 Need Help?

### Common Issues
1. **Port conflicts:** See troubleshooting in LOCAL_RUN_GUIDE.md
2. **MySQL connection:** Check INFRASTRUCTURE_SETUP.md
3. **Service not starting:** Check logs and LOCAL_RUN_GUIDE.md troubleshooting
4. **Frontend issues:** Check QUICK_START.md quick fixes

### Getting Support
1. Check the relevant guide's troubleshooting section
2. Review service logs for error messages
3. Verify all prerequisites are installed
4. Check service-specific README files

## 📝 Additional Resources

### Files Included
- `docker-compose-infrastructure.yml` - Docker Compose for MySQL/Kafka
- `CRM_API_Collection.postman_collection.json` - Postman collection
- `CRM_API_Environment.postman_environment.json` - Postman environment
- `start-all-services.bat` - Windows startup script

### Service-Specific READMEs
- `eureka-server/README.md`
- `gateway/README.md`
- `audit-service/README.md`
- `notification-service/README.md`
- `report-service/README.md`
- `whatsapp-service/README.md`
- And more...

## 🎯 Recommended Reading Order

1. **Start Here:** Read QUICK_START.md for overview
2. **Detailed Setup:** Follow LOCAL_RUN_GUIDE.md step-by-step
3. **Infrastructure:** Use INFRASTRUCTURE_SETUP.md if using Docker
4. **API Testing:** Import Postman collection from POSTMAN_API_DOCUMENTATION.md

## ✨ Tips

- **First Time Setup:** Allow 30-45 minutes
- **Subsequent Starts:** 5-10 minutes
- **Use Docker:** Faster infrastructure setup
- **Check Logs:** Always check service logs for errors
- **Verify Eureka:** Ensure all services register before testing

---

**Last Updated:** January 2025
**Version:** 1.0

For the most up-to-date information, always refer to the individual guide files.

