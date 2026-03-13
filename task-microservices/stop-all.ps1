# stop-all.ps1  — Kill all running microservice Java processes
# Usage: .\stop-all.ps1

Write-Host "Stopping all microservice Java processes..." -ForegroundColor Red

$ports = @(8761, 8090, 8081, 8082, 8083, 8084, 8085, 8086, 8087)

foreach ($port in $ports) {
    $conn = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    if ($conn) {
        $pid = $conn.OwningProcess
        $proc = Get-Process -Id $pid -ErrorAction SilentlyContinue
        if ($proc -and $proc.Name -eq "java") {
            Write-Host "  Killing port $port (PID: $pid, Process: $($proc.Name))" -ForegroundColor Yellow
            Stop-Process -Id $pid -Force
        } else {
            Write-Host "  Port $port - process '$($proc.Name)' (not a Java process, skipping)" -ForegroundColor Gray
        }
    } else {
        Write-Host "  Port $port - not in use" -ForegroundColor Gray
    }
}

Write-Host "Done!" -ForegroundColor Green
