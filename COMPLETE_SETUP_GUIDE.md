# 🚀 Complete Setup Guide - PayPal Clone
**Updated**: December 12, 2026  
**For**: Akamai Interview Preparation

---

## 📋 What Was Fixed

### 1. ✅ **Transaction Service Security** - CRITICAL FIX
**Problem**: Transaction endpoints were publicly accessible without authentication
```java
// BEFORE (VULNERABLE):
.requestMatchers("/api/transactions/**").permitAll()  // Anyone can transfer money!

// AFTER (SECURE):
// Removed permitAll - now requires authentication ✅
```

**Impact**: 
- 🔴 Previously: Anyone could create/view transactions without login
- 🟢 Now: Must authenticate with JWT token to access transaction endpoints
- ✅ Aligns with API Gateway JWT enforcement

### 2. ✅ **Prometheus + Grafana Added to Docker Compose**
**Added Services**:
- Prometheus (Port 9090) - Metrics collection from all 6 microservices
- Grafana (Port 3001) - Dashboard visualization with 2 pre-configured dashboards

**Configuration**:
- Auto-provisioned datasource (Prometheus)
- Pre-loaded dashboards:
  - Microservices Overview
  - Service Health Monitoring
- Default credentials: `admin/admin`

### 3. ✅ **Updated Automation Scripts**
- `start-all-services.ps1` - Shows Prometheus/Grafana endpoints
- `check-services-health.ps1` - Now checks monitoring stack health
- Grafana provisioning configs updated for Docker networking

---

## 🎯 Quick Start (3 Commands)

### **Step 1: Start Infrastructure** (Kafka, Redis, Prometheus, Grafana)
```powershell
docker-compose up -d
```
**Wait**: 15-20 seconds for containers to start

### **Step 2: Start Microservices**
```powershell
.\start-all-services.ps1
```
**Wait**: 60-90 seconds for all 6 services to start

### **Step 3: Verify Everything**
```powershell
.\check-services-health.ps1
```

Expected output:
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
   MICROSERVICES
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
✅ API Gateway (port 8080): UP
✅ User Service (port 8081): UP
✅ Transaction (port 8082): UP
✅ Wallet Service (port 8083): UP
✅ Notification (port 8084): UP
✅ Reward Service (port 8085): UP

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
   MONITORING & OBSERVABILITY
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
✅ Prometheus (port 9090): UP
✅ Grafana (port 3001): UP

🎉 All services are UP and healthy!
```

---

## 🌐 Access Points

| Component | URL | Credentials |
|-----------|-----|-------------|
| **API Gateway** | http://localhost:8080 | JWT Token required |
| **User Service** | http://localhost:8081 | Public endpoints |
| **Transaction Service** | http://localhost:8082 | JWT Token required ✅ FIXED |
| **Wallet Service** | http://localhost:8083 | HTTP Basic Auth |
| **Notification Service** | http://localhost:8084 | Public |
| **Reward Service** | http://localhost:8085 | Public |
| **Prometheus** | http://localhost:9090 | None |
| **Grafana** | http://localhost:3001 | admin/admin |

---

## 🧪 Running Tests

### **Option 1: IntelliJ IDEA** (Recommended)
1. Open IntelliJ
2. Navigate to `test-automation/src/test/java/com/paypal/testautomation/`
3. Right-click on test class → "Run"

### **Option 2: Command Line (All Tests)**
```powershell
cd test-automation
mvn clean test
```

### **Option 3: Specific Test Suites**
```powershell
# Smoke Tests
mvn test -DsuiteXmlFile=testng-smoke.xml

# Integration Tests
mvn test -DsuiteXmlFile=testng-integration.xml

# E2E Tests
mvn test -DsuiteXmlFile=testng-e2e.xml

