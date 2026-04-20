param(
    [string]$Namespace = "bookstore",
    [string]$SettingDir = "..\\.settings"
)

$ScriptDir = $PSScriptRoot
$SettingPath = Join-Path $ScriptDir $SettingDir

# 简单的 YAML 配置解析函数
function ParseYamlConfig {
    param([string]$FilePath)
    $config = @{}
    $content = Get-Content $FilePath
    $currentSection = $null
    
    foreach ($line in $content) {
        # 跳过注释和空行
        if ($line -match '^\s*#' -or $line -match '^\s*$') {
            continue
        }
        
        # 识别顶级字段和嵌套字段
        if ($line -match '^(\w+):') {
            $currentSection = $matches[1]
            $config[$currentSection] = @{}
        }
        elseif ($line -match '^\s+(\w+):\s*(.*)') {
            $key = $matches[1]
            $value = $matches[2].Trim()
            $config[$currentSection][$key] = $value
        }
    }
    
    return $config
}

# ============= Docker Secret =============
Write-Host "Creating Secret for Docker Hub..." -ForegroundColor Green

$dockerConfigPath = Join-Path $SettingPath "application-docker.yml"
if (-not (Test-Path $dockerConfigPath)) {
    Write-Error "Docker config not found: $dockerConfigPath"
    exit 1
}

# 解析 Docker 配置
$dockerConfig = ParseYamlConfig $dockerConfigPath
$username = $dockerConfig.account.username
$token = $dockerConfig.account.token

if (-not $username -or -not $token) {
    Write-Error "Docker account username or token not found in $dockerConfigPath"
    exit 1
}

Write-Host "  Namespace: $Namespace" -ForegroundColor Cyan
Write-Host "  Username: $username" -ForegroundColor Cyan

# 创建/更新 Docker Secret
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

Write-Host "✓ Docker Secret created/updated successfully!" -ForegroundColor Green

# ============= 绑定 ServiceAccount =============
Write-Host ""
Write-Host "Binding secrets to serviceaccount/default..." -ForegroundColor Green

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
    Write-Error "Failed to bind secrets to default service account"
    exit 1
}

Write-Host "✓ Bound dockerhub-secret to serviceaccount/default" -ForegroundColor Green

# ============= 验证 =============
Write-Host ""
Write-Host "Verify with:" -ForegroundColor Cyan
Write-Host "  kubectl get secrets -n $Namespace" -ForegroundColor Gray
Write-Host "  kubectl describe secret dockerhub-secret -n $Namespace" -ForegroundColor Gray
Write-Host "  kubectl get serviceaccount default -n $Namespace -o yaml" -ForegroundColor Gray
