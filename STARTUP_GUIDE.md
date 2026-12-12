# PayPal Clone - Complete Startup Guide

This guide will help you start the entire PayPal Clone application from scratch.

## 📋 Prerequisites Checklist

Before starting, ensure you have:

- ✅ Java 17 or higher (`java -version`)
- ✅ Maven 3.6+ (`mvn -version`)
- ✅ Node.js 16+ (`node -version`)
- ✅ Docker Desktop installed and running
- ✅ Git (optional, for version control)

## 🚀 Step-by-Step Startup

### Step 1: Start Infrastructure Services

Open a terminal in the project root directory:

```bash
# Start Kafka and Zookeeper
cd d:\Desktop\paypal_clone
docker-compose up -d
```

Wait ~30 seconds for Kafka to fully start. Verify it's running:

```bash
docker ps
```

You should see two containers: `zookeeper` and `kafka`

### Step 2: Start Backend Microservices

You need to start each service in a **separate terminal window**. Follow this order:

#### Terminal 1 - User Service (Port 8081)
```bash
cd d:\Desktop\paypal_clone\user-service
mvn spring-boot:run
```

Wait until you see: `Started UserServiceApplication in X seconds`

#### Terminal 2 - Wallet Service (Port 8083)
```bash
cd d:\Desktop\paypal_clone\wallet-service
mvn spring-boot:run
```

Wait until you see: `Started WalletServiceApplication in X seconds`

#### Terminal 3 - Transaction Service (Port 8082)
```bash
cd d:\Desktop\paypal_clone\transaction-service
mvn spring-boot:run
```

Wait until you see: `Started TransactionServiceApplication in X seconds`

#### Terminal 4 - Notification Service (Port 8084)
```bash
cd d:\Desktop\paypal_clone\notification-service
mvn spring-boot:run
```

Wait until you see: `Started NotificationServiceApplication in X seconds`

#### Terminal 5 - Reward Service (Port 8085)
```bash
cd d:\Desktop\paypal_clone\reward-service
mvn spring-boot:run
```

Wait until you see: `Started RewardServiceApplication in X seconds`

#### Terminal 6 - API Gateway (Port 8080)
```bash
cd d:\Desktop\paypal_clone\api-gateway
mvn spring-boot:run
```

Wait until you see: `Started ApiGatewayApplication in X seconds`

### Step 3: Start Frontend

Open a **new terminal**:

```bash
cd d:\Desktop\paypal_clone\frontend
npm run dev
```

You should see:

```
  VITE v5.x.x  ready in XXX ms

  ➜  Local:   http://localhost:3000/
  ➜  Network: use --host to expose
```

### Step 4: Access the Application

Open your browser and navigate to:

**🌐 http://localhost:3000**

You should see the beautiful PayPal Clone landing page!

## 🎯 Quick Test Flow

### 1. Create an Account
- Click "Sign Up"
- Enter:
  - Name: `John Doe`
  - Email: `john@example.com`
  - Password: `Password123!`
- Click "Create Account"

### 2. Login
- Click "Sign In"
- Enter the credentials you just created
- Click "Sign In"

### 3. View Dashboard
- You'll see your wallet with $0.00 balance
- Explore the beautiful UI with animations

### 4. Create Another User (for testing transfers)
- Logout
- Create another account:
  - Name: `Jane Smith`
  - Email: `jane@example.com`  
  - Password: `Password123!`

### 5. Add Money to Wallet (Using API)

Since there's no "Add Money" implementation yet, use this API call:

```bash
# Add $100 to John's wallet (userId: 1)
curl -X POST http://localhost:8080/api/v1/wallets/credit \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "amount": 100.00,
    "description": "Initial deposit"
  }'
```

### 6. Send Money
- Login as John
- Click "Send Money"
- Select Jane as recipient
- Enter amount: `25.00`
- Add note: "Lunch payment"
- Click "Send Money"

### 7. View Transactions
- Check the dashboard
- Click "View All" transactions
- See your sent payment

## 🔍 Verify Services Are Running

