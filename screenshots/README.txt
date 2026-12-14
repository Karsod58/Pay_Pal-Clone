📸 Screenshots Directory - Naming Convention
==============================================

Please save your screenshots with these exact filenames for consistency:

REQUIRED SCREENSHOTS (Most Important for Interview):
---------------------------------------------------

1. grafana-dashboard-overview.png
   - Open: http://localhost:3001 (admin/admin)
   - Capture: Main microservices overview dashboard
   - Show: Time-series graphs with actual metrics

2. grafana-service-metrics.png
   - Open: http://localhost:3001
   - Capture: Individual service panels
   - Show: Request rates, response times, JVM metrics

3. prometheus-targets-up.png
   - Open: http://localhost:9090/targets
   - Capture: Targets page showing all 6 services
   - Show: All services in "UP" state (green)

4. test-results-41-passing.png
   - Open: IntelliJ IDEA test runner
   - Capture: Test execution summary
   - Show: 41 passing, 10 failing, 17 skipped (60% pass rate)

5. services-health-check.png
   - Run: .\check-services-health.ps1
   - Capture: PowerShell output
   - Show: All services reporting healthy


OPTIONAL SCREENSHOTS (Good to Have):
------------------------------------

6. api-testing-postman.png
   - Open: Postman or use curl
   - Capture: Successful authenticated API request
   - Show: JWT token in Authorization header + 200 response

7. architecture-diagram.png
   - Create: System architecture diagram (if you have a tool)
   - Or: Screenshot the ASCII diagram from README.md

8. kafka-topics.png
   - Run: docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092
   - Capture: List of Kafka topics

9. grafana-login.png
   - Open: http://localhost:3001
   - Capture: Grafana login screen
   - Show: Professional monitoring interface

10. docker-containers.png
    - Run: docker ps
    - Capture: Running containers
    - Show: Kafka, Zookeeper, Prometheus, Grafana


HOW TO TAKE SCREENSHOTS:
-------------------------
- Windows: Win + Shift + S (Snipping Tool)
- Or: Use Snipping Tool from Start Menu
- Save directly to this directory (d:\Desktop\paypal_clone\screenshots\)
- Use PNG format for best quality
- Include full browser window or terminal for context


TIPS FOR GREAT SCREENSHOTS:
----------------------------
✅ Use full HD resolution (1920x1080 or higher)
✅ Ensure text is readable (don't zoom out too much)
✅ Hide personal information (if any)
✅ Show timestamps to prove recency
✅ Capture actual data (not empty dashboards)
✅ Use light theme if possible (better for printing)


AFTER TAKING SCREENSHOTS:
--------------------------
1. Place all PNG files in this directory
2. Tell Kiro you're done
3. Kiro will commit everything to GitHub
4. Your repository will look AMAZING for the interview! ✨


Current Status: 📂 Directory created, waiting for screenshots
