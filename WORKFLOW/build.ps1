param(
    [string]$ConfigFile = "build-config.json",
    [string]$DockerUser = "",
    [string]$DockerToken = ""
)

$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not (Test-Path "$ScriptDir\$ConfigFile")) {
    Write-Error "Config file not found: $ScriptDir\$ConfigFile"
    exit 1
}

$config = Get-Content "$ScriptDir\$ConfigFile" | ConvertFrom-Json
$org = $config.registry.organization
$version = $config.version

# 优先级：命令行参数 > 配置文件 > 手动输入
if (-not $DockerUser) {
    if ($config.account -and $config.account.username) {
        $DockerUser = $config.account.username
        Write-Host "Using DockerHub username from config: $DockerUser" -ForegroundColor Cyan
    } else {
        $DockerUser = Read-Host "DockerHub username"
    }
}

if (-not $DockerToken) {
    if ($config.account -and $config.account.token) {
        $DockerToken = $config.account.token
        Write-Host "Using DockerHub token from config" -ForegroundColor Cyan
    } else {
        $SecureToken = Read-Host "DockerHub token" -AsSecureString
        $DockerToken = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto([System.Runtime.InteropServices.Marshal]::SecureStringToCoTaskMemUnicode($SecureToken))
    }
}

# Login
$DockerToken | docker login -u $DockerUser --password-stdin

# Verify k8s.yml exists for all services (ensure k8s config is properly configured)
Write-Host "Verifying k8s configurations..." -ForegroundColor Cyan
$services = @("gateway", "product-service\product-server", "user-service\user-server", "order-service\order-server")
foreach ($svc in $services) {
    $k8sYmlPath = "$ScriptDir\..\$svc\src\main\resources\application-k8s.yml"
    if (-not (Test-Path $k8sYmlPath)) {
        Write-Error "Missing k8s config: $k8sYmlPath"
        exit 1
    }
    Write-Host "✓ Found: $svc/application-k8s.yml" -ForegroundColor Green
}

# Clean and compile (this packages all profiles including k8s.yml)
Write-Host "Building project with Maven (ensures k8s configs are in JAR)..." -ForegroundColor Cyan
cd "$ScriptDir\.."
mvn clean package -DskipTests -q
if ($LASTEXITCODE -ne 0) {
    Write-Error "Maven build failed"
    exit 1
}
Write-Host "✓ Maven build complete" -ForegroundColor Green

# Build and push
foreach ($service in $config.services) {
    if ($service.enabled -eq $false) { continue }
    
    $name = $service.name
    $folder = $service.folder
    $repoName = $config.registry.name
    
    Write-Host "Building Docker image for $name (using k8s profile)..." -ForegroundColor Green
    
    docker build `
        --build-arg SERVICE=$folder `
        --build-arg VERSION=$version `
        -t "$org/$repoName`:$name-$version" `
        -t "$org/$repoName`:$name-latest" `
        -f "$ScriptDir\docker\Dockerfile" `
        "$ScriptDir\.."
    
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Docker build failed for $name"
        Write-Host "Try running: mvn clean package -DskipTests locally first" -ForegroundColor Yellow
        exit 1
    }
    
    Write-Host "✓ Build successful, pushing..." -ForegroundColor Green
    docker push "$org/$repoName`:$name-$version"
    docker push "$org/$repoName`:$name-latest"
    Write-Host "✓ Pushed: $org/$repoName`:$name-latest" -ForegroundColor Green
}

docker logout
Write-Host "✓ All images built and pushed successfully!" -ForegroundColor Green
Write-Host "" -ForegroundColor Green
Write-Host "Configuration Summary:" -ForegroundColor Cyan
Write-Host "  Local Development: uses application-local.yml (run with: --spring.profiles.active=local)" -ForegroundColor Yellow
Write-Host "  Kubernetes Deploy: uses application-k8s.yml (configured in deployment.yml via SPRING_PROFILES_ACTIVE=k8s)" -ForegroundColor Yellow
Write-Host "" -ForegroundColor Green
