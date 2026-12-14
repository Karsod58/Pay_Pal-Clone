# PayPal Clone - Full Stack Application

A modern, full-stack digital payment platform inspired by PayPal, built with Spring Boot microservices backend and React frontend.

![PayPal Clone](https://img.shields.io/badge/PayPal-Clone-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-green)
![React](https://img.shields.io/badge/React-18-blue)
![Microservices](https://img.shields.io/badge/Architecture-Microservices-orange)
![Tests](https://img.shields.io/badge/Tests-60%25%20Passing-yellow)
![Monitoring](https://img.shields.io/badge/Monitoring-Prometheus%20%2B%20Grafana-brightgreen)

## 📸 Visual Documentation

**[View System Screenshots & Dashboards →](SCREENSHOTS.md)**

See live Grafana monitoring dashboards, Prometheus metrics, test execution results, and service health status with actual screenshots demonstrating the working system.

## 📚 Documentation

- **[🚀 START HERE - Quick Start Guide](START_HERE_FINAL.md)** - New to the project? Start here!
- **[📸 Visual Documentation & Screenshots](SCREENSHOTS.md)** - See the system in action with dashboard screenshots
- **[📖 Complete Setup Guide](COMPLETE_SETUP_GUIDE.md)** - Comprehensive setup instructions
- **[🔐 Authentication Analysis](AUTHENTICATION_ANALYSIS.md)** - Security implementation details
- **[📊 Monitoring & Observability](OBSERVABILITY_GUIDE.md)** - Prometheus + Grafana setup
- **[🐛 Issues Fixed](ISSUES_FIXED.md)** - Bug fixes and improvements history

## 🌟 Features

### Backend
- **Microservices Architecture** - Scalable and maintainable
- **API Gateway** - Single entry point with rate limiting
- **User Management** - Registration, authentication with JWT
- **Wallet Service** - Balance management, holds, credits, debits
- **Transaction Service** - Money transfer operations
- **Notification Service** - Kafka-based event notifications
- **Reward Service** - Loyalty and cashback system
- **Security** - JWT authentication, Spring Security

### Frontend
- **Modern UI/UX** - Beautiful animations with Framer Motion
- **Responsive Design** - Works on all devices
- **Real-time Updates** - Live balance and transaction updates
- **Smooth Animations** - Engaging user experience
- **Glass Morphism** - Modern design patterns
- **Toast Notifications** - User feedback

## 🏗️ Architecture

### System Overview

```
┌─────────────────────────────────────────────────────┐
│                   Frontend (React)                  │
│              http://localhost:3000                  │
└────────────────────┬────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────┐
│              API Gateway (Port 8080)                │
│         Rate Limiting │ JWT Validation              │
└────────────┬────────────────────┬────────────────────┘
             │                    │
     ┌───────┴────────┐    ┌─────┴──────────┐
     ▼                ▼    ▼                ▼
┌─────────┐    ┌─────────┐ ┌──────────┐ ┌─────────┐
│  User   │    │ Wallet  │ │Transaction│ │Notification│
│ Service │    │ Service │ │  Service │ │ Service │
│  :8081  │    │  :8083  │ │   :8082  │ │  :8084  │
└─────────┘    └─────────┘ └──────────┘ └────┬────┘
                                              │
                                         ┌────▼────┐
                                         │  Kafka  │
                                         │  :9092  │
                                         └─────────┘
```

### Monitoring Stack

- **Prometheus** (Port 9090) - Metrics collection from all services
- **Grafana** (Port 3001) - Real-time dashboards and visualization
- **Spring Boot Actuator** - Health checks and metrics endpoints

**[📊 View Live Dashboard Screenshots](SCREENSHOTS.md)**

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Node.js 16+
- Maven 3.6+
- Docker (for Kafka/Zookeeper)

### 1. Start Infrastructure

```bash
# Start Kafka and Zookeeper
docker-compose up -d
```

### 2. Start Backend Services

```bash
# Start all microservices (from root directory)
mvn clean install

# Start each service in separate terminals:
cd user-service && mvn spring-boot:run
cd wallet-service && mvn spring-boot:run
cd transaction-service && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
cd reward-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

### 3. Start Frontend

```bash
cd frontend
npm install
npm run dev
```

### 4. Access the Application

- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Swagger UI**: http://localhost:8081/swagger-ui.html (User Service)
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3001 (admin/admin)

**💡 Tip:** Use the automated PowerShell scripts in the root directory for easier management:
- `.\start-all-services.ps1` - Start all services at once
- `.\check-services-health.ps1` - Verify all services are running
- `.\restart-monitoring.ps1` - Restart Prometheus + Grafana
- `.\stop-all-services.ps1` - Gracefully stop all services

## 📦 Services

### User Service (Port 8081)
- User registration and authentication
- JWT token generation
- Profile management
- **Endpoints:**
  - `POST /auth/signup` - Register new user
  - `POST /auth/login` - Login user
  - `GET /api/users/{id}` - Get user details
  - `GET /api/users/all` - Get all users

### Wallet Service (Port 8083)
- Wallet creation and management
- Credit/Debit operations
- Hold and capture funds
- **Endpoints:**
  - `POST /api/v1/wallets` - Create wallet
  - `GET /api/v1/wallets/{userId}` - Get wallet
  - `POST /api/v1/wallets/credit` - Credit wallet
  - `POST /api/v1/wallets/debit` - Debit wallet
  - `POST /api/v1/wallets/hold` - Place hold
  - `POST /api/v1/wallets/capture` - Capture hold

### Transaction Service (Port 8082)
- Transaction processing
- Transaction history
- **Endpoints:**
  - `POST /api/transactions/create` - Create transaction
  - `GET /api/transactions/all` - Get all transactions

### Notification Service (Port 8084)
- Kafka consumer for events
- Email/SMS notifications
- Notification history
- **Endpoints:**
  - `GET /api/notifications/{userId}` - Get user notifications

### Reward Service (Port 8085)
- Cashback and rewards
- Loyalty points
- **Endpoints:**
  - `GET /api/rewards/**` - Reward endpoints

### API Gateway (Port 8080)
- Single entry point
- Rate limiting (Redis-based)
- JWT validation
- Request routing

## 🎨 Frontend Pages

1. **Landing Page** - Beautiful hero section with animations
2. **Login** - User authentication
3. **Signup** - New user registration with validation
4. **Dashboard** - Wallet overview, quick actions, recent transactions
5. **Send Money** - Multi-step money transfer flow
6. **Transactions** - Complete transaction history with filters
7. **Profile** - User settings and preferences

## 🔐 Security

- **JWT Authentication** - Secure token-based auth
- **Password Encryption** - BCrypt hashing
- **CORS Configuration** - Secure cross-origin requests
- **Rate Limiting** - DDoS protection
- **Spring Security** - Role-based access control

## 🧪 Testing

Once the frontend and backend are ready, you can write:

### API Tests (REST Assured)
```java
// Example test structure
@Test
public void testUserRegistration() {
    given()
        .contentType(ContentType.JSON)
        .body(signupRequest)
    .when()
        .post("/auth/signup")
    .then()
        .statusCode(200);
}
```

### Selenium Tests
```java
// Example test structure
@Test
public void testLoginFlow() {
    driver.get("http://localhost:3000/login");
    driver.findElement(By.name("email")).sendKeys("test@example.com");
    driver.findElement(By.name("password")).sendKeys("password123");
    driver.findElement(By.tagName("button")).click();
    // Assert dashboard loaded
}
```

## 📊 Database Schema

Each service uses H2 in-memory database (configurable to PostgreSQL/MySQL):

- **User Service**: users table
- **Wallet Service**: wallets, holds tables
- **Transaction Service**: transactions table
- **Notification Service**: notifications table

## 🐛 Troubleshooting

### Backend Issues
```bash
# Check if services are running
curl http://localhost:8080/actuator/health

# Check Kafka
docker ps | grep kafka
```

### Frontend Issues
```bash
# Clear cache and reinstall
rm -rf node_modules package-lock.json
npm install

# Check proxy configuration
cat vite.config.js
```

### CORS Issues
Make sure all backend services have CORS enabled for `http://localhost:3000`

## 🔧 Configuration

### Backend
Each service has `application.yml` for configuration:
- Server port
- Database settings
- Kafka configuration
- Security settings

### Frontend
- `vite.config.js` - Dev server and proxy settings
- `tailwind.config.js` - Design system
- `src/utils/api.js` - API endpoints

## 📈 Future Enhancements

- [ ] Multi-currency support
- [ ] Recurring payments
- [ ] Mobile app (React Native)
- [ ] Payment links
- [ ] Invoice generation
- [ ] Fraud detection with ML
- [ ] GraphQL API
- [ ] WebSocket for real-time updates
- [ ] Admin dashboard
- [ ] Advanced reporting

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📝 License

MIT License - feel free to use this project for learning and development.

## 👨‍💻 Tech Stack

### Backend
- Spring Boot 3.5
- Spring Security
- Spring Data JPA
- Spring Cloud Gateway
- Kafka
- Redis
- H2/PostgreSQL
- JWT
- Swagger/OpenAPI

### Frontend
- React 18
- Vite
- Tailwind CSS
- Framer Motion
- Zustand
- React Router
- Axios
- Lucide Icons

## 📞 Support

For issues and questions:
- Create an issue on GitHub
- Check existing documentation
- Review service logs

---

Built with ❤️ for learning microservices and modern web development
