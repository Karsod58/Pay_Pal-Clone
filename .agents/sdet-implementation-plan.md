# SDET Implementation Plan - PayPal Clone Microservices

## Project Context Summary

**Current State:**
- 6 Spring Boot microservices (3.5.6): user-service (8081), wallet-service (8083), transaction-service (8082), notification-service (8084), reward-service (8085), api-gateway (8080)
- React frontend on port 3000
- Kafka + Zookeeper for events
- Redis for rate limiting in API Gateway
- H2 in-memory databases per service
- Parent POM at root with modules
- Spring Boot 3.5, Java 17, Maven-based build
- JWT authentication in user-service
- Feign clients for inter-service communication
- Only basic @SpringBootTest context load tests exist

**Goal:** Add comprehensive SDET capabilities matching Akamai job requirements without Docker (Windows standalone installations).

---

# Implementation Plan

## Phase 1: Test Automation Framework Module

- [ ] 1. Create test-automation Maven module structure with REST Assured and TestNG framework
      Create new Maven module `test-automation` under root with proper POM dependencies (REST Assured 5.3+, TestNG 7.8+, Extent Reports 5.0+, Jackson, Lombok).
      Files: test-automation/pom.xml, test-automation/src/test/java/com/paypal/testautomation/ (base structure), test-automation/src/test/resources/
      Verify: `mvn clean install -DskipTests` from root builds successfully including test-automation module

- [ ] 2. Add test-automation module to parent POM and create base test infrastructure
      Add `<module>test-automation</module>` to root pom.xml modules section. Create BaseTest.java with RestAssured base URI configuration, TestConfig.java for environment properties, and TestDataBuilder utility classes.
      Files: pom.xml (root), test-automation/src/test/java/com/paypal/testautomation/base/BaseTest.java, test-automation/src/test/java/com/paypal/testautomation/config/TestConfig.java, test-automation/src/test/java/com/paypal/testautomation/utils/TestDataBuilder.java
      Verify: `cd test-automation && mvn test` runs but finds no tests (expected at this stage)

- [ ] 3. Create API test classes for User Service authentication endpoints
      Implement AuthenticationTests.java covering POST /auth/signup (success, duplicate email, validation errors), POST /auth/login (success, wrong password, non-existent user), JWT token validation. Use TestNG annotations, REST Assured Given-When-Then pattern, and proper assertions.
      Files: test-automation/src/test/java/com/paypal/testautomation/api/AuthenticationTests.java, test-automation/src/test/java/com/paypal/testautomation/models/SignupRequest.java, test-automation/src/test/java/com/paypal/testautomation/models/LoginRequest.java, test-automation/src/test/java/com/paypal/testautomation/models/AuthResponse.java
      Verify: Start user-service on 8081, then `cd test-automation && mvn test -Dtest=AuthenticationTests` — all authentication tests pass

- [ ] 4. Create API test classes for User Service user management endpoints
      Implement UserServiceTests.java covering GET /api/users/{id} (valid user, non-existent user), GET /api/users/all, POST /api/users (create user). Include JWT token in headers for protected endpoints.
      Files: test-automation/src/test/java/com/paypal/testautomation/api/UserServiceTests.java, test-automation/src/test/java/com/paypal/testautomation/models/User.java
      Verify: Start user-service on 8081, then `cd test-automation && mvn test -Dtest=UserServiceTests` — all user service tests pass

- [ ] 5. Create API test classes for Wallet Service operations
      Implement WalletServiceTests.java covering POST /api/v1/wallets (create wallet), GET /api/v1/wallets/{userId}, POST /api/v1/wallets/credit (add money), POST /api/v1/wallets/debit (remove money), POST /api/v1/wallets/hold (place hold), POST /api/v1/wallets/capture (capture hold), POST /api/v1/wallets/release/{holdReference} (release hold). Test success cases, insufficient balance, invalid amounts, and edge cases.
      Files: test-automation/src/test/java/com/paypal/testautomation/api/WalletServiceTests.java, test-automation/src/test/java/com/paypal/testautomation/models/WalletRequest.java, test-automation/src/test/java/com/paypal/testautomation/models/WalletResponse.java
      Verify: Start wallet-service on 8083, then `cd test-automation && mvn test -Dtest=WalletServiceTests` — all wallet tests pass

