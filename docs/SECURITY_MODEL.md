# ENTERPRISE SECURITY MODEL

**Version:** 1.0  
**Target Audience:** Security Team, CTO, DevOps

---

## OVERVIEW

This document describes the comprehensive security model implemented in the CRM system, designed to meet enterprise security standards.

---

## AUTHENTICATION

### JWT Token Authentication

**Token Structure:**
- **Access Token**: Short-lived (1 hour)
- **Refresh Token**: Long-lived (7 days)
- **Claims**: Username, roles, issued at, expiration

**Security Features:**
- **HMAC-SHA256**: Strong signing algorithm
- **Secret Key**: Environment variable (never hardcoded)
- **Token Blacklisting**: Logout support
- **Expiry Validation**: Automatic expiry checking

**Token Lifecycle:**
1. User logs in → Access token + Refresh token issued
2. Access token expires → Use refresh token to get new access token
3. User logs out → Tokens blacklisted
4. Invalid token → 401 Unauthorized

**Configuration:**
```yaml
jwt:
  secret: ${JWT_SECRET}  # Environment variable
  expiration: 3600000  # 1 hour
  refresh-expiration: 604800000  # 7 days
```

### OAuth2 Authentication

**Supported Providers:**
- Google
- GitHub

**Security Features:**
- **State Parameter**: CSRF protection
- **PKCE**: Enhanced security (if supported)
- **Token Validation**: Server-side validation
- **User Linking**: Links OAuth accounts to existing users by email

**Flow:**
1. User clicks "Login with Google/GitHub"
2. Redirected to provider
3. User authorizes
4. Provider redirects back with code
5. System exchanges code for user info
6. JWT token generated and returned

---

## AUTHORIZATION

### Role-Based Access Control (RBAC)

**Roles:**
- **ADMIN**: Full system access
- **SUPER_ADMIN**: Full system access + system configuration
- **SALES**: Own leads, deals, contacts only
- **SUPPORT**: Tickets and tasks only

**Enforcement:**
- **Backend**: All authorization checks in service layer
- **Frontend**: UI restrictions (not security)
- **Database**: Row-level filtering by role

**Code Example:**
```java
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public PageResponse<LeadResponse> listLeads(Pageable pageable) {
    User currentUser = securityService.getCurrentUser();
    if (securityService.isAdmin(currentUser)) {
        // Admin sees all
        return leadRepository.findAll(pageable);
    } else if (securityService.isSales(currentUser)) {
        // Sales sees only own
        return leadRepository.findByOwnerId(currentUser.getId(), pageable);
    } else {
        throw new AccessDeniedException("Support users cannot access leads");
    }
}
```

### HTTP Status Codes

**401 Unauthorized:**
- Invalid or expired JWT token
- Missing authentication
- Authentication failure

**403 Forbidden:**
- Valid authentication but insufficient permissions
- Role-based access denied

**Never 500 for Auth Failures:**
- All auth failures return proper HTTP status codes
- No internal server errors for authentication/authorization

---

## DATA PROTECTION

### PII Masking in Logs

**Masked Fields:**
- Email addresses: `user@example.com` → `us***@example.com`
- Phone numbers: `+1-555-123-4567` → `***-***-****`
- Credit cards: `1234-5678-9012-3456` → `****-****-****-****`
- SSN: `123-45-6789` → `***-**-****`

**Implementation:**
```java
public static String maskPII(String message) {
    // Automatic masking in all log messages
}
```

### Input Validation

**Validation Rules:**
- **Email**: Valid email format
- **Phone**: Valid phone format
- **Length**: Maximum length constraints
- **Required Fields**: Not null validation
- **Type**: Correct data types

**Implementation:**
```java
@NotBlank
@Email
@Size(max = 255)
private String email;
```

### SQL Injection Prevention

**Protection:**
- **JPA/Hibernate**: Parameterized queries
- **No Raw SQL**: All queries use JPA
- **Input Sanitization**: All inputs validated

---

## AUDIT LOGGING

### Logged Events

**Authentication:**
- Login success
- Login failure
- Logout
- Token refresh

**Authorization:**
- Role changes
- Permission changes
- Access denied events

