#!/bin/bash

# 1. Build Backend (Maven)
echo "Building backend modules..."
./apache-maven-3.9.6/bin/mvn clean package -DskipTests

# 2. Build Backend Images
echo "Building tms-gateway image..."
docker build -t tms-gateway:v1.0.0 -f docker/backend/Dockerfile --build-arg JAR_FILE=tms-gateway/target/tms-gateway-1.0.0-SNAPSHOT.jar .

echo "Building tms-user image..."
docker build -t tms-user:v1.0.0 -f docker/backend/Dockerfile --build-arg JAR_FILE=tms-user/target/tms-user-1.0.0-SNAPSHOT.jar .

echo "Building tms-order image..."
docker build -t tms-order:v1.0.0 -f docker/backend/Dockerfile --build-arg JAR_FILE=tms-order/target/tms-order-1.0.0-SNAPSHOT.jar .

# 3. Build Frontend Image
echo "Building tms-web image..."
# Copy nginx.conf to tms-web context temporarily
cp docker/frontend/nginx.conf tms-web/
docker build -t tms-web:v1.0.0 -f docker/frontend/Dockerfile tms-web/
rm tms-web/nginx.conf

echo "All images built successfully!"
