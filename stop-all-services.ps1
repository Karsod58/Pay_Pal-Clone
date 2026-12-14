# PayPal Clone - Stop All Services Script
# This script stops all running Spring Boot services

Write-Host "🛑 Stopping PayPal Clone Microservices..." -ForegroundColor Red
Write-Host ""

# Find and kill all Java processes running Spring Boot
$javaProcesses = Get-Process -Name "java" -ErrorAction SilentlyContinue | Where-Object {
    $_.MainWindowTitle -match "mvn spring-boot:run" -or
    $_.CommandLine -match "spring-boot" -or
    $_.CommandLine -match "paypal"
}

if ($javaProcesses) {
    Write-Host "Found $($javaProcesses.Count) service(s) running..." -ForegroundColor Yellow
    
    foreach ($process in $javaProcesses) {
        try {
            Write-Host "Stopping process ID: $($process.Id)..." -ForegroundColor Yellow
            Stop-Process -Id $process.Id -Force
            Write-Host "  ✅ Stopped successfully" -ForegroundColor Green
        }
        catch {
            Write-Host "  ⚠️ Could not stop process $($process.Id): $_" -ForegroundColor Red
        }
    }
    
    Write-Host ""
    Write-Host "✅ All services stopped!" -ForegroundColor Green
}
else {
    Write-Host "ℹ️ No running services found." -ForegroundColor Cyan
}

Write-Host ""
Write-Host "💡 Tip: You can also close the PowerShell windows manually" -ForegroundColor Cyan
Write-Host ""
