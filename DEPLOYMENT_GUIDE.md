# Production Deployment Guide

## 🚀 Quick Start

### 1. Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6+
- Production server (Linux recommended)

### 2. Environment Setup

Create a `.env` file or set environment variables:

```bash
# Database
export DB_HOST=your-database-host
export DB_PORT=3306
export DB_NAME=crm_db
export DB_USERNAME=your-username
export DB_PASSWORD=your-secure-password
export DB_USE_SSL=true

# JWT (CRITICAL - Generate strong secret)
export JWT_SECRET=$(openssl rand -base64 64)

# Frontend URL
export FRONTEND_URL=https://yourdomain.com

# Email
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password

# PhonePe (Get from PhonePe Merchant Dashboard)
export PHONEPE_MERCHANT_ID=your-merchant-id
export PHONEPE_SALT_KEY=your-salt-key
export PHONEPE_WEBHOOK_URL=https://yourdomain.com/api/webhooks/phonepe/payment
```

### 3. Build Application

```bash
mvn clean package -DskipTests
```

### 4. Run Application

```bash
java -jar target/crm-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

### 5. Verify Deployment

```bash
# Health check
curl https://yourdomain.com/actuator/health

# Should return: {"status":"UP"}
```

## 📋 Pre-Deployment Checklist

- [ ] All environment variables set
- [ ] Database created and accessible
- [ ] JWT secret generated (strong, 64+ characters)
- [ ] PhonePe merchant account configured
- [ ] Webhook URL configured in PhonePe dashboard
- [ ] Frontend URL updated in CORS configuration
- [ ] SSL certificate configured (HTTPS)
- [ ] Firewall rules configured
- [ ] Database backup taken
- [ ] Application logs directory created

## 🔒 Security Checklist

- [ ] Strong JWT secret set
- [ ] Database credentials secure
- [ ] HTTPS enabled
- [ ] CORS configured for production domain only
- [ ] Swagger UI disabled in production
- [ ] Actuator endpoints secured
- [ ] Email credentials secure
- [ ] PhonePe credentials secure

## 📊 Monitoring

### Health Endpoints
- `/actuator/health` - Application health
- `/actuator/info` - Application info
- `/actuator/metrics` - Application metrics

### Logs
- Location: `/var/log/crm/application.log`
- Rotation: 100MB max, 30 days retention

## 🐛 Troubleshooting

### Application won't start
1. Check environment variables are set
2. Check database connectivity
3. Check port 8080 is available
4. Check Java version (must be 17+)

### Database connection errors
1. Verify DB_HOST, DB_PORT, DB_NAME
2. Verify DB_USERNAME and DB_PASSWORD
3. Check firewall allows database port
4. Verify SSL settings match database configuration

### Subscription not working
1. Verify PhonePe credentials
2. Check webhook URL is accessible
3. Verify webhook is configured in PhonePe dashboard
4. Check application logs for errors

## 📞 Support

For issues, check:
1. Application logs
2. Database logs
3. Server logs
4. Health endpoint status

---

**Ready for Production!** ✅

