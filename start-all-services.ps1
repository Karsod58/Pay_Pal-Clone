# PayPal Clone - Start All Services Script
# This script starts all 6 microservices in separate PowerShell windows

Write-Host "🚀 Starting PayPal Clone Microservices..." -ForegroundColor Cyan
Write-Host ""

$services = @(
    @{
        Name = "User Service"
        Path = "user-service"
        Port = 8081
        Color = "Green"
    },
    @{
        Name = "Transaction Service"
        Path = "transaction-service"
        Port = 8082
        Color = "Yellow"
    },
    @{
        Name = "Wallet Service"
        Path = "wallet-service"
        Port = 8083
        Color = "Magenta"
    },
    @{
        Name = "Notification Service"
        Path = "notification-service"
        Port = 8084
        Color = "Blue"
    },
    @{
        Name = "Reward Service"
        Path = "reward-service"
        Port = 8085
        Color = "Red"
    },
    @{
        Name = "API Gateway"
        Path = "api-gateway"
        Port = 8080
        Color = "Cyan"
    }
)

$rootPath = "D:\Desktop\paypal_clone"

foreach ($service in $services) {
    $servicePath = Join-Path $rootPath $service.Path
    
    Write-Host "Starting $($service.Name) on port $($service.Port)..." -ForegroundColor $service.Color
    
    # Start each service in a new PowerShell window
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$servicePath'; Write-Host '🚀 Starting $($service.Name)...' -ForegroundColor $($service.Color); mvn spring-boot:run"
    
    # Wait 5 seconds between each service to avoid overloading
    Start-Sleep -Seconds 5
}

Write-Host ""
Write-Host "✅ All services are starting up..." -ForegroundColor Green
Write-Host ""
Write-Host "⏳ Wait ~30-60 seconds for all services to fully start" -ForegroundColor Yellow
Write-Host ""
Write-Host "📊 Check each window for 'Started *Application in X seconds' message" -ForegroundColor Cyan
Write-Host ""
Write-Host "🧪 Once all services are UP, run your tests in IntelliJ!" -ForegroundColor Green
Write-Host ""
Write-Host "To stop all services:" -ForegroundColor Red
Write-Host "  - Close each PowerShell window, OR"
Write-Host "  - Press Ctrl+C in each window"
Write-Host ""
Write-Host "🌐 Service Endpoints:" -ForegroundColor Cyan
Write-Host "  - API Gateway:     http://localhost:8080"
Write-Host "  - User Service:    http://localhost:8081"
Write-Host "  - Transaction:     http://localhost:8082"
Write-Host "  - Wallet Service:  http://localhost:8083"
Write-Host "  - Notification:    http://localhost:8084"
Write-Host "  - Reward Service:  http://localhost:8085"
Write-Host ""
Write-Host "📊 Monitoring Stack:" -ForegroundColor Cyan
Write-Host "  - Prometheus:      http://localhost:9090"
Write-Host "  - Grafana:         http://localhost:3001 (admin/admin)"
Write-Host ""
Write-Host "💡 To start Kafka, Redis, Prometheus & Grafana:" -ForegroundColor Yellow
Write-Host "   docker-compose up -d"
Write-Host ""
