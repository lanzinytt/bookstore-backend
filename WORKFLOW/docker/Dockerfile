ARG SERVICE=gateway
ARG VERSION=0.0.1-SNAPSHOT
ARG JAVA_VERSION=21

# Build stage
FROM maven:3.9-eclipse-temurin-${JAVA_VERSION} AS builder
ARG SERVICE
ARG VERSION
WORKDIR /build
COPY . .

# 配置 Maven 使用国内镜像源
RUN mkdir -p ~/.m2 && \
    printf '<?xml version="1.0" encoding="UTF-8" ?>\n<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd"><mirrors><mirror><id>alimaven</id><name>Aliyun Maven Mirror</name><url>https://maven.aliyun.com/repository/central</url><mirrorOf>central</mirrorOf></mirror></mirrors></settings>' > ~/.m2/settings.xml

RUN if [ "${SERVICE}" = "gateway" ]; then mvn clean package -DskipTests -pl gateway -am -Dmaven.test.skip=true; \
        echo "▶ Verifying gateway JAR..." && unzip -l /build/gateway/target/*.jar | grep "application.*\.yml" || echo "⚠ No application*.yml in gateway JAR"; \
    elif [ "${SERVICE}" = "user-service" ]; then mvn clean package -DskipTests -pl user-service/user-server -am -Dmaven.test.skip=true; \
    elif [ "${SERVICE}" = "product-service" ]; then mvn clean package -DskipTests -pl product-service/product-server -am -Dmaven.test.skip=true; \
    elif [ "${SERVICE}" = "order-service" ]; then mvn clean package -DskipTests -pl order-service/order-server -am -Dmaven.test.skip=true; \
    else echo "Unknown service: ${SERVICE}" && exit 1; fi

# 将 JAR 复制到统一位置
RUN if [ "${SERVICE}" = "gateway" ]; then \
      cp /build/gateway/target/*.jar /app.jar; \
    elif [ "${SERVICE}" = "user-service" ]; then \
      cp /build/user-service/user-server/target/*.jar /app.jar; \
    elif [ "${SERVICE}" = "product-service" ]; then \
      cp /build/product-service/product-server/target/*.jar /app.jar; \
    elif [ "${SERVICE}" = "order-service" ]; then \
      cp /build/order-service/order-server/target/*.jar /app.jar; \
    else echo "Unknown service: ${SERVICE}" && exit 1; fi

# 验证 application-k8s.yml 是否被打包到 JAR 中
RUN echo "Verifying if application-*.yml files are packaged..." && \
    if unzip -l /app/app.jar | grep -q "application.*\.yml"; then \
        echo "✓ Config files found in JAR"; \
        unzip -l /app/app.jar | grep "application.*\.yml"; \
    else \
        echo "⚠ Warning: No application*.yml found in JAR"; \
    fi

# Runtime stage
FROM eclipse-temurin:${JAVA_VERSION}-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=builder /app.jar /app/app.jar
ENV JAVA_OPTS="-Xmx512m -Xms256m"
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=10s --start-period=40s --retries=3 CMD curl -f http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar /app/app.jar"]
