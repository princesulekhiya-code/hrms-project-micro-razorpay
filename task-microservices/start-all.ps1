# start-all.ps1  — Run from task-microservices\ directory
# Usage: .\start-all.ps1
# Opens each microservice in its own terminal window

$root = $PSScriptRoot

$services = @(
    @{ name="Eureka Server";       module="eureka-server"        },
    @{ name="API Gateway";         module="api-gateway"          },
    @{ name="Auth Service";        module="auth-service"         },
    @{ name="User Service";        module="user-service"         },
    @{ name="Task Service";        module="task-service"         },
    @{ name="Notification Service";module="notification-service" },
    @{ name="KPI Service";         module="kpi-service"          },
    @{ name="Audit Service";       module="audit-service"        },
    @{ name="Payment Service";     module="payment-service"      }
)

Write-Host "Starting Task Management Microservices..." -ForegroundColor Cyan
Write-Host "NOTE: Port 8080 is occupied by system. API Gateway runs on 8090." -ForegroundColor Yellow
Write-Host ""

foreach ($svc in $services) {
    Write-Host "  Starting: $($svc.name) ..." -ForegroundColor Green
    $title = $svc.name
    $module = $svc.module
    # Start each service in its own named PowerShell window
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "& { `$host.ui.RawUI.WindowTitle='$title'; Set-Location '$root'; mvn spring-boot:run -pl $module }" -WindowStyle Normal
    Start-Sleep -Seconds 3
}

Write-Host ""
Write-Host "All services launched in separate windows!" -ForegroundColor Cyan
Write-Host ""
Write-Host "Service Ports:" -ForegroundColor White
Write-Host "  Eureka Dashboard : http://localhost:8761" -ForegroundColor Yellow
Write-Host "  API Gateway      : http://localhost:8090" -ForegroundColor Yellow
Write-Host "  Auth Service     : http://localhost:8081" -ForegroundColor Yellow
Write-Host "  User Service     : http://localhost:8082" -ForegroundColor Yellow
Write-Host "  Task Service     : http://localhost:8083" -ForegroundColor Yellow
Write-Host "  Notification     : http://localhost:8084" -ForegroundColor Yellow
Write-Host "  KPI Service      : http://localhost:8085" -ForegroundColor Yellow
Write-Host "  Audit Service    : http://localhost:8086" -ForegroundColor Yellow
Write-Host "  Payment Service  : http://localhost:8087" -ForegroundColor Yellow
Write-Host ""
Write-Host "Wait ~30 seconds for all services to register with Eureka." -ForegroundColor White