- [ ] 6. Create API test classes for Transaction Service
      Implement TransactionServiceTests.java covering POST /api/transactions/create (success, invalid sender/receiver, insufficient balance), GET /api/transactions/all. Validate transaction state transitions.
      Files: test-automation/src/test/java/com/paypal/testautomation/api/TransactionServiceTests.java, test-automation/src/test/java/com/paypal/testautomation/models/Transaction.java
      Verify: Start transaction-service on 8082, then `cd test-automation && mvn test -Dtest=TransactionServiceTests` — all transaction tests pass

- [ ] 7. Create API test classes for Notification Service and Reward Service
      Implement NotificationServiceTests.java covering POST /api/notify, GET /api/notify/{userId}. Implement RewardServiceTests.java covering GET /api/rewards, GET /api/rewards/user/{userId}.
      Files: test-automation/src/test/java/com/paypal/testautomation/api/NotificationServiceTests.java, test-automation/src/test/java/com/paypal/testautomation/api/RewardServiceTests.java
      Verify: Start notification-service (8084) and reward-service (8085), then `cd test-automation && mvn test -Dtest=NotificationServiceTests,RewardServiceTests` — all tests pass

- [ ] 8. Create API test classes for API Gateway routing and rate limiting
      Implement GatewayTests.java covering route forwarding through gateway (hit services via :8080), JWT validation at gateway level, rate limiting behavior (exceed redis-rate-limiter burst capacity), CORS headers validation.
      Files: test-automation/src/test/java/com/paypal/testautomation/api/GatewayTests.java
      Verify: Start Redis, api-gateway (8080), and all backend services, then `cd test-automation && mvn test -Dtest=GatewayTests` — all gateway tests pass

- [ ] 9. Create integration tests for service-to-service communication
      Implement IntegrationTests.java covering user signup flow (user-service calls wallet-service via Feign), transaction flow (transaction-service calls wallet-service for debit/credit/hold/capture), Kafka event propagation (transaction triggers notification).
      Files: test-automation/src/test/java/com/paypal/testautomation/integration/IntegrationTests.java
      Verify: Start Kafka, all 6 services, then `cd test-automation && mvn test -Dtest=IntegrationTests` — integration tests pass

- [ ] 10. Create end-to-end test flows for complete user journeys
      Implement E2ETests.java covering: (1) Complete user journey: signup → login → check wallet → credit wallet → create transaction → verify debit/credit → check transaction history; (2) Money transfer flow: user1 signup → user2 signup → user1 credit → user1 send to user2 → verify both wallets → verify transaction records.
      Files: test-automation/src/test/java/com/paypal/testautomation/e2e/E2ETests.java
      Verify: Start all services including Kafka and Redis, then `cd test-automation && mvn test -Dtest=E2ETests` — end-to-end tests pass

- [ ] 11. Configure TestNG XML suite files and test reporting
      Create testng.xml suite file organizing tests by categories (smoke, regression, api, integration, e2e). Configure Extent Reports listener for HTML test reports. Configure Maven Surefire plugin to use TestNG suites and generate reports in target/surefire-reports and target/extent-reports.
      Files: test-automation/testng.xml, test-automation/testng-smoke.xml, test-automation/testng-regression.xml, test-automation/src/test/java/com/paypal/testautomation/listeners/ExtentReportListener.java, test-automation/pom.xml (update surefire plugin)
      Verify: `cd test-automation && mvn clean test` runs all tests, generates reports in target/surefire-reports/index.html and target/extent-reports/ExtentReport.html

---

## Phase 2: Observability - Add Actuator and Prometheus Metrics

- [ ] 12. Add Spring Boot Actuator and Micrometer dependencies to all 6 microservice POMs
      Add spring-boot-starter-actuator and micrometer-registry-prometheus dependencies to user-service, wallet-service, transaction-service, notification-service, reward-service, api-gateway POMs.
      Files: user-service/pom.xml, wallet-service/pom.xml, transaction-service/pom.xml, notification-service/pom.xml, reward-service/pom.xml, api-gateway/pom.xml
      Verify: `mvn clean install` from root builds all services successfully with new dependencies