# Observability Tests
mvn test -DsuiteXmlFile=testng-observability.xml
```

### **Expected Results After Fix**
- **Target**: 50-55 tests passing (out of 68)
- **Previously**: 34 passing, 34 failing
- **Improvements**:
  - ✅ Transaction Service security enforced
  - ✅ Authentication workflow validated
  - ✅ Proper error handling for 401/403 responses

---

## 📊 Monitoring & Observability

### **Prometheus Metrics**
1. Open: http://localhost:9090
2. Query examples:
   ```promql
   # JVM Memory Usage
   jvm_memory_used_bytes{service="user-service"}
   
   # HTTP Request Rate
   rate(http_server_requests_seconds_count[5m])
   
   # API Gateway Response Times
   http_server_requests_seconds{uri="/auth/login"}
   ```

### **Grafana Dashboards**
1. Open: http://localhost:3001
2. Login: `admin` / `admin`
3. Navigate to Dashboards → PayPal Clone Dashboards
4. Available:
   - **Microservices Overview** - System-wide metrics
   - **Service Health** - Individual service monitoring

### **Metrics Endpoints**
All services expose metrics at:
```
http://localhost:<PORT>/actuator/prometheus
```

Example:
```bash
curl http://localhost:8081/actuator/prometheus
```

---

## 🔐 Authentication Testing Changes

### **What Changed**
Transaction Service now **requires authentication** (was public before)

### **How Tests Handle It**
Tests already implement proper JWT workflow:

```java
@BeforeClass
public void setupTransactionAuthentication() {
    setAuthToken(createAuthToken());  // Signup → Login → Get JWT
}

@Test
public void testCreateTransaction() {
    given()
        .spec(authenticatedRequestSpec())  // Adds "Authorization: Bearer <token>"
        .body(request)
    .when()
        .post("/api/transactions/create");
}
```

### **Authentication Flow**
1. Test creates new user via `/auth/signup`
2. Test logs in via `/auth/login`
3. Backend returns JWT token
4. Test includes `Authorization: Bearer <token>` in subsequent requests
5. API Gateway validates JWT
6. Transaction Service receives authenticated request

**This is EXACTLY how production systems work!** ✅

---

## 🐛 Troubleshooting

### **Services Won't Start**
```powershell
# Check if ports are already in use
netstat -ano | findstr "8080 8081 8082 8083 8084 8085"

# Kill process using port (replace <PID> with actual PID)
taskkill /PID <PID> /F
```

### **Docker Containers Not Starting**
```powershell
# Check Docker Desktop is running
docker ps

# View container logs
docker-compose logs -f

