# PayPal Clone - Health Check Script
# This script checks if all services are up and running

Write-Host "🏥 Checking PayPal Clone Services Health..." -ForegroundColor Cyan
Write-Host ""

$services = @(
    @{ Name = "API Gateway";     Port = 8080; Endpoint = "http://localhost:8080/actuator/health" },
    @{ Name = "User Service";    Port = 8081; Endpoint = "http://localhost:8081/actuator/health" },
    @{ Name = "Transaction";     Port = 8082; Endpoint = "http://localhost:8082/actuator/health" },
    @{ Name = "Wallet Service";  Port = 8083; Endpoint = "http://localhost:8083/actuator/health" },
    @{ Name = "Notification";    Port = 8084; Endpoint = "http://localhost:8084/actuator/health" },
    @{ Name = "Reward Service";  Port = 8085; Endpoint = "http://localhost:8085/actuator/health" }
)

$infrastructure = @(
    @{ Name = "Prometheus";      Port = 9090; Endpoint = "http://localhost:9090/-/healthy" },
    @{ Name = "Grafana";         Port = 3001; Endpoint = "http://localhost:3001/api/health" }
)

$allUp = $true

Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor DarkGray
Write-Host "   MICROSERVICES" -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor DarkGray

foreach ($service in $services) {
    try {
        $response = Invoke-WebRequest -Uri $service.Endpoint -Method Get -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
        
        if ($response.StatusCode -eq 200) {
            Write-Host "✅ $($service.Name) (port $($service.Port)): UP" -ForegroundColor Green
        }
        else {
            Write-Host "⚠️ $($service.Name) (port $($service.Port)): Status $($response.StatusCode)" -ForegroundColor Yellow
            $allUp = $false
        }
    }
    catch {
        Write-Host "❌ $($service.Name) (port $($service.Port)): DOWN" -ForegroundColor Red
        $allUp = $false
    }
}

Write-Host ""
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor DarkGray
Write-Host "   MONITORING & OBSERVABILITY" -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor DarkGray

foreach ($infra in $infrastructure) {
    try {
        $response = Invoke-WebRequest -Uri $infra.Endpoint -Method Get -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
        
        if ($response.StatusCode -eq 200) {
            Write-Host "✅ $($infra.Name) (port $($infra.Port)): UP" -ForegroundColor Green
        }
        else {
            Write-Host "⚠️ $($infra.Name) (port $($infra.Port)): Status $($response.StatusCode)" -ForegroundColor Yellow
        }
    }
    catch {
        Write-Host "❌ $($infra.Name) (port $($infra.Port)): DOWN (run 'docker-compose up -d')" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor DarkGray

if ($allUp) {
    Write-Host "🎉 All services are UP and healthy!" -ForegroundColor Green
    Write-Host ""
    Write-Host "✅ You can now run your tests!" -ForegroundColor Cyan
}
else {
    Write-Host "⚠️ Some services are not running yet" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "💡 Wait a bit longer and run this script again" -ForegroundColor Cyan
    Write-Host "   Services typically take 30-60 seconds to fully start"
}

Write-Host ""
Write-Host "🌐 Access Points:" -ForegroundColor Cyan
Write-Host "   Prometheus: http://localhost:9090" -ForegroundColor Gray
Write-Host "   Grafana:    http://localhost:3001 (admin/admin)" -ForegroundColor Gray
Write-Host ""