- [ ] 13. Configure Actuator endpoints in application.yml for all 6 microservices
      Add management.endpoints.web.exposure.include=health,info,metrics,prometheus and management.metrics.export.prometheus.enabled=true to application.yml in each service. Expose /actuator/prometheus endpoint.
      Files: user-service/src/main/resources/application.yml, wallet-service/src/main/resources/application.yml, transaction-service/src/main/resources/application.yml, notification-service/src/main/resources/application.yml, reward-service/src/main/resources/application.yml, api-gateway/src/main/resources/application.yml
      Verify: Start each service individually, curl http://localhost:{port}/actuator/prometheus returns metrics in Prometheus format for all 6 services

- [ ] 14. Create Prometheus configuration file to scrape all microservices
      Create prometheus.yml with scrape_configs for all 6 services (user:8081, transaction:8082, wallet:8083, notification:8084, reward:8085, gateway:8080) with /actuator/prometheus metrics path. Set scrape interval to 15s.
      Files: observability/prometheus/prometheus.yml
      Verify: Validate YAML syntax with online validator or yamllint

- [ ] 15. Create Grafana dashboard JSON for JVM metrics
      Create jvm-dashboard.json with panels for: heap memory usage (used/max), non-heap memory, thread count, GC pause time, CPU usage. Use Prometheus data source with PromQL queries like jvm_memory_used_bytes, jvm_threads_live, rate(jvm_gc_pause_seconds_sum).
      Files: observability/grafana/dashboards/jvm-dashboard.json
      Verify: JSON structure is valid and contains dashboard schema with panels array

- [ ] 16. Create Grafana dashboard JSON for HTTP metrics
      Create http-dashboard.json with panels for: requests per second (rate(http_server_requests_seconds_count)), average latency (avg(http_server_requests_seconds_sum / http_server_requests_seconds_count)), error rate by status (http_server_requests_seconds_count{status=~"5.."}), requests by endpoint. Include panels for all 6 services.
      Files: observability/grafana/dashboards/http-dashboard.json
      Verify: JSON structure is valid and contains HTTP metric queries

- [ ] 17. Create Grafana dashboard JSON for business metrics
      Create business-dashboard.json with panels for: total transactions count, wallet operations count (credit/debit), authentication attempts, notification events, reward points issued. Use custom meter metrics registered in service code if available, otherwise use actuator metrics.
      Files: observability/grafana/dashboards/business-dashboard.json
      Verify: JSON structure is valid and contains business metric queries

- [ ] 18. Create Grafana dashboard provisioning configuration
      Create datasource.yml to auto-configure Prometheus datasource pointing to http://localhost:9090. Create dashboard.yml to auto-load dashboard JSON files from dashboards directory.
      Files: observability/grafana/provisioning/datasources/datasource.yml, observability/grafana/provisioning/dashboards/dashboard.yml
      Verify: YAML files are valid and reference correct paths

---

## Phase 3: CI/CD - Jenkins Setup for Windows

- [ ] 19. Create Jenkins installation guide for Windows standalone
      Create JENKINS_SETUP.md with instructions for: (1) Download jenkins.war from jenkins.io, (2) Install Java 17 JDK, (3) Run jenkins.war with java -jar jenkins.war --httpPort=8090, (4) Initial setup wizard steps, (5) Install required plugins (Maven Integration, TestNG Results, HTML Publisher, Pipeline, Git), (6) Configure Maven in Global Tool Configuration, (7) Create JENKINS_HOME directory structure.
      Files: docs/JENKINS_SETUP.md
      Verify: Document is complete with step-by-step numbered instructions and screenshots placeholders

- [ ] 20. Create Jenkinsfile for user-service pipeline
      Create Jenkinsfile with stages: (1) Checkout from Git, (2) Build with mvn clean install -DskipTests, (3) Unit Tests with mvn test, (4) Package with mvn package. Include post actions to publish JUnit test results and archive artifacts.
      Files: user-service/Jenkinsfile
      Verify: Jenkinsfile syntax is valid (use Jenkins pipeline linter or syntax validator)