**Data Operations:**
- CREATE operations
- UPDATE operations
- DELETE operations
- Sensitive field changes

**Audit Log Fields:**
- User ID
- Username
- Action
- Entity type
- Entity ID
- Old value (for updates)
- New value
- Timestamp
- IP address
- User agent

**Retention:**
- **Default**: 1 year
- **Configurable**: Via application properties
- **Compliance**: Meets audit requirements

---

## SECURITY HEADERS

### HTTP Security Headers

**Implemented:**
- **CORS**: Configured for allowed origins
- **Content-Type**: Enforced
- **X-Correlation-ID**: Request tracing

**Recommended (Production):**
- **X-Frame-Options**: DENY
- **X-Content-Type-Options**: nosniff
- **X-XSS-Protection**: 1; mode=block
- **Strict-Transport-Security**: max-age=31536000

---

## SECRETS MANAGEMENT

### Environment Variables

**All Secrets via Environment Variables:**
- `JWT_SECRET`: JWT signing key
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `FRONTEND_URL`: Frontend URL for OAuth
- `GOOGLE_CLIENT_ID`: Google OAuth client ID
- `GOOGLE_CLIENT_SECRET`: Google OAuth secret
- `GITHUB_CLIENT_ID`: GitHub OAuth client ID
- `GITHUB_CLIENT_SECRET`: GitHub OAuth secret

**No Hardcoded Secrets:**
- ✅ Verified in code review
- ✅ All secrets use `${VAR_NAME}` syntax
- ✅ Default values only for development

---

## NETWORK SECURITY

### HTTPS (Production)

**Requirements:**
- **TLS 1.2+**: Minimum TLS version
- **Certificate**: Valid SSL certificate
- **Redirect**: HTTP → HTTPS redirect

**Configuration:**
```yaml
server:
  ssl:
    enabled: true
    key-store: classpath:keystore.p12
    key-store-password: ${SSL_KEYSTORE_PASSWORD}
```

### API Gateway Security

**Features:**
- **Rate Limiting**: Prevents abuse
- **Circuit Breakers**: Prevents cascading failures
- **JWT Validation**: All requests validated
- **CORS**: Configured for allowed origins

---

## COMPLIANCE

### GDPR Compliance

**Features:**
- **PII Masking**: Automatic in logs
- **Data Retention**: Configurable
- **Right to Deletion**: User data deletion support
- **Audit Trail**: Complete audit logging

### Audit Requirements

**Met Requirements:**
- ✅ Login events logged
- ✅ Role changes logged
- ✅ Sensitive operations logged
- ✅ Data access logged
- ✅ Retention policy configurable

---

## SECURITY BEST PRACTICES

1. **Defense in Depth**: Multiple security layers
2. **Least Privilege**: Users have minimum required access
3. **Principle of Fail-Safe Defaults**: Deny by default
4. **Complete Mediation**: All access checked
5. **Open Design**: Security through design, not obscurity
6. **Separation of Privilege**: Multiple checks required
7. **Least Common Mechanism**: Shared mechanisms minimized
8. **Psychological Acceptability**: Security doesn't hinder usability

---

## SECURITY MONITORING

### Key Metrics

1. **Failed Login Attempts**: `auth.login.failed`
   - **Alert**: > 10 failed attempts in 5 minutes
   - **Action**: Review for brute force attack

2. **Access Denied Events**: `auth.access.denied`
   - **Alert**: > 50 denied in 5 minutes
   - **Action**: Review for privilege escalation attempt

3. **Token Validation Failures**: `jwt.validation.failed`
   - **Alert**: > 100 failures in 5 minutes
   - **Action**: Review for token tampering

### Security Alerts

**Immediate Actions:**
1. Review audit logs
2. Check for suspicious patterns
3. Block suspicious IPs if needed
4. Escalate to security team

---

## SECURITY TESTING

### Recommended Tests

1. **Penetration Testing**: Annual
2. **Vulnerability Scanning**: Monthly
3. **Code Review**: All security-related changes
4. **Dependency Scanning**: Weekly
5. **Security Audit**: Before production deployment

---

**END OF SECURITY MODEL**

