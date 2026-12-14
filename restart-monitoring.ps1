# Restart Monitoring Stack
Write-Host "🔄 Restarting Prometheus + Grafana..." -ForegroundColor Cyan

docker-compose down
docker-compose up -d

Write-Host "✅ Monitoring stack restarted!" -ForegroundColor Green
Write-Host ""
Write-Host "Wait 15-20 seconds, then check:" -ForegroundColor Yellow
Write-Host "  - Prometheus: http://localhost:9090/targets"
Write-Host "  - Grafana: http://localhost:3001"
Write-Host ""