- [ ] 21. Create Jenkinsfile for wallet-service pipeline
      Create Jenkinsfile with stages: Checkout, Build, Unit Tests, Package. Mirror structure from user-service Jenkinsfile with wallet-service specific paths.
      Files: wallet-service/Jenkinsfile
      Verify: Jenkinsfile syntax is valid

- [ ] 22. Create Jenkinsfile for transaction-service, notification-service, reward-service, api-gateway pipelines
      Create Jenkinsfile for each of the remaining 4 services following the same pattern: Checkout, Build, Unit Tests, Package stages with test result publishing.
      Files: transaction-service/Jenkinsfile, notification-service/Jenkinsfile, reward-service/Jenkinsfile, api-gateway/Jenkinsfile
      Verify: All 4 Jenkinsfiles syntax is valid

- [ ] 23. Create Jenkinsfile for test-automation module
      Create Jenkinsfile with stages: (1) Checkout, (2) Build test-automation module, (3) Start all services (requires pre-running services or Jenkins agent setup), (4) Run API tests with mvn test -Dtest=*Tests, (5) Run integration tests, (6) Run E2E tests, (7) Generate Extent reports. Include post actions to publish TestNG results and HTML reports.
      Files: test-automation/Jenkinsfile
      Verify: Jenkinsfile syntax is valid and includes publishHTML step for Extent reports

- [ ] 24. Create master orchestration Jenkinsfile pipeline
      Create Jenkinsfile.master that orchestrates all service builds in parallel stages, then runs test-automation sequentially. Use parallel directive for 6 service builds, then sequential test execution. Include failure handling and notifications.
      Files: Jenkinsfile (root)
      Verify: Jenkinsfile syntax is valid with proper parallel and sequential stage syntax

- [ ] 25. Create Jenkins pipeline configuration documentation
      Create CI_CD_PIPELINE.md documenting: (1) Pipeline architecture diagram, (2) Each pipeline stage explanation, (3) How to create Jenkins jobs (Multibranch Pipeline or Pipeline from SCM), (4) How to configure webhooks for Git, (5) How to view test results and reports, (6) How to trigger manual builds, (7) Troubleshooting common issues.
      Files: docs/CI_CD_PIPELINE.md
      Verify: Document contains complete pipeline configuration instructions

---

## Phase 4: Advanced Testing Capabilities

- [ ] 26. Add OWASP Dependency Check plugin to parent POM for security testing
      Add org.owasp:dependency-check-maven plugin to parent POM pluginManagement section with configuration to scan all modules, generate HTML report, and set failure threshold. Configure execution in verify phase.
      Files: pom.xml (root)
      Verify: `mvn verify -DskipTests` runs dependency check and generates report in target/dependency-check-report.html

- [ ] 27. Create basic performance test setup with JMeter configuration
      Create performance-tests directory with JMeter .jmx files for: (1) Auth endpoint load test (100 users signup/login), (2) Wallet operations load test (concurrent credit/debit), (3) Transaction creation load test. Include properties files for configuration (host, port, threads, ramp-up). Create run-jmeter.bat Windows batch script.
      Files: performance-tests/auth-load-test.jmx, performance-tests/wallet-load-test.jmx, performance-tests/transaction-load-test.jmx, performance-tests/jmeter.properties, performance-tests/run-jmeter.bat
      Verify: JMX files are valid XML (can open in text editor without errors)

- [ ] 28. Create database integration test utilities
      Create DatabaseTestUtils.java with methods to: (1) Set up H2 test database, (2) Execute SQL scripts, (3) Verify data in tables, (4) Clean up test data. Create sample integration tests that verify JPA entity mappings and repository operations for User, Wallet, Transaction entities.
      Files: test-automation/src/test/java/com/paypal/testautomation/utils/DatabaseTestUtils.java, test-automation/src/test/java/com/paypal/testautomation/integration/DatabaseIntegrationTests.java
      Verify: `cd test-automation && mvn test -Dtest=DatabaseIntegrationTests` passes

- [ ] 29. Create Kafka event testing utilities and tests
      Create KafkaTestUtils.java with embedded Kafka test configuration, producer/consumer test utilities. Create KafkaEventTests.java to verify: (1) Transaction events published to Kafka, (2) Notification service consumes events, (3) Reward service consumes events. Use spring-kafka-test embedded broker.
      Files: test-automation/src/test/java/com/paypal/testautomation/utils/KafkaTestUtils.java, test-automation/src/test/java/com/paypal/testautomation/integration/KafkaEventTests.java, test-automation/pom.xml (add spring-kafka-test dependency)
      Verify: `cd test-automation && mvn test -Dtest=KafkaEventTests` passes

---

## Phase 5: Comprehensive Documentation

- [ ] 30. Create TESTING_FRAMEWORK.md documentation
      Document: (1) Test automation framework architecture, (2) Project structure (api/integration/e2e packages), (3) How to run tests (Maven commands for different suites), (4) How to add new tests (extend BaseTest, use TestDataBuilder), (5) Test naming conventions, (6) Test data management, (7) CI integration, (8) Viewing test reports (Extent Reports location), (9) Best practices.
      Files: docs/TESTING_FRAMEWORK.md
      Verify: Document contains all 9 sections with examples

- [ ] 31. Create OBSERVABILITY_GUIDE.md documentation for Prometheus and Grafana
      Document: (1) Architecture overview (services → Prometheus → Grafana), (2) Prometheus Windows installation (download from prometheus.io, extract, configure prometheus.yml, run prometheus.exe, access http://localhost:9090), (3) Grafana Windows installation (download from grafana.com, extract, run grafana-server.exe, access http://localhost:3001, login admin/admin), (4) Dashboard setup (import JSON files), (5) Dashboard usage guide, (6) Adding custom metrics in code, (7) PromQL query examples, (8) Alerting setup, (9) Troubleshooting.
      Files: docs/OBSERVABILITY_GUIDE.md
      Verify: Document contains complete installation steps with Windows-specific commands

- [ ] 32. Create TEST_COVERAGE_REPORT.md summary
      Document: (1) Current test coverage summary (number of tests per category: API tests, integration tests, E2E tests), (2) Coverage by service (which endpoints are tested), (3) Test scenarios covered, (4) Edge cases tested, (5) Known gaps and future improvements, (6) How to run coverage reports with JaCoCo. Create summary table of all 50+ test cases with test name, category, and what it validates.
      Files: docs/TEST_COVERAGE_REPORT.md
      Verify: Document contains table of all implemented tests (should be 50+)

- [ ] 33. Update root README.md with SDET additions
      Add new sections to root README.md: (1) Testing section with links to TESTING_FRAMEWORK.md, (2) Observability section with links to OBSERVABILITY_GUIDE.md, (3) CI/CD section with links to JENKINS_SETUP.md and CI_CD_PIPELINE.md, (4) Quick test commands, (5) Links to Prometheus/Grafana/Jenkins access URLs, (6) Updated architecture diagram showing observability components.
      Files: README.md
      Verify: README.md contains all new sections and links are valid

- [ ] 34. Create QUICK_START_TESTING.md for rapid testing setup
      Create quick start guide with minimal steps to: (1) Start all services, (2) Run smoke tests, (3) View test report, (4) Access dashboards. Include copy-paste commands for Windows PowerShell.
      Files: docs/QUICK_START_TESTING.md
      Verify: Document has numbered steps with actual commands

- [ ] 35. Create AKAMAI_SKILLS_CHECKLIST.md mapping implementation to job requirements
      Create checklist document mapping each Akamai job requirement to implemented features: (1) Automated test frameworks ✓ (REST Assured + TestNG), (2) Functional and non-functional tests ✓ (integration, security, performance), (3) Test cases for microservices ✓ (all 6 services), (4) Java ✓, MySQL → H2 ✓, TestNG ✓, APIs ✓, REST API testing ✓, (5) Jenkins ✓, Git ✓, (6) Linux/Shell → Windows/PowerShell ✓. Include evidence (file paths, test counts).
      Files: docs/AKAMAI_SKILLS_CHECKLIST.md
      Verify: Document maps all job requirements to implementation with checkmarks

---

## Digest

### Files to Create

**New Maven Module:**
- test-automation/pom.xml - New module with REST Assured 5.3+, TestNG 7.8+, Extent Reports 5.0+, Jackson, Lombok, spring-kafka-test dependencies
- test-automation/testng.xml, testng-smoke.xml, testng-regression.xml - TestNG suite configurations
- test-automation/src/test/java/com/paypal/testautomation/base/BaseTest.java - Base test class with RestAssured configuration
- test-automation/src/test/java/com/paypal/testautomation/config/TestConfig.java - Environment configuration
- test-automation/src/test/java/com/paypal/testautomation/utils/ - TestDataBuilder.java, DatabaseTestUtils.java, KafkaTestUtils.java
- test-automation/src/test/java/com/paypal/testautomation/models/ - SignupRequest.java, LoginRequest.java, AuthResponse.java, User.java, WalletRequest.java, WalletResponse.java, Transaction.java
- test-automation/src/test/java/com/paypal/testautomation/api/ - AuthenticationTests.java, UserServiceTests.java, WalletServiceTests.java, TransactionServiceTests.java, NotificationServiceTests.java, RewardServiceTests.java, GatewayTests.java (7 test classes)
- test-automation/src/test/java/com/paypal/testautomation/integration/ - IntegrationTests.java, DatabaseIntegrationTests.java, KafkaEventTests.java (3 test classes)
- test-automation/src/test/java/com/paypal/testautomation/e2e/E2ETests.java - End-to-end flow tests
- test-automation/src/test/java/com/paypal/testautomation/listeners/ExtentReportListener.java - Test reporting listener
- test-automation/Jenkinsfile - CI pipeline for test execution

**Modified Files:**
- pom.xml (root) - Add test-automation module, add OWASP dependency-check plugin
- user-service/pom.xml - Add actuator and micrometer-prometheus dependencies
- wallet-service/pom.xml - Add actuator and micrometer-prometheus dependencies
- transaction-service/pom.xml - Add actuator and micrometer-prometheus dependencies
- notification-service/pom.xml - Add actuator and micrometer-prometheus dependencies
- reward-service/pom.xml - Add actuator and micrometer-prometheus dependencies
- api-gateway/pom.xml - Add actuator and micrometer-prometheus dependencies
- user-service/src/main/resources/application.yml - Add actuator endpoints configuration
- wallet-service/src/main/resources/application.yml - Add actuator endpoints configuration
- transaction-service/src/main/resources/application.yml - Add actuator endpoints configuration
- notification-service/src/main/resources/application.yml - Add actuator endpoints configuration
- reward-service/src/main/resources/application.yml - Add actuator endpoints configuration
- api-gateway/src/main/resources/application.yml - Add actuator endpoints configuration
- README.md - Add testing, observability, CI/CD sections

**Observability Files:**
- observability/prometheus/prometheus.yml - Prometheus scrape configuration for all 6 services
- observability/grafana/dashboards/jvm-dashboard.json - JVM metrics dashboard
- observability/grafana/dashboards/http-dashboard.json - HTTP metrics dashboard
- observability/grafana/dashboards/business-dashboard.json - Business metrics dashboard
- observability/grafana/provisioning/datasources/datasource.yml - Auto-configure Prometheus datasource
- observability/grafana/provisioning/dashboards/dashboard.yml - Auto-load dashboards

**Jenkins Files:**
- user-service/Jenkinsfile - CI pipeline for user-service
- wallet-service/Jenkinsfile - CI pipeline for wallet-service
- transaction-service/Jenkinsfile - CI pipeline for transaction-service
- notification-service/Jenkinsfile - CI pipeline for notification-service
- reward-service/Jenkinsfile - CI pipeline for reward-service
- api-gateway/Jenkinsfile - CI pipeline for api-gateway
- Jenkinsfile (root) - Master orchestration pipeline

**Performance Testing:**
- performance-tests/auth-load-test.jmx - JMeter load test for auth endpoints
- performance-tests/wallet-load-test.jmx - JMeter load test for wallet operations
- performance-tests/transaction-load-test.jmx - JMeter load test for transactions
- performance-tests/jmeter.properties - JMeter configuration
- performance-tests/run-jmeter.bat - Windows batch script to run tests

**Documentation:**
- docs/TESTING_FRAMEWORK.md - Test automation framework guide
- docs/JENKINS_SETUP.md - Jenkins installation and configuration for Windows
- docs/CI_CD_PIPELINE.md - Pipeline architecture and usage
- docs/OBSERVABILITY_GUIDE.md - Prometheus and Grafana setup for Windows
- docs/TEST_COVERAGE_REPORT.md - Test coverage summary
- docs/QUICK_START_TESTING.md - Quick start guide
- docs/AKAMAI_SKILLS_CHECKLIST.md - Job requirements mapping

### Existing Tests
- All 6 services have only basic @SpringBootTest context load tests (contextLoads() method)
- No REST API tests exist
- No integration tests exist
- No E2E tests exist

### Build and Test Commands
- **Build all services:** `mvn clean install` from root (d:\Desktop\paypal_clone)
- **Run specific service:** `cd <service-name> && mvn spring-boot:run`
- **Run all tests:** `cd test-automation && mvn clean test`
- **Run smoke tests:** `cd test-automation && mvn test -DsuiteXmlFile=testng-smoke.xml`
- **Run API tests only:** `cd test-automation && mvn test -Dtest=*Tests`
- **Run integration tests:** `cd test-automation && mvn test -Dtest=IntegrationTests,DatabaseIntegrationTests,KafkaEventTests`
- **Run E2E tests:** `cd test-automation && mvn test -Dtest=E2ETests`
- **Security scan:** `mvn verify -DskipTests` (runs OWASP dependency check)

### Services and Ports
- User Service: 8081 (Endpoints: POST /auth/signup, POST /auth/login, GET /api/users/{id}, GET /api/users/all)
- Transaction Service: 8082 (Endpoints: POST /api/transactions/create, GET /api/transactions/all)
- Wallet Service: 8083 (Endpoints: POST /api/v1/wallets, GET /api/v1/wallets/{userId}, POST /api/v1/wallets/credit, POST /api/v1/wallets/debit, POST /api/v1/wallets/hold, POST /api/v1/wallets/capture, POST /api/v1/wallets/release/{holdReference})
- Notification Service: 8084 (Endpoints: POST /api/notify, GET /api/notify/{userId})
- Reward Service: 8085 (Endpoints: GET /api/rewards, GET /api/rewards/user/{userId})
- API Gateway: 8080 (Routes all above services, rate limiting enabled)
- Kafka: 9092
- Zookeeper: 2181
- Redis: 6379
- Prometheus: 9090 (to be installed)
- Grafana: 3001 (to be installed)
- Jenkins: 8090 (to be installed)

### Dependencies Verified
- Spring Boot: 3.5.6 (services), 3.5.0 (gateway)
- Java: 17
- Spring Cloud: 2025.0.0
- JWT: jjwt 0.11.5
- Kafka: spring-kafka
- Redis: spring-boot-starter-data-redis-reactive (gateway)
- H2: in-memory database
- Lombok: annotation processing
- Security: spring-boot-starter-security

### Test Coverage Target
- 50+ comprehensive test cases covering:
  - 15+ API tests for individual service endpoints
  - 10+ integration tests for service-to-service communication
  - 5+ E2E tests for complete user journeys
  - 10+ gateway tests for routing and rate limiting
  - 5+ database integration tests
  - 5+ Kafka event tests
  - Edge cases, validation errors, security tests

### Verification Steps
Each phase includes verification steps. Final end-to-end verification:
1. Start Kafka/Zookeeper: `docker-compose up -d` (or standalone if Docker removed)
2. Start Redis: `redis-server` (Windows standalone)
3. Start all 6 services: 6 PowerShell terminals with `mvn spring-boot:run`
4. Run tests: `cd test-automation && mvn clean test`
5. View reports: Open target/extent-reports/ExtentReport.html in browser
6. Start Prometheus: `prometheus.exe --config.file=prometheus.yml` from observability/prometheus/
7. Start Grafana: `grafana-server.exe` from Grafana installation
8. Access Grafana: http://localhost:3001, verify dashboards load
9. Start Jenkins: `java -jar jenkins.war --httpPort=8090`
10. Configure Jenkins jobs and trigger master pipeline
11. Verify all pipelines succeed and reports are published

### Environment Notes
- Windows OS, PowerShell shell
- NO Docker usage (removed) - use standalone installations
- Ports: Ensure 8080-8085, 9090, 3001, 8090, 6379, 9092 are available
- Maven wrapper: May need to use `mvn` or `./mvnw` based on setup
- Redis: Download from https://github.com/microsoftarchive/redis/releases (Windows port)
- Prometheus: Download from https://prometheus.io/download/ (Windows binary)
- Grafana: Download from https://grafana.com/grafana/download (Windows binary)
- Jenkins: Download jenkins.war from https://jenkins.io/download/

### Success Criteria
1. ✅ test-automation module with 50+ test cases compiles and runs
2. ✅ All API tests pass when services are running
3. ✅ Integration and E2E tests pass with full stack running
4. ✅ Extent Reports generate with beautiful HTML output
5. ✅ All 6 services expose /actuator/prometheus metrics
6. ✅ Prometheus scrapes all 6 services successfully
7. ✅ Grafana displays 3 dashboards with live metrics
8. ✅ Jenkins runs on port 8090 with configured pipelines
9. ✅ Master pipeline builds all services and runs tests
10. ✅ Complete documentation (5 docs) for setup and usage
11. ✅ OWASP dependency check runs and generates report
12. ✅ JMeter performance test files are ready to execute
13. ✅ Project demonstrates all Akamai SDET requirements

---

## Implementation Notes

**Keep Intact:**
- All existing service code (controllers, services, repositories, models)
- All existing POMs (only add dependencies, don't remove)
- All existing application.yml files (only add actuator config)
- Existing docker-compose.yml (user may choose standalone Kafka/Zookeeper later)
- Frontend code (not touched in this plan)
- Existing documentation (README, PROJECT_SUMMARY, QUICK_REFERENCE)

**Conventions:**
- Test class names end with "Tests" (e.g., AuthenticationTests.java)
- Use TestNG @Test annotations, not JUnit
- REST Assured Given-When-Then pattern for API tests
- Lombok @Data, @Builder for test models
- TestDataBuilder for creating test objects
- BaseTest class for common setup
- Extent Reports for beautiful HTML reports
- TestNG XML suites for organizing test execution

**Testing Strategy:**
- API tests: Test each endpoint independently (unit-like for APIs)
- Integration tests: Test service-to-service calls, Kafka events, database operations
- E2E tests: Test complete user journeys across multiple services
- Security tests: OWASP dependency check, authentication/authorization validation
- Performance tests: JMeter load tests (basic setup, not extensive)

**Windows-Specific:**
- Use PowerShell commands in documentation
- Use .bat batch files for scripts (not .sh)
- Use backslashes or forward slashes in paths (PowerShell supports both)
- Standalone installations (no Docker containers)
- Verify port availability before starting services

**Urgency Note:**
This is URGENT for Akamai SDET job application. Implementation should be comprehensive and production-ready to demonstrate:
- Strong test automation skills (REST Assured + TestNG)
- Microservices testing expertise
- CI/CD knowledge (Jenkins)
- Observability skills (Prometheus + Grafana)
- Security testing (OWASP)
- Performance testing awareness (JMeter)
- Professional documentation
- Ready to discuss in interviews

---

## Plan Complete

This plan provides 35 detailed, ordered implementation items covering:
1. **Test Automation** (Items 1-11): Comprehensive REST Assured + TestNG framework with 50+ tests
2. **Observability** (Items 12-18): Actuator + Prometheus + Grafana with 3 dashboards
3. **CI/CD** (Items 19-25): Jenkins pipelines for all services
4. **Advanced Testing** (Items 26-29): Security, performance, database, Kafka tests
5. **Documentation** (Items 30-35): 6 comprehensive documentation files

Each item specifies:
- **What to do** - Clear action with specific details
- **Files to create/modify** - Exact file paths
- **How to verify** - Concrete verification command and expected outcome

Ready for implementation by coding agents following this plan step-by-step.
