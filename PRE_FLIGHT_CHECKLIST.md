# Pre-Flight Checklist ✈️

Run through this checklist before starting your PayPal Clone application.

## ✅ Prerequisites

### Software Installed
- [ ] Java 17+ installed (`java -version`)
- [ ] Maven 3.6+ installed (`mvn -version`)
- [ ] Node.js 16+ installed (`node -version`)
- [ ] Docker Desktop installed and **RUNNING**
- [ ] Git installed (optional)

### Ports Available
Check that these ports are free:

```bash
# Windows - Check if ports are in use
netstat -ano | findstr :8080
netstat -ano | findstr :8081
netstat -ano | findstr :8082
netstat -ano | findstr :8083
netstat -ano | findstr :8084
netstat -ano | findstr :8085
netstat -ano | findstr :9092
netstat -ano | findstr :6379
netstat -ano | findstr :3000
```

**Required Free Ports:**
- [ ] 3000 (Frontend)
- [ ] 8080 (API Gateway)
- [ ] 8081 (User Service)
- [ ] 8082 (Transaction Service)
- [ ] 8083 (Wallet Service)
- [ ] 8084 (Notification Service)
- [ ] 8085 (Reward Service)
- [ ] 9092 (Kafka)
- [ ] 6379 (Redis)
- [ ] 2181 (Zookeeper)

## 🔍 Configuration Verification

### Service Port Configuration
- [ ] Wallet service: Port **8083** (NOT 8088)
- [ ] Reward service: Port **8085** (NOT 8089)
- [ ] All other services: Correct ports

### API Gateway Routes
- [ ] Route for `/auth/**` → User Service (8081)
- [ ] Route for `/api/users/**` → User Service (8081)
- [ ] Route for `/api/v1/wallets/**` → Wallet Service (8083)
- [ ] Route for `/api/transactions/**` → Transaction Service (8082)
- [ ] Route for `/api/notifications/**` → Notification Service (8084)
- [ ] Route for `/api/rewards/**` → Reward Service (8085)
- [ ] CORS configured for `http://localhost:3000`

### Feign Client URLs
- [ ] User Service WalletClient: `http://localhost:8083/api/v1/wallets`
- [ ] Transaction Service WalletClient: `http://localhost:8083/api/v1/wallets`

### Docker Compose Services
- [ ] Zookeeper configured
- [ ] Kafka configured
- [ ] Redis configured (**newly added**)

## 🚀 Startup Sequence

### Step 1: Start Infrastructure
```bash
cd d:\Desktop\paypal_clone
docker-compose up -d
```

**Verify Docker containers are running:**
```bash
docker ps
```

You should see 3 containers:
- [ ] `paypal_clone-zookeeper-1`
- [ ] `paypal_clone-kafka-1`
- [ ] `paypal_clone-redis-1`

**Wait 30 seconds for Kafka to fully start!**

### Step 2: Start Backend Services

Open **6 separate terminal windows** and run each command:

#### Terminal 1 - User Service
```bash
cd d:\Desktop\paypal_clone\user-service
mvn spring-boot:run
```
- [ ] Wait for: `Started UserServiceApplication`
- [ ] Health check: `curl http://localhost:8081/actuator/health`

#### Terminal 2 - Wallet Service
```bash
cd d:\Desktop\paypal_clone\wallet-service
mvn spring-boot:run
```
- [ ] Wait for: `Started WalletServiceApplication`
- [ ] Health check: `curl http://localhost:8083/actuator/health`

#### Terminal 3 - Transaction Service
```bash
cd d:\Desktop\paypal_clone\transaction-service
mvn spring-boot:run
```
- [ ] Wait for: `Started TransactionServiceApplication`
- [ ] Health check: `curl http://localhost:8082/actuator/health`

#### Terminal 4 - Notification Service
```bash
cd d:\Desktop\paypal_clone\notification-service
mvn spring-boot:run
```
- [ ] Wait for: `Started NotificationServiceApplication`
- [ ] Health check: `curl http://localhost:8084/actuator/health`

#### Terminal 5 - Reward Service
```bash
cd d:\Desktop\paypal_clone\reward-service
mvn spring-boot:run
```
- [ ] Wait for: `Started RewardServiceApplication`
- [ ] Health check: `curl http://localhost:8085/actuator/health`

#### Terminal 6 - API Gateway (Start LAST!)
```bash
cd d:\Desktop\paypal_clone\api-gateway
mvn spring-boot:run
```
- [ ] Wait for: `Started ApiGatewayApplication`
- [ ] Health check: `curl http://localhost:8080/actuator/health`

### Step 3: Start Frontend

Open **Terminal 7**:
```bash
cd d:\Desktop\paypal_clone\frontend
npm run dev
```
- [ ] Wait for: `Local: http://localhost:3000/`
- [ ] Browser opens automatically OR open manually

