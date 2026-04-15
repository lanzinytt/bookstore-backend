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

# 以可重复方式创建/更新 Secret
kubectl create secret docker-registry dockerhub-secret `
    --docker-server=https://index.docker.io/v1/ `
    --docker-username=$username `
    --docker-password=$token `
    --docker-email="$username@docker.com" `
    -n $Namespace `
    --dry-run=client -o yaml | kubectl apply -f -

if ($LASTEXITCODE -ne 0) {
        Write-Error "Failed to create or update dockerhub-secret"
        exit 1
}

Write-Host "✓ Secret created/updated successfully!" -ForegroundColor Green

# 将 imagePullSecrets 绑定到 default service account（兼容私有镜像拉取）
$saYaml = @"
apiVersion: v1
kind: ServiceAccount
metadata:
    name: default
    namespace: $Namespace
imagePullSecrets:
    - name: dockerhub-secret
"@

$saYaml | kubectl apply -f -

if ($LASTEXITCODE -ne 0) {
        Write-Error "Failed to bind dockerhub-secret to default service account"
        exit 1
}

Write-Host "✓ Bound dockerhub-secret to serviceaccount/default" -ForegroundColor Green
Write-Host ""
Write-Host "Verify with:" -ForegroundColor Cyan
Write-Host "  kubectl get secrets -n $Namespace" -ForegroundColor Gray
Write-Host "  kubectl get serviceaccount default -n $Namespace -o yaml" -ForegroundColor Gray
