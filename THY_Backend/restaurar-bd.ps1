# Script de restauracion desde ./backup.sql (Guia Respaldo Migracion Docker PostgreSQL)
Set-Location $PSScriptRoot

$dockerBin = "$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin"
if ((Test-Path $dockerBin) -and ($env:PATH -notlike "*$dockerBin*")) {
    $env:PATH = "$dockerBin;$env:PATH"
}

if (-not (Test-Path "./backup.sql")) {
    Write-Host "No se encontro ./backup.sql en la carpeta actual." -ForegroundColor Red
    exit 1
}

docker compose up -d
Start-Sleep -Seconds 5
docker cp ./backup.sql thy_postgres_db:/tmp/backup.sql
docker exec thy_postgres_db psql -U postgres_admin -d thy_db -f /tmp/backup.sql
Write-Host "Restauracion completada." -ForegroundColor Green
