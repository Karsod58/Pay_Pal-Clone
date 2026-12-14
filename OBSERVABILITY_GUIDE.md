# Observability Guide - Prometheus & Grafana on Windows

## Overview

This guide explains how to set up Prometheus and Grafana for monitoring PayPal Clone microservices on Windows.

## Verify service health and metrics

The test automation module includes checks for the `/actuator/health` and
`/actuator/prometheus` endpoints on all six services. Start the services and
their dependencies first (including Redis, which the API Gateway health check
requires). Restart `user-service`, `transaction-service`, and `wallet-service`
after rebuilding so the actuator access changes are loaded, then run from the
repository root:

```powershell
.\api-gateway\mvnw.cmd -f pom.xml -pl test-automation test "-Dtestng.suiteXmlFile=testng-observability.xml"
```

The suite requires every health endpoint to report `UP` and every Prometheus
endpoint to return JVM metrics. Prometheus scraping is permitted for these
actuator endpoints; application API authorization is unchanged.

## Architecture

```
Microservices (8080-8085)
    ↓ /actuator/prometheus
Prometheus (9090)
    ↓ metrics storage
Grafana (3001)
    ↓ dashboards
Monitoring & Alerts
```

## Part 1: Prometheus Setup

### Download and Install

1. Download Prometheus for Windows from [Prometheus Downloads](https://prometheus.io/download/)
   - Look for `prometheus-*.windows-amd64.zip`

2. Extract to `C:\prometheus`

3. Verify files:
   ```
   C:\prometheus\
   ├── prometheus.exe
   ├── promtool.exe
   └── prometheus.yml (default config)
   ```

### Configure Prometheus

1. Copy the project's `prometheus.yml` to `C:\prometheus\`:
   ```bash
   copy D:\Desktop\paypal_clone\prometheus.yml C:\prometheus\prometheus.yml
   ```

2. The configuration scrapes all 6 microservices:
   - user-service: `localhost:8081/actuator/prometheus`
   - transaction-service: `localhost:8082/actuator/prometheus`
   - wallet-service: `localhost:8083/actuator/prometheus`
   - notification-service: `localhost:8084/actuator/prometheus`
   - reward-service: `localhost:8085/actuator/prometheus`
   - api-gateway: `localhost:8080/actuator/prometheus`

### Start Prometheus

Option 1: Command Line
```bash
cd C:\prometheus
prometheus.exe --config.file=prometheus.yml
```

Option 2: Create Start Script (`start-prometheus.bat`):
```batch
@echo off
cd C:\prometheus
prometheus.exe --config.file=prometheus.yml
pause
```

### Verify Prometheus

1. Open browser: `http://localhost:9090`
2. Check targets: `http://localhost:9090/targets`
3. All 6 services should show as "UP" (once services are running)

### Test Queries

Try these PromQL queries in Prometheus UI:

1. **Heap Memory Usage**:
   ```
   jvm_memory_used_bytes{area="heap"}
   ```

2. **HTTP Request Rate**:
   ```
   rate(http_server_requests_seconds_count[1m])
   ```

3. **HTTP Average Latency**:
   ```
   rate(http_server_requests_seconds_sum[1m]) / rate(http_server_requests_seconds_count[1m])
   ```

4. **System CPU Usage**:
   ```
   system_cpu_usage
   ```

5. **Service Uptime**:
   ```
   up
   ```

## Part 2: Grafana Setup

### Download and Install

1. Download Grafana for Windows from [Grafana Downloads](https://grafana.com/grafana/download?platform=windows)
   - Look for ZIP file: `grafana-*.windows-amd64.zip`

2. Extract to `C:\grafana`

3. Verify files:
   ```
   C:\grafana\
   ├── bin\
   │   └── grafana-server.exe
   ├── conf\
   │   └── defaults.ini
   └── data\
   ```

### Configure Grafana

1. Edit `C:\grafana\conf\defaults.ini`:
   ```ini
   [server]
   # Change port to 3001 (avoid conflict with React app on 3000)
   http_port = 3001
   ```

2. Copy provisioning configuration:
   ```bash
   mkdir C:\grafana\conf\provisioning\datasources
   mkdir C:\grafana\conf\provisioning\dashboards
   mkdir C:\grafana\dashboards

   copy D:\Desktop\paypal_clone\grafana\provisioning\datasources\prometheus.yml C:\grafana\conf\provisioning\datasources\
   copy D:\Desktop\paypal_clone\grafana\provisioning\dashboards\dashboard.yml C:\grafana\conf\provisioning\dashboards\
   copy D:\Desktop\paypal_clone\grafana\dashboards\*.json C:\grafana\dashboards\
   ```

3. Update `C:\grafana\conf\provisioning\dashboards\dashboard.yml`:
   ```yaml
   options:
     path: C:\grafana\dashboards
   ```

### Start Grafana

Option 1: Command Line
```bash
cd C:\grafana\bin
grafana-server.exe
```

Option 2: Create Start Script (`start-grafana.bat`):
```batch
@echo off
cd C:\grafana\bin
grafana-server.exe
pause
```

### Access Grafana

1. Open browser: `http://localhost:3001`
2. Default credentials:
   - Username: `admin`
   - Password: `admin`
3. You'll be prompted to change password on first login

### Verify Data Source

1. Go to Configuration → Data Sources
2. You should see "Prometheus" configured
3. Click "Test" button - should show "Data source is working"

### View Dashboards

1. Navigate to Dashboards → Browse
2. You should see:
   - **PayPal Clone - Microservices Overview**
   - **PayPal Clone - Service Health**

3. Open "Microservices Overview" to see:
   - JVM Heap Memory Usage
   - JVM Live Threads
   - HTTP Requests Per Second
   - HTTP Average Response Time
   - System CPU Usage
   - Service Health Status

## Metrics Available

### JVM Metrics

- `jvm_memory_used_bytes`: Memory usage by area (heap/non-heap)
- `jvm_memory_max_bytes`: Maximum memory
- `jvm_threads_live_threads`: Active thread count
- `jvm_threads_daemon_threads`: Daemon thread count
- `jvm_gc_pause_seconds`: GC pause duration
- `jvm_classes_loaded_classes`: Loaded class count

### HTTP Metrics

- `http_server_requests_seconds_count`: Request count
- `http_server_requests_seconds_sum`: Total request duration
- `http_server_requests_seconds_max`: Maximum request duration

Dimensions:
- `method`: HTTP method (GET, POST, etc.)
- `uri`: Request URI
- `status`: HTTP status code (200, 400, 500, etc.)
- `application`: Service name

### System Metrics

- `system_cpu_usage`: System-wide CPU usage
- `process_cpu_usage`: Process CPU usage
- `system_load_average_1m`: 1-minute load average

### Business Metrics

Custom metrics can be added using Micrometer in service code:

```java
@Autowired
private MeterRegistry meterRegistry;

// Counter
Counter.builder("transactions.created")
       .tag("service", "transaction-service")
       .register(meterRegistry)
       .increment();

// Gauge
Gauge.builder("wallet.balance", walletService, WalletService::getTotalBalance)
     .register(meterRegistry);

// Timer
Timer.builder("transaction.processing.time")
     .register(meterRegistry)
     .record(() -> processTransaction());
```

## Running as Windows Service

### Prometheus as Service

1. Download NSSM (Non-Sucking Service Manager) from [nssm.cc](https://nssm.cc/download)
2. Extract `nssm.exe` to `C:\prometheus`
3. Run as administrator:
   ```bash
   cd C:\prometheus
   nssm.exe install Prometheus
   ```
4. Configuration:
   - Path: `C:\prometheus\prometheus.exe`
   - Startup directory: `C:\prometheus`
   - Arguments: `--config.file=prometheus.yml`
5. Start service:
   ```bash
   nssm.exe start Prometheus
   ```

### Grafana as Service

1. Run as administrator:
   ```bash
   cd C:\grafana\bin
   nssm.exe install Grafana
   ```
2. Configuration:
   - Path: `C:\grafana\bin\grafana-server.exe`
   - Startup directory: `C:\grafana\bin`
3. Start service:
   ```bash
   nssm.exe start Grafana
   ```

## Creating Custom Dashboards

### 1. Create New Dashboard

1. Click "+" → "Dashboard" → "Add new panel"
2. Select metric from dropdown
3. Configure visualization
4. Click "Apply"

### 2. Example Panel: Transaction Count

```
Query: rate(http_server_requests_seconds_count{uri="/api/transactions/create"}[1m])
Visualization: Time series
Legend: {{application}} - Transactions/sec
```

### 3. Example Panel: Error Rate

```
Query: rate(http_server_requests_seconds_count{status=~"5.."}[1m])
Visualization: Graph
Alert: When > 1
```

## Alerting

### Configure Email Alerts

1. Edit `C:\grafana\conf\defaults.ini`:
   ```ini
   [smtp]
   enabled = true
   host = smtp.gmail.com:587
   user = your-email@gmail.com
   password = your-app-password
   from_address = your-email@gmail.com
   from_name = Grafana
   ```

2. Restart Grafana

### Create Alert Rule

1. Edit panel
2. Go to "Alert" tab
3. Configure:
   - Name: High Error Rate
   - Evaluate every: 1m
   - For: 5m
   - Condition: WHEN last() OF query(A) IS ABOVE 10
4. Add notification channel
5. Save dashboard

## Troubleshooting

### Prometheus Not Scraping Services

1. Check services are running:
   ```bash
   curl http://localhost:8081/actuator/prometheus
   ```

2. Check Prometheus targets:
   - Visit `http://localhost:9090/targets`
   - Look for error messages

3. Verify actuator is exposed in `application.yml`:
   ```yaml
   management:
     endpoints:
       web:
         exposure:
           include: health,info,metrics,prometheus
   ```

### Grafana Can't Connect to Prometheus

1. Test Prometheus is running: `http://localhost:9090`
2. In Grafana Data Source settings, verify URL: `http://localhost:9090`
3. Click "Save & Test"

### Dashboards Not Loading

1. Check provisioning directory path in `dashboard.yml`
2. Verify JSON files are valid
3. Check Grafana logs: `C:\grafana\data\log\grafana.log`

### High Memory Usage

1. Configure retention in Prometheus:
   ```bash
   prometheus.exe --storage.tsdb.retention.time=7d --storage.tsdb.retention.size=10GB
   ```

## Best Practices

1. **Data Retention**: Set appropriate retention period (default 15 days)
2. **Scrape Interval**: 15s is good balance (adjust based on needs)
3. **Dashboard Organization**: Create dashboard folders by service
4. **Alert Thresholds**: Set realistic thresholds based on baseline
5. **Regular Backups**: Backup Grafana dashboards and Prometheus data
6. **Security**: Enable authentication and HTTPS in production
7. **Resource Monitoring**: Monitor Prometheus and Grafana resource usage

## Useful PromQL Examples

```promql
# 95th percentile latency
histogram_quantile(0.95, rate(http_server_requests_seconds_bucket[1m]))

# Error rate percentage
(rate(http_server_requests_seconds_count{status=~"5.."}[1m]) / rate(http_server_requests_seconds_count[1m])) * 100

# Top 5 slowest endpoints
topk(5, rate(http_server_requests_seconds_sum[1m]))

# Memory usage percentage
(jvm_memory_used_bytes{area="heap"} / jvm_memory_max_bytes{area="heap"}) * 100

# Request rate by service
sum by (application) (rate(http_server_requests_seconds_count[1m]))
```

## References

- [Prometheus Documentation](https://prometheus.io/docs/)
- [Grafana Documentation](https://grafana.com/docs/)
- [PromQL Basics](https://prometheus.io/docs/prometheus/latest/querying/basics/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- [Micrometer Documentation](https://micrometer.io/docs)
