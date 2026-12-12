# PayPal Clone - Quick Reference Card

## 🚀 One-Command Startup (Copy & Paste)

### Windows PowerShell

```powershell
# Terminal 1 - Infrastructure
cd d:\Desktop\paypal_clone ; docker-compose up -d

# Terminal 2 - User Service
cd d:\Desktop\paypal_clone\user-service ; mvn spring-boot:run

# Terminal 3 - Wallet Service
cd d:\Desktop\paypal_clone\wallet-service ; mvn spring-boot:run

# Terminal 4 - Transaction Service
cd d:\Desktop\paypal_clone\transaction-service ; mvn spring-boot:run

# Terminal 5 - Notification Service
cd d:\Desktop\paypal_clone\notification-service ; mvn spring-boot:run

# Terminal 6 - Reward Service
cd d:\Desktop\paypal_clone\reward-service ; mvn spring-boot:run

# Terminal 7 - API Gateway
cd d:\Desktop\paypal_clone\api-gateway ; mvn spring-boot:run

# Terminal 8 - Frontend
cd d:\Desktop\paypal_clone\frontend ; npm run dev
```

## 📍 Access Points

| Service | URL | Purpose |
|---------|-----|---------|
| 🌐 **Frontend** | http://localhost:3000 | Main UI |
| 🚪 **API Gateway** | http://localhost:8080 | Backend Entry |
| 👤 **User API** | http://localhost:8081 | Auth Endpoints |

## 🔑 Quick Test

### 1. Create Account
```
Navigate to: http://localhost:3000/signup
Email: test@example.com
Password: Password123!
```

### 2. Login
```
Navigate to: http://localhost:3000/login
Use credentials from step 1
```

### 3. Add Money (API)
```bash
curl -X POST http://localhost:8080/api/v1/wallets/credit \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "amount": 100.00, "description": "Test"}'
```

## 🎨 Frontend Pages

| Route | Page | Features |
|-------|------|----------|
| `/` | Landing | Hero, Features, CTA |
| `/signup` | Signup | Registration, Validation |
| `/login` | Login | Authentication |
| `/dashboard` | Dashboard | Balance, Quick Actions |
| `/send` | Send Money | 3-Step Transfer |
| `/transactions` | History | Filter, Search |
| `/profile` | Settings | Account Management |

## 📡 API Endpoints

### Authentication
```
POST /auth/signup    - Register user
POST /auth/login     - Login user
```

### Users
```
GET  /api/users/{id}     - Get user
GET  /api/users/all      - Get all users
```

### Wallet
```
POST /api/v1/wallets           - Create wallet
GET  /api/v1/wallets/{userId}  - Get wallet
POST /api/v1/wallets/credit    - Add money
POST /api/v1/wallets/debit     - Remove money
```

### Transactions
```
POST /api/transactions/create  - Create transaction
GET  /api/transactions/all     - Get all transactions
```

## 🐛 Quick Troubleshooting

| Issue | Solution |
|-------|----------|
| Port in use | `netstat -ano \| findstr :8080` then `taskkill /PID <PID> /F` |
| Kafka not starting | `docker-compose down && docker-compose up -d` |
| Frontend won't start | `cd frontend && rm -rf node_modules && npm install` |
| CORS error | Services have CORS configured for localhost:3000 |
| 404 on API | Check API Gateway is running on 8080 |

## 🔧 Useful Commands

### Backend
```bash
# Rebuild all services
mvn clean install

# Skip tests
mvn spring-boot:run -DskipTests

# Check service health
curl http://localhost:8080/actuator/health
```

### Frontend
```bash
# Install dependencies
npm install

# Start dev server
npm run dev

# Build for production
npm run build
```

### Docker
```bash
# Start services
docker-compose up -d

# Stop services
docker-compose down

# View logs
docker-compose logs -f kafka
```

## 📊 Service Health Check

```bash
# Check all services
curl http://localhost:8080/actuator/health  # Gateway
curl http://localhost:8081/actuator/health  # User
curl http://localhost:8082/actuator/health  # Transaction
curl http://localhost:8083/actuator/health  # Wallet
curl http://localhost:8084/actuator/health  # Notification
curl http://localhost:8085/actuator/health  # Reward
```

## 🎯 Testing Checklist

### Manual Testing
- [ ] Landing page loads with animations
- [ ] Can create new account
- [ ] Can login with credentials
- [ ] Dashboard shows wallet balance
- [ ] Can send money between users
- [ ] Transaction history displays correctly
- [ ] Can logout successfully

### API Testing (REST Assured)
- [ ] User signup endpoint
- [ ] User login endpoint
- [ ] Wallet operations
- [ ] Transaction creation
- [ ] Get all transactions

### UI Testing (Selenium)
- [ ] Signup flow
- [ ] Login flow
- [ ] Send money flow
- [ ] Transaction history viewing
- [ ] Logout flow

## 💾 Sample Test Data

### User 1
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "Password123!"
}
```

### User 2
```json
{
  "name": "Jane Smith",
  "email": "jane@example.com",
  "password": "Password123!"
}
```

### Transaction
```json
{
  "senderId": 1,
  "receiverId": 2,
  "amount": 50.00,
  "description": "Lunch payment",
  "type": "DEBIT"
}
```

## 🎨 UI Components

### Colors
```css
Purple: #7c3aed
Pink: #db2777
Blue: #0ea5e9
Green: #10b981
Red: #ef4444
```

### Gradients
```css
Primary: from-purple-600 via-pink-600 to-red-600
Success: from-green-500 to-emerald-500
Warning: from-orange-500 to-red-500
Info: from-blue-500 to-cyan-500
```

## 📁 Project Structure

```
paypal_clone/
├── frontend/           # React app
├── user-service/       # Port 8081
├── wallet-service/     # Port 8083
├── transaction-service/# Port 8082
├── notification-service/# Port 8084
├── reward-service/     # Port 8085
├── api-gateway/        # Port 8080
└── docker-compose.yml  # Kafka setup
```

## 🔐 Security Features

- ✅ JWT token authentication
- ✅ Password encryption (BCrypt)
- ✅ CORS enabled for frontend
- ✅ Rate limiting on gateway
- ✅ Protected routes
- ✅ Secure token storage

## ⚡ Performance Tips

1. **Backend**: Use Spring Boot DevTools for hot reload
2. **Frontend**: Vite HMR is enabled by default
3. **Database**: Switch to PostgreSQL for production
4. **Caching**: Redis is configured for rate limiting
5. **Monitoring**: Add Spring Actuator endpoints

## 📝 Environment Variables

### Backend (application.yml)
```yaml
server:
  port: 8081  # Adjust per service
  
spring:
  datasource:
    url: jdbc:h2:mem:paypal
```

### Frontend (.env)
```env
VITE_API_URL=http://localhost:8080
VITE_APP_NAME=PayClone
```

## 🎓 Learning Resources

- **Spring Boot**: https://spring.io/guides
- **React**: https://react.dev
- **Tailwind**: https://tailwindcss.com
- **Framer Motion**: https://www.framer.com/motion
- **Selenium**: https://www.selenium.dev
- **REST Assured**: https://rest-assured.io

## 📞 Support

1. Check logs in each terminal
2. Review documentation files
3. Test endpoints with Postman
4. Check browser console for errors
5. Verify all services are running

---

## 🎉 You're Ready!

1. Start all services
2. Open http://localhost:3000
3. Create account
4. Send money
5. Write tests

**Happy coding! 🚀**