Check each service health:

```bash
# API Gateway
curl http://localhost:8080/actuator/health

# User Service
curl http://localhost:8081/actuator/health

# Transaction Service
curl http://localhost:8082/actuator/health

# Wallet Service  
curl http://localhost:8083/actuator/health

# Notification Service
curl http://localhost:8084/actuator/health

# Reward Service
curl http://localhost:8085/actuator/health
```

All should return: `{"status":"UP"}`

## 🐛 Common Issues & Solutions

### Issue 1: Port Already in Use

**Error**: `Port XXXX is already in use`

**Solution**:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Find and kill the process using that port
```

### Issue 2: Kafka Not Starting

**Error**: `Connection refused` or Kafka errors

**Solution**:
```bash
# Stop and restart Docker containers
docker-compose down
docker-compose up -d

# Wait 30 seconds, then restart backend services
```

### Issue 3: Frontend Can't Connect to Backend

**Error**: `Network Error` or `CORS Error`

**Solution**:
1. Make sure all backend services are running
2. Check API Gateway is running on port 8080
3. Verify CORS is configured (already done in this setup)
4. Clear browser cache and reload

### Issue 4: Database Errors

**Error**: `Table not found` or JPA errors

**Solution**:
All services use H2 in-memory database which auto-creates tables. If you see errors:
1. Stop the service
2. Delete the target folder: `rm -rf target`
3. Rebuild: `mvn clean install`
4. Restart the service

### Issue 5: Maven Build Fails

**Error**: Build errors or dependency issues

**Solution**:
```bash
# Clear Maven cache and rebuild
mvn clean install -U

# If still failing, delete .m2 cache
# Windows: C:\Users\<Username>\.m2\repository
```

### Issue 6: Node Modules Issues

**Error**: npm install fails or React errors

**Solution**:
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm run dev
```

## 📊 Service Ports Reference

| Service | Port | URL |
|---------|------|-----|
| Frontend | 3000 | http://localhost:3000 |
| API Gateway | 8080 | http://localhost:8080 |
| User Service | 8081 | http://localhost:8081 |
| Transaction Service | 8082 | http://localhost:8082 |
| Wallet Service | 8083 | http://localhost:8083 |
| Notification Service | 8084 | http://localhost:8084 |
| Reward Service | 8085 | http://localhost:8085 |
| Kafka | 9092 | localhost:9092 |
| Zookeeper | 2181 | localhost:2181 |

## 🛑 Shutdown Procedure

### Stop Frontend
Press `Ctrl+C` in the frontend terminal

### Stop Backend Services
Press `Ctrl+C` in each backend service terminal (6 terminals)

### Stop Docker Services
```bash
cd d:\Desktop\paypal_clone
docker-compose down
```

## 💡 Pro Tips

1. **Use Terminal Multiplexer**: Use Windows Terminal with multiple tabs for easier management

2. **Auto-Restart Services**: Add Spring Boot DevTools for automatic restart on code changes

3. **Database Persistence**: Switch from H2 to PostgreSQL for production:
   - Update `application.yml` in each service
   - Add PostgreSQL dependency in `pom.xml`

4. **Environment Variables**: Use `.env` files for configuration

5. **Logging**: Check logs in each terminal if something goes wrong

6. **API Documentation**: Visit Swagger UI:
   - User Service: http://localhost:8081/swagger-ui.html

## 🎉 Success!

If you've followed all steps and can:
- ✅ See the landing page
- ✅ Register and login
- ✅ View dashboard with animations
- ✅ Send money between users
- ✅ View transaction history

**Congratulations!** Your PayPal Clone is running successfully! 🚀

## 📝 Next Steps

Now that your application is running, you can:

1. **Explore the UI** - Check out all the beautiful animations
2. **Test API Endpoints** - Use Postman or curl
3. **Write Tests** - Create Selenium and API tests
4. **Add Features** - Implement additional functionality
5. **Deploy** - Containerize with Docker and deploy to cloud

---

Need help? Check the main README.md or create an issue on GitHub!
