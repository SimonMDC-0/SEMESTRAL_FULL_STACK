# Script de respaldo seguro en UTF-8 (Guia Respaldo Migracion Docker PostgreSQL)
Set-Location $PSScriptRoot

$dockerBin = "$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin"
if ((Test-Path $dockerBin) -and ($env:PATH -notlike "*$dockerBin*")) {
    $env:PATH = "$dockerBin;$env:PATH"
}

Write-Host "Generando respaldo logico dentro del contenedor..." -ForegroundColor Cyan
docker exec thy_postgres_db pg_dump -U postgres_admin -d thy_db -f /tmp/backup.sql
docker cp thy_postgres_db:/tmp/backup.sql ./backup.sql

if (Test-Path "./backup.sql") {
    Get-Item "./backup.sql" | Select-Object Name, Length, LastWriteTime
    Write-Host "Respaldo guardado correctamente en ./backup.sql (UTF-8 limpio)." -ForegroundColor Green
}
