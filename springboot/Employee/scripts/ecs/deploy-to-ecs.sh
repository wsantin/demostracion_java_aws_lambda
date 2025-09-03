#!/bin/bash

# Configuration
AWS_REGION="us-east-1"
AWS_ENDPOINT="http://localhost:4566"
CLUSTER_NAME="employee-cluster"
SERVICE_NAME="employee-service"
TASK_FAMILY="employee-task"
ECR_REPOSITORY="employee-service"
IMAGE_TAG="latest"
CONTAINER_NAME="employee-container"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_message() {
    echo -e "${2}${1}${NC}"
}

# Set AWS CLI to use LocalStack
export AWS_ACCESS_KEY_ID=test
export AWS_SECRET_ACCESS_KEY=test
export AWS_DEFAULT_REGION=$AWS_REGION

# AWS CLI command with LocalStack endpoint
AWS_CMD="aws --endpoint-url=$AWS_ENDPOINT --region=$AWS_REGION"

print_message "Starting ECS deployment to LocalStack..." "$GREEN"

# Step 1: Create ECR repository
print_message "Creating ECR repository..." "$YELLOW"
$AWS_CMD ecr create-repository --repository-name $ECR_REPOSITORY 2>/dev/null || true

# Step 2: Build Docker image
print_message "Building Docker image..." "$YELLOW"
docker build -t $ECR_REPOSITORY:$IMAGE_TAG .

# Step 3: Tag image for ECR
print_message "Tagging image for ECR..." "$YELLOW"
docker tag $ECR_REPOSITORY:$IMAGE_TAG localhost:4566/$ECR_REPOSITORY:$IMAGE_TAG

# Step 4: Push image to LocalStack ECR
print_message "Pushing image to LocalStack ECR..." "$YELLOW"
docker push localhost:4566/$ECR_REPOSITORY:$IMAGE_TAG

# Step 5: Create ECS cluster
print_message "Creating ECS cluster..." "$YELLOW"
$AWS_CMD ecs create-cluster --cluster-name $CLUSTER_NAME 2>/dev/null || true

# Step 6: Register task definition
print_message "Registering task definition..." "$YELLOW"
cat > /tmp/task-definition.json <<EOF
{
    "family": "$TASK_FAMILY",
    "networkMode": "bridge",
    "requiresCompatibilities": ["EC2"],
    "cpu": "512",
    "memory": "1024",
    "containerDefinitions": [
        {
            "name": "$CONTAINER_NAME",
            "image": "localhost:4566/$ECR_REPOSITORY:$IMAGE_TAG",
            "memory": 1024,
            "essential": true,
            "portMappings": [
                {
                    "containerPort": 8080,
                    "hostPort": 8080,
                    "protocol": "tcp"
                }
            ],
            "environment": [
                {"name": "SPRING_PROFILES_ACTIVE", "value": "dev"},
                {"name": "AWS_REGION", "value": "$AWS_REGION"},
                {"name": "AWS_ENDPOINT", "value": "$AWS_ENDPOINT"},
                {"name": "AWS_ACCESS_KEY_ID", "value": "test"},
                {"name": "AWS_SECRET_ACCESS_KEY", "value": "test"}
            ],
            "logConfiguration": {
                "logDriver": "awslogs",
                "options": {
                    "awslogs-group": "/ecs/employee-service",
                    "awslogs-region": "$AWS_REGION",
                    "awslogs-stream-prefix": "ecs"
                }
            },
            "healthCheck": {
                "command": ["CMD-SHELL", "curl -f http://localhost:8080/actuator/health || exit 1"],
                "interval": 30,
                "timeout": 5,
                "retries": 3,
                "startPeriod": 60
            }
        }
    ]
}
EOF

$AWS_CMD ecs register-task-definition --cli-input-json file:///tmp/task-definition.json

# Step 7: Create CloudWatch log group
print_message "Creating CloudWatch log group..." "$YELLOW"
$AWS_CMD logs create-log-group --log-group-name /ecs/employee-service 2>/dev/null || true

# Step 8: Create ECS service
print_message "Creating ECS service..." "$YELLOW"
$AWS_CMD ecs create-service \
    --cluster $CLUSTER_NAME \
    --service-name $SERVICE_NAME \
    --task-definition $TASK_FAMILY \
    --desired-count 1 \
    --launch-type EC2 2>/dev/null || \
$AWS_CMD ecs update-service \
    --cluster $CLUSTER_NAME \
    --service $SERVICE_NAME \
    --task-definition $TASK_FAMILY \
    --desired-count 1

# Step 9: Wait for service to be stable
print_message "Waiting for service to stabilize..." "$YELLOW"
$AWS_CMD ecs wait services-stable --cluster $CLUSTER_NAME --services $SERVICE_NAME

# Step 10: Get service status
print_message "Getting service status..." "$GREEN"
$AWS_CMD ecs describe-services --cluster $CLUSTER_NAME --services $SERVICE_NAME \
    --query 'services[0].{Status:status,RunningCount:runningCount,DesiredCount:desiredCount}'

print_message "Deployment completed successfully!" "$GREEN"

# Cleanup
rm -f /tmp/task-definition.json

# Print access information
print_message "\n=== Access Information ===" "$GREEN"
print_message "Service URL: http://localhost:8080" "$YELLOW"
print_message "Health Check: http://localhost:8080/actuator/health" "$YELLOW"
print_message "Swagger UI: http://localhost:8080/swagger-ui.html" "$YELLOW"