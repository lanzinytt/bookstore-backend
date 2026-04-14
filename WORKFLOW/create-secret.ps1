param(
    [string]$ConfigFile = "build-config.json",
    [string]$Namespace = "bookstore"
)

$ScriptDir = $PSScriptRoot
$ConfigPath = Join-Path $ScriptDir $ConfigFile

if (-not (Test-Path $ConfigPath)) {
    Write-Error "Config file not found: $ConfigPath"
    exit 1
}

$config = Get-Content $ConfigPath | ConvertFrom-Json
$username = $config.account.username
$token = $config.account.token

if (-not $username -or -not $token) {
    Write-Error "Account username or token not found in config"
    exit 1
}

Write-Host "Creating Secret for Docker Hub..." -ForegroundColor Green
Write-Host "  Namespace: $Namespace" -ForegroundColor Cyan
Write-Host "  Username: $username" -ForegroundColor Cyan

# 创建 Secret
kubectl create secret docker-registry dockerhub-secret `
  --docker-server=https://index.docker.io/v1/ `
  --docker-username=$username `
  --docker-password=$token `
  --docker-email="$username@docker.com" `
  -n $Namespace

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Secret created successfully!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Verify with:" -ForegroundColor Cyan
    Write-Host "  kubectl get secrets -n $Namespace" -ForegroundColor Gray
} else {
    Write-Host "⚠ Secret already exists or creation failed" -ForegroundColor Yellow
    Write-Host "  To recreate, delete first:" -ForegroundColor Gray
    Write-Host "  kubectl delete secret dockerhub-secret -n $Namespace" -ForegroundColor Gray
}