## 🧪 Verification Tests

### 1. Access Frontend
- [ ] Open browser: `http://localhost:3000`
- [ ] Landing page loads with animations
- [ ] No console errors

### 2. Test API Gateway
```bash
# All should return {"status":"UP"}
curl http://localhost:8080/actuator/health
```
- [ ] Returns `{"status":"UP"}`

### 3. Test User Service Through Gateway
```bash
curl http://localhost:8080/api/users/all
```
- [ ] Returns `[]` or list of users (no errors)

### 4. Test Signup Flow
- [ ] Navigate to `http://localhost:3000/signup`
- [ ] Fill form: Name, Email, Password
- [ ] Click "Create Account"
- [ ] Success message appears
- [ ] Redirected to login

### 5. Test Login Flow
- [ ] Navigate to `http://localhost:3000/login`
- [ ] Enter credentials from signup
- [ ] Click "Sign In"
- [ ] Redirected to dashboard
- [ ] Dashboard loads with wallet ($0.00 initially)

### 6. Test Wallet Creation (Manual)
```bash
# Create wallet for user 1
curl -X POST http://localhost:8080/api/v1/wallets \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "currency": "INR"}'
```
- [ ] Returns wallet response with balance 0

### 7. Test Adding Money (Manual - API)
```bash
# Add $100 (10000 cents) to user 1's wallet
curl -X POST http://localhost:8080/api/v1/wallets/credit \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "amount": 10000, "currency": "INR"}'
```
- [ ] Returns updated wallet with balance 10000
- [ ] Refresh dashboard - shows $100.00

### 8. Create Second User for Testing Transfers
- [ ] Logout from first account
- [ ] Signup with different email
- [ ] Create wallet for user 2
- [ ] Add money to user 2 if needed

### 9. Test Send Money Flow
- [ ] Login as user 1
- [ ] Click "Send Money"
- [ ] Select user 2 as recipient
- [ ] Enter amount (e.g., $25)
- [ ] Add note (optional)
- [ ] Click "Send Money"
- [ ] Success message appears
- [ ] Balance updated on dashboard

### 10. Test Transaction History
- [ ] Click "View All" transactions
- [ ] Transactions page loads
- [ ] Recent transfer appears
- [ ] Correct amount and type displayed

## ⚠️ Common Issues & Solutions

### Issue: Port Already in Use
```bash
# Find process using port
netstat -ano | findstr :8080

# Kill process (replace PID)
taskkill /PID <PID> /F
```

### Issue: Docker Not Starting
```bash
# Restart Docker Desktop
# Then:
docker-compose down
docker-compose up -d
```

### Issue: Kafka Connection Errors
```bash
# Ensure Kafka is fully started (wait 30-60 seconds)
docker logs paypal_clone-kafka-1

# Should see "Kafka Server started"
```

### Issue: Redis Connection Errors
```bash
# Check Redis is running
docker ps | grep redis

# If not, restart docker-compose
docker-compose restart redis
```

### Issue: CORS Errors in Browser
- Check API Gateway is running
- Check gateway logs for CORS configuration
- Verify frontend is on `http://localhost:3000`

### Issue: Service Won't Start
```bash
# Check for compilation errors
cd <service>
mvn clean install

# If errors, check logs
# Common: Missing dependencies, port conflicts
```

### Issue: Frontend API Errors
- Verify all backend services are running
- Check browser Network tab for failed requests
- Verify API Gateway routes are correct

## 📊 Success Criteria

You've successfully started the application when:

- [ ] All 3 Docker containers running
- [ ] All 6 backend services started without errors
- [ ] Frontend running on port 3000
- [ ] Can access landing page with animations
- [ ] Can register new account
- [ ] Can login with credentials
- [ ] Can view dashboard
- [ ] Can see wallet balance
- [ ] Can send money between users
- [ ] Can view transaction history
- [ ] No errors in any terminal
- [ ] No errors in browser console

## 🎉 Ready to Go!

Once all checks pass:
- ✅ Application is running correctly
- ✅ All services are communicating
- ✅ Frontend is connected to backend
- ✅ Ready for testing and development

## 📝 Next Steps After Verification

1. **Explore the UI** - Try all features
2. **Test API endpoints** - Use Postman/curl
3. **Write Selenium tests** - Automate UI testing
4. **Write API tests** - Use REST Assured
5. **Add features** - Implement new functionality
6. **Deploy** - Containerize and deploy

---

**Need Help?** Check these files:
- `STARTUP_GUIDE.md` - Detailed startup instructions
- `ISSUES_FIXED.md` - Problems that were fixed
- `TESTING_GUIDE.md` - How to write tests
- `QUICK_REFERENCE.md` - Quick commands

---

**Status**: Ready for Launch! 🚀
