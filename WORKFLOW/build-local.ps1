param(
    [string]$Service = "user-service",
    [string]$Tag = "latest",
    [switch]$Push,
    [string]$DockerUser = "",
    [string]$DockerToken = ""
)

$ScriptDir = $PSScriptRoot
$ProjectRoot = Split-Path -Parent $ScriptDir

# 验证 SERVICE 参数
$ValidServices = @("gateway", "user-service", "product-service", "order-service")
if ($Service -notin $ValidServices) {
    Write-Error "Invalid service: $Service. Must be one of: $($ValidServices -join ', ')"
    exit 1
}

# 映射服务到 JAR 路径
$JarPathMap = @{
    "gateway" = "gateway\target"
    "user-service" = "user-service\user-server\target"
    "product-service" = "product-service\product-server\target"
    "order-service" = "order-service\order-server\target"
}

$JarDir = $JarPathMap[$Service]
$JarDirFullPath = Join-Path $ProjectRoot $JarDir

# 检查 JAR 是否存在
if (-not (Test-Path $JarDirFullPath)) {
    Write-Error "JAR directory not found: $JarDirFullPath"
    Write-Host "Please run 'mvn clean package' first to compile the service" -ForegroundColor Yellow
    exit 1
}

$JarFiles = @(Get-ChildItem -Path $JarDirFullPath -Filter "*.jar" -ErrorAction SilentlyContinue)
if ($JarFiles.Count -eq 0) {
    Write-Error "No JAR file found in: $JarDirFullPath"
    Write-Host "Please run 'mvn clean package' first to compile the service" -ForegroundColor Yellow
    exit 1
}

$JarFile = $JarFiles[0]
Write-Host "Found JAR: $($JarFile.Name)" -ForegroundColor Cyan

# 生成镜像名称
$ImageName = "bookstore-$Service`:$Tag"
Write-Host "Building Docker image: $ImageName" -ForegroundColor Green

# 创建临时 Dockerfile
$TempDockerfile = Join-Path $env:TEMP "Dockerfile.local.tmp"
$DockerfileContent = @"
ARG SERVICE=$Service
ARG JAVA_VERSION=21

FROM eclipse-temurin:`${JAVA_VERSION}-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app

# 复制本地预编译的 JAR
COPY ./app.jar /app/app.jar

ENV JAVA_OPTS="-Xmx512m -Xms256m"
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 CMD curl -f http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "java `${JAVA_OPTS} -jar /app/app.jar"]
"@

Set-Content -Path $TempDockerfile -Value $DockerfileContent

# 构建 Docker 镜像
Push-Location $ProjectRoot
try {
    # 复制 JAR 到临时位置
    $TempJar = Join-Path $env:TEMP "app.jar"
    Copy-Item $JarFile.FullName -Destination $TempJar -Force
    
    # 构建镜像
    $BuildOutput = docker build `
        -f $TempDockerfile `
        --build-arg SERVICE=$Service `
        -t $ImageName `
        -t "bookstore-$Service`:latest" `
        $env:TEMP 2>&1
    
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Docker build failed"
        Write-Host $BuildOutput
        exit 1
    }
    
    Write-Host "✓ Docker image built successfully: $ImageName" -ForegroundColor Green
    
    # 如果指定了 Push，则推送到 Docker Hub
    if ($Push) {
        if (-not $DockerUser -or -not $DockerToken) {
            $ConfigFile = Join-Path $ScriptDir "build-config.json"
            if (Test-Path $ConfigFile) {
                $config = Get-Content $ConfigFile | ConvertFrom-Json
                if ($config.account) {
                    $DockerUser = $config.account.username
                    $DockerToken = $config.account.token
                }
            }
        }
        
        if (-not $DockerUser) {
            $DockerUser = Read-Host "DockerHub username"
        }
        if (-not $DockerToken) {
            $SecureToken = Read-Host "DockerHub token" -AsSecureString
            $DockerToken = [System.Runtime.InteropServices.Marshal]::PtrToStringAuto([System.Runtime.InteropServices.Marshal]::SecureStringToCoTaskMemUnicode($SecureToken))
        }
        
        # 登录并推送
        $DockerToken | docker login -u $DockerUser --password-stdin
        
        $FullImageName = "$DockerUser/bookstore-$Service`:$Tag"
        docker tag $ImageName $FullImageName
        docker push $FullImageName
        
        Write-Host "✓ Image pushed to Docker Hub: $FullImageName" -ForegroundColor Green
    }
}
finally {
    Pop-Location
    # 清理临时文件
    Remove-Item $TempDockerfile -Force -ErrorAction SilentlyContinue
    Remove-Item $TempJar -Force -ErrorAction SilentlyContinue
}

Write-Host ""
Write-Host "Next steps:" -ForegroundColor Cyan
Write-Host "  Run the image:     docker run -p 8080:8080 $ImageName"
Write-Host "  View image info:   docker inspect $ImageName"