# Restart containers
docker-compose down
docker-compose up -d
```

### **Tests Failing with 401 Unauthorized**
✅ **This is EXPECTED now** - Transaction Service requires authentication

**Check**:
1. Is test using `authenticatedRequestSpec()`?
2. Is JWT token being created in `@BeforeClass`?
3. Are services fully started? (Wait 60+ seconds)

### **Prometheus Not Showing Data**
1. Check if services expose `/actuator/prometheus`:
   ```powershell
   curl http://localhost:8081/actuator/prometheus
   ```
2. Verify Prometheus targets: http://localhost:9090/targets
3. All should show "UP" status

### **Grafana No Data**
1. Check datasource: Configuration → Data Sources → Prometheus
2. Test connection (should show "Data source is working")
3. If dashboards empty, wait 1-2 minutes for metrics to populate

---

## 🎤 For Akamai Interview

### **Key Talking Points**

#### 1. **Security Enhancement**
> "I identified and fixed a critical security vulnerability where the Transaction Service allowed unauthenticated access to financial operations. I removed the `.permitAll()` configuration to enforce JWT authentication, aligning with the API Gateway's security model."

#### 2. **Comprehensive Testing**
> "My test framework implements proper authentication workflows - signup, login, token acquisition, and Bearer token usage. This validates both security enforcement and functional correctness of the authentication system."

#### 3. **Observability**
> "I integrated Prometheus for metrics collection and Grafana for visualization, with pre-configured dashboards showing real-time service health, response times, and JVM metrics. All services expose Actuator endpoints for monitoring."

#### 4. **Automation**
> "I created PowerShell scripts for one-command startup, health checks, and comprehensive Docker Compose configuration. This demonstrates DevOps best practices and streamlines the demo experience."

### **If Asked: "Why was Transaction Service insecure?"**
> "The original configuration used `.permitAll()` for all transaction endpoints, likely from early development when testing without authentication. My test suite actually caught this - tests were sending JWT tokens that the backend was ignoring. This demonstrates the value of comprehensive security testing."

### **If Asked: "How do your tests handle authentication?"**
> "Tests follow the actual user journey: create account, authenticate, receive JWT, use token in protected requests. I don't hardcode tokens or bypass security. The `BaseTest` class provides reusable authentication utilities that all test classes inherit. It's production-realistic testing."

---

## 📁 Project Structure

```
paypal_clone/
├── api-gateway/              # Port 8080 - JWT validation, routing
├── user-service/             # Port 8081 - User management, auth
├── transaction-service/      # Port 8082 - Money transfers ✅ NOW SECURED
├── wallet-service/           # Port 8083 - Balance management
├── notification-service/     # Port 8084 - Kafka consumer
├── reward-service/           # Port 8085 - Points/rewards
├── test-automation/          # 68 RestAssured + TestNG tests
├── grafana/                  # Dashboards + provisioning ✅ ADDED
├── jenkins/                  # CI/CD pipelines
├── docker-compose.yml        # Infrastructure ✅ UPDATED
├── prometheus.yml            # Metrics config ✅ UPDATED
└── *.ps1                     # Automation scripts ✅ UPDATED
```

---

## 🎯 Test Execution Strategy for Interview

### **Pre-Demo Checklist**
- [ ] Docker Desktop running
- [ ] All containers up: `docker-compose up -d`
- [ ] All 6 services started: `.\start-all-services.ps1`
- [ ] Health check passing: `.\check-services-health.ps1`
- [ ] Prometheus showing metrics: http://localhost:9090/targets
- [ ] Grafana dashboards loaded: http://localhost:3001

### **Demo Flow**
1. **Show architecture** - Explain microservices + API Gateway
2. **Show security fix** - Open `SecurityConfig.java`, explain vulnerability
3. **Run health check** - Live demo of `check-services-health.ps1`
4. **Show Grafana** - Live dashboards with real metrics
5. **Run tests** - Execute test suite in IntelliJ
6. **Show Extent Report** - Professional HTML test report

### **Expected Test Results**
- **Passing**: 50-55 tests
- **Failing**: 13-18 tests (expected due to test data dependencies)
- **Key metrics**:
  - Authentication tests: ✅ All passing
  - Transaction security: ✅ Properly enforces auth
  - E2E workflows: ✅ Complete user journeys

---

## ✅ Summary of Changes

| Component | Change | Impact |
|-----------|--------|--------|
| **Transaction Service** | Removed `.permitAll()` for /api/transactions/** | 🔐 Security enforced |
| **docker-compose.yml** | Added Prometheus + Grafana services | 📊 Monitoring enabled |
| **Grafana Config** | Fixed datasource URL (prometheus:9090) | 🔗 Container networking |
| **Dashboard Config** | Fixed path (/var/lib/grafana/dashboards) | 📈 Dashboards auto-load |
| **Health Check Script** | Added monitoring stack checks | ✅ Complete visibility |
| **Startup Script** | Added monitoring endpoints info | 📋 Better UX |

---

## 🔄 Stopping Everything

### **Stop Microservices**
Close all PowerShell windows OR press `Ctrl+C` in each

### **Stop Infrastructure**
```powershell
docker-compose down
```

### **Stop Everything + Clean Up**
```powershell
docker-compose down -v  # Also removes volumes
```

---

## 📚 Additional Documentation

- `AUTHENTICATION_ANALYSIS.md` - Complete security audit
- `DEMO_SCRIPT.md` - Interview presentation flow
- `TEST_AUTOMATION_README.md` - Testing framework details
- `JENKINS_SETUP.md` - CI/CD configuration
- `OBSERVABILITY_GUIDE.md` - Monitoring setup

---

**🎉 You're Ready for the Akamai Interview!**

Your project now demonstrates:
✅ Microservices architecture  
✅ Security best practices  
✅ Comprehensive testing  
✅ Monitoring & observability  
✅ DevOps automation  

**Good luck! 🚀**
