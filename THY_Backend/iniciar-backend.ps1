# Script para iniciar PostgreSQL (Docker) + Backend Spring Boot (puerto 4040)
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

# 1. Asegurar Docker en PATH si Docker Desktop esta en AppData
$dockerBin = "$env:LOCALAPPDATA\Programs\DockerDesktop\resources\bin"
if ((Test-Path $dockerBin) -and ($env:PATH -notlike "*$dockerBin*")) {
    $env:PATH = "$dockerBin;$env:PATH"
}

# 2. Asegurar Java 21 para Maven Wrapper (evita conflicto si el sistema tiene Java 8 por defecto)
if (-not $env:JAVA_HOME -or -not (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
    $jdk21 = Get-ChildItem "$env:USERPROFILE\.jdks" -Filter "*21*" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($jdk21) {
        $env:JAVA_HOME = $jdk21.FullName
        Write-Host "Usando Java 21 en: $env:JAVA_HOME" -ForegroundColor Cyan
    }
}

Write-Host "1/2 Levantando PostgreSQL en Docker (puerto 5433)..." -ForegroundColor Green
docker compose up -d

Write-Host "2/2 Iniciando Spring Boot en http://localhost:4040 ..." -ForegroundColor Green
.\mvnw.cmd spring-boot:run
