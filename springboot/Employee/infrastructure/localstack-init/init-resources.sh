#!/bin/bash

# Wait for LocalStack to be ready
sleep 10

# Create SQS queue for audit
aws sqs create-queue --queue-name rrhh-employee-audit-queue-dev --region us-east-1 --endpoint-url=http://localhost:4566

# Create Secrets Manager secret for database credentials  
aws secretsmanager create-secret --name "rrhh/employee/database/credentials/dev" --secret-string '{"url":"jdbc:oracle:thin:@oracle-db:1521:XE","username":"system","password":"TestOracle2025","driver":"oracle.jdbc.OracleDriver","host":"oracle-db","port":"1521","sid":"XE"}' --region us-east-1 --endpoint-url=http://localhost:4566

# Create SSM parameters for application configuration
aws ssm put-parameter --name "/rrhh/employee/dev/jwt/secret" --value "DevSecretKeyForJWTTokenGenerationThisShouldBeAtLeast256BitsLongForHS256Algorithm" --type "SecureString" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/jwt/expiration" --value "3600000" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/cors/allowed-origins" --value "http://localhost:3000,http://localhost:4200,http://localhost:8080" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/cors/allowed-methods" --value "GET,POST,PUT,DELETE,OPTIONS" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/cors/allowed-headers" --value "Authorization,Content-Type,Accept,Origin,User-Agent,X-Requested-With" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/cors/exposed-headers" --value "Authorization,Content-Type" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/cors/allow-credentials" --value "true" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/cors/max-age" --value "3600" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/audit/enabled" --value "true" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

aws ssm put-parameter --name "/rrhh/employee/dev/audit/async" --value "true" --type "String" --region us-east-1 --endpoint-url=http://localhost:4566

echo "LocalStack resources initialized successfully"