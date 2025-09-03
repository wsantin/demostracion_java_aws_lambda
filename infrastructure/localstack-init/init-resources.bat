@echo off
echo Initializing LocalStack resources...

REM Wait for LocalStack to be ready
echo Waiting for LocalStack to be ready...
:wait_loop
curl -s http://localhost:4566/health >nul 2>&1
if errorlevel 1 (
    echo LocalStack not ready, waiting...
    timeout /t 2 /nobreak >nul
    goto wait_loop
)
echo LocalStack is ready!

REM Set AWS credentials for LocalStack
set AWS_ACCESS_KEY_ID=test
set AWS_SECRET_ACCESS_KEY=test
set AWS_DEFAULT_REGION=us-east-1
set AWS_ENDPOINT_URL=http://localhost:4566

REM Create IAM Role for Lambda
echo Creating Lambda execution role...
aws iam create-role --role-name rrhh-employee-lambda-role-dev --assume-role-policy-document "{\"Version\": \"2012-10-17\",\"Statement\": [{\"Effect\": \"Allow\",\"Principal\": {\"Service\": \"lambda.amazonaws.com\"},\"Action\": \"sts:AssumeRole\"}]}" --endpoint-url http://localhost:4566

REM Attach basic Lambda execution policy
echo Attaching Lambda execution policy...
aws iam attach-role-policy --role-name rrhh-employee-lambda-role-dev --policy-arn arn:aws:iam::aws:policy/service-role/AWSLambdaBasicExecutionRole --endpoint-url http://localhost:4566

REM Create SSM Parameters
echo Creating SSM parameters...

REM Lambda role ARN parameter
aws ssm put-parameter --name "/rrhh/employee/lambdarole/dev" --value "arn:aws:iam::000000000000:role/rrhh-employee-lambda-role-dev" --type "String" --description "Lambda execution role for employee service in dev environment" --endpoint-url http://localhost:4566

REM Create Oracle Database credentials in AWS Secrets Manager
aws secretsmanager create-secret --name "rrhh/employee/database/credentials/dev" --description "Oracle database connection credentials for dev environment" --secret-string "{\"url\":\"jdbc:oracle:thin:@localhost:1521:XE\",\"username\":\"system\",\"password\":\"TestOracle2025\",\"driver\":\"oracle.jdbc.OracleDriver\",\"host\":\"localhost\",\"port\":\"1521\",\"sid\":\"XE\"}" --endpoint-url http://localhost:4566

REM JWT Security parameters
aws ssm put-parameter --name "/rrhh/employee/security/jwt-secret/dev" --value "DevSecretKeyForJWTTokenGenerationThisShouldBeAtLeast256BitsLongForHS256Algorithm" --type "SecureString" --description "JWT secret key for dev environment" --endpoint-url http://localhost:4566

REM API configuration
aws ssm put-parameter --name "/rrhh/employee/api/cors-origin/dev" --value "*" --type "String" --endpoint-url http://localhost:4566
aws ssm put-parameter --name "/rrhh/employee/api/rate-limit/dev" --value "1000" --type "String" --endpoint-url http://localhost:4566

REM Application configuration
aws ssm put-parameter --name "/rrhh/employee/app/version/dev" --value "1.0.0" --type "String" --endpoint-url http://localhost:4566
aws ssm put-parameter --name "/rrhh/employee/app/log-level/dev" --value "DEBUG" --type "String" --endpoint-url http://localhost:4566

REM Create S3 deployment bucket for serverless
echo Creating S3 deployment bucket...
aws --endpoint-url=http://localhost:4566 --region us-east-1 s3 mb s3://rrhhs3serverlessmicroserviciosdev

echo All LocalStack resources created successfully!

REM List created resources
echo Created IAM Roles:
aws iam list-roles --query "Roles[?contains(RoleName, 'postular')].RoleName" --output table --endpoint-url http://localhost:4566 --region us-east-1

echo Created SSM Parameters:
aws ssm get-parameters-by-path --path "/rrhh/employee" --recursive --query "Parameters[*].{Name:Name,Type:Type}" --output table --endpoint-url http://localhost:4566 --region us-east-1

echo Created Secrets:
aws secretsmanager list-secrets --query "SecretList[?contains(Name, 'rrhh/employee')].{Name:Name,Description:Description}" --output table --endpoint-url http://localhost:4566 --region us-east-1

pause