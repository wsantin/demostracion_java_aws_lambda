@echo off
setlocal enabledelayedexpansion

REM Configuration
set AWS_REGION=us-east-1
set AWS_ENDPOINT=http://localhost:4566
set CLUSTER_NAME=employee-cluster
set SERVICE_NAME=employee-service
set TASK_FAMILY=employee-task
set ECR_REPOSITORY=employee-service
set IMAGE_TAG=latest
set CONTAINER_NAME=employee-container

REM Set AWS CLI to use LocalStack
set AWS_ACCESS_KEY_ID=test
set AWS_SECRET_ACCESS_KEY=test
set AWS_DEFAULT_REGION=%AWS_REGION%

REM AWS CLI command with LocalStack endpoint
set AWS_CMD=aws --endpoint-url=%AWS_ENDPOINT% --region=%AWS_REGION%

echo Starting ECS deployment to LocalStack...
echo.

REM Step 1: Create ECR repository
echo Creating ECR repository...
%AWS_CMD% ecr create-repository --repository-name %ECR_REPOSITORY% 2>nul

REM Step 2: Build Docker image
echo Building Docker image...
docker build -t %ECR_REPOSITORY%:%IMAGE_TAG% .
if %errorlevel% neq 0 (
    echo Error building Docker image
    exit /b 1
)

REM Step 3: Tag image for ECR
echo Tagging image for ECR...
docker tag %ECR_REPOSITORY%:%IMAGE_TAG% localhost:4566/%ECR_REPOSITORY%:%IMAGE_TAG%

REM Step 4: Push image to LocalStack ECR
echo Pushing image to LocalStack ECR...
docker push localhost:4566/%ECR_REPOSITORY%:%IMAGE_TAG%

REM Step 5: Create ECS cluster
echo Creating ECS cluster...
%AWS_CMD% ecs create-cluster --cluster-name %CLUSTER_NAME% 2>nul

REM Step 6: Create task definition file
echo Registering task definition...
(
echo {
echo     "family": "%TASK_FAMILY%",
echo     "networkMode": "bridge",
echo     "requiresCompatibilities": ["EC2"],
echo     "cpu": "512",
echo     "memory": "1024",
echo     "containerDefinitions": [
echo         {
echo             "name": "%CONTAINER_NAME%",
echo             "image": "localhost:4566/%ECR_REPOSITORY%:%IMAGE_TAG%",
echo             "memory": 1024,
echo             "essential": true,
echo             "portMappings": [
echo                 {
echo                     "containerPort": 8080,
echo                     "hostPort": 8080,
echo                     "protocol": "tcp"
echo                 }
echo             ],
echo             "environment": [
echo                 {"name": "SPRING_PROFILES_ACTIVE", "value": "dev"},
echo                 {"name": "AWS_REGION", "value": "%AWS_REGION%"},
echo                 {"name": "AWS_ENDPOINT", "value": "%AWS_ENDPOINT%"},
echo                 {"name": "AWS_ACCESS_KEY_ID", "value": "test"},
echo                 {"name": "AWS_SECRET_ACCESS_KEY", "value": "test"}
echo             ],
echo             "logConfiguration": {
echo                 "logDriver": "awslogs",
echo                 "options": {
echo                     "awslogs-group": "/ecs/employee-service",
echo                     "awslogs-region": "%AWS_REGION%",
echo                     "awslogs-stream-prefix": "ecs"
echo                 }
echo             },
echo             "healthCheck": {
echo                 "command": ["CMD-SHELL", "curl -f http://localhost:8080/actuator/health || exit 1"],
echo                 "interval": 30,
echo                 "timeout": 5,
echo                 "retries": 3,
echo                 "startPeriod": 60
echo             }
echo         }
echo     ]
echo }
) > task-definition.json

%AWS_CMD% ecs register-task-definition --cli-input-json file://task-definition.json

REM Step 7: Create CloudWatch log group
echo Creating CloudWatch log group...
%AWS_CMD% logs create-log-group --log-group-name /ecs/employee-service 2>nul

REM Step 8: Create or update ECS service
echo Creating ECS service...
%AWS_CMD% ecs create-service ^
    --cluster %CLUSTER_NAME% ^
    --service-name %SERVICE_NAME% ^
    --task-definition %TASK_FAMILY% ^
    --desired-count 1 ^
    --launch-type EC2 2>nul

if %errorlevel% neq 0 (
    echo Updating existing service...
    %AWS_CMD% ecs update-service ^
        --cluster %CLUSTER_NAME% ^
        --service %SERVICE_NAME% ^
        --task-definition %TASK_FAMILY% ^
        --desired-count 1
)

REM Step 9: Get service status
echo Getting service status...
%AWS_CMD% ecs describe-services --cluster %CLUSTER_NAME% --services %SERVICE_NAME%

echo.
echo Deployment completed successfully!
echo.

REM Cleanup
del task-definition.json 2>nul

REM Print access information
echo === Access Information ===
echo Service URL: http://localhost:8080
echo Health Check: http://localhost:8080/actuator/health
echo Swagger UI: http://localhost:8080/swagger-ui.html

endlocal