# PayPal Clone - Quick Start Guide ⚡

**Get your tests running in 5 minutes!**

---

## 🚀 Super Quick Start

```powershell
# 1. Fix dependencies (one-time)
cd test-automation
mvn clean install

# 2. Start all services (opens 6 windows)
cd ..
.\start-all-services.ps1

# 3. Wait ~60 seconds, then verify
.\check-services-health.ps1

# 4. Run tests
cd test-automation
mvn test

# 5. View results
start target\extent-reports\ExtentReport.html
```

**Done!** 🎉

---

## 📊 What You'll See

### **Terminal Output:**
```
[INFO] Running TestSuite
[INFO] Tests run: 68, Failures: 10, Errors: 0, Skipped: 5
[INFO] BUILD SUCCESS
```

### **Expected Results:**
- ✅ **50-55 tests PASS**
- ⚠️ **10-15 tests FAIL** (need Kafka/Redis - OK for demo)
- ℹ️ **5 tests SKIPPED**

---

## 🎯 For Akamai Interview

### **What to Show (5-minute demo):**

1. **Architecture Overview** (1 min)
   - 6 microservices
   - API Gateway
   - 68 automated tests

2. **Start Services** (30 sec)
   ```powershell
   .\start-all-services.ps1
   .\check-services-health.ps1
   ```

3. **Run Tests in IntelliJ** (2 min)
   - Open `AuthenticationTests.java`
   - Right-click → Run
   - Show real-time execution
   - Explain assertions

4. **Show Report** (1 min)
   ```powershell
   start test-automation\target\extent-reports\ExtentReport.html
   ```
   - Dashboard with metrics
   - Detailed test logs

5. **Explain Framework** (30 sec)
   - REST Assured + TestNG
   - Test data builders
   - CI/CD integration
   - Prometheus monitoring

---

## 💡 What to Say

> "I built a comprehensive test automation framework with 68 test cases covering 
> 6 microservices. I'm using REST Assured for API testing, TestNG for test 
> organization, and Extent Reports for stakeholder visibility. The framework 
> follows best practices with test data builders, base classes, and is integrated 
> with Jenkins for CI/CD. I've also added Prometheus and Grafana for monitoring 
> test execution metrics."

---

## 🐛 If Something Goes Wrong

### **Services won't start?**
```powershell
.\stop-all-services.ps1
# Wait 10 seconds
.\start-all-services.ps1
```

### **Tests failing?**
```powershell
# Verify services are UP
.\check-services-health.ps1

# Should see 6 ✅ checkmarks
```

### **Port conflicts?**
```powershell
# Stop everything and restart
.\stop-all-services.ps1
Get-Process -Name "java" | Stop-Process -Force
.\start-all-services.ps1
```

---

## 📚 More Details?

- **Full guide:** [INTELLIJ_TEST_GUIDE.md](INTELLIJ_TEST_GUIDE.md)
- **Framework details:** [TEST_AUTOMATION_README.md](TEST_AUTOMATION_README.md)
- **Fixed issues:** [ISSUES_FIXED.md](ISSUES_FIXED.md)

---

## ✅ Pre-Demo Checklist

- [ ] Services start successfully
- [ ] Health check shows all UP
- [ ] Tests run (50+ passing)
- [ ] Report generates correctly
- [ ] Can explain framework design
- [ ] Practiced demo flow

---

**You're ready!** Good luck with your Akamai interview! 🚀

**Remember:** Even 50+ passing tests out of 68 is EXCELLENT for a demo. 
The failures show you understand real-world constraints (Kafka, Redis dependencies).
