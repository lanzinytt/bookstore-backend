param(
    [Parameter(Mandatory=$false)]
    [ValidateSet("up", "down", "logs", "restart")]
    [string]$Command = "up",
    
    [string]$Org = "",
    [string]$Version = "0.0.1-SNAPSHOT"
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ComposeFile = Join-Path $ScriptDir "docker\compose.yml"

# 从build-config.json读取组织名和仓库名
if ([string]::IsNullOrEmpty($Org)) {
    $configFile = Join-Path $ScriptDir ".\build-config.json"
    if (Test-Path $configFile) {
        $config = Get-Content $configFile | ConvertFrom-Json
        $Org = $config.registry.organization
        $RepoName = $config.registry.name
        $Version = $config.version
    } else {
        $Org = "lanzinytt"
        $RepoName = "bookstore"
    }
}

Write-Host "Docker Compose Configuration:" -ForegroundColor Green
Write-Host "Organization: $Org"
Write-Host "Repository: $RepoName"
Write-Host "Version: $Version"
Write-Host ""

$env:DOCKER_ORG = $Org
$env:REPO_NAME = $RepoName
$env:VERSION = $Version

switch ($Command) {
    "up" {
        Write-Host "Starting all services..." -ForegroundColor Green
        docker compose -f $ComposeFile up -d
        Start-Sleep -Seconds 3
        Write-Host "Services status:" -ForegroundColor Green
        docker compose -f $ComposeFile ps
    }
    "down" {
        Write-Host "Stopping all services..." -ForegroundColor Yellow
        docker compose -f $ComposeFile down
        Write-Host "All services stopped." -ForegroundColor Green
    }
    "logs" {
        docker compose -f $ComposeFile logs -f
    }
    "restart" {
        Write-Host "Restarting services..." -ForegroundColor Yellow
        docker compose -f $ComposeFile restart
        Start-Sleep -Seconds 2
        Write-Host "Services status:" -ForegroundColor Green
        docker compose -f $ComposeFile ps
    }
}
