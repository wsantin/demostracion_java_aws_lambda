# Postular RRHH System

Sistema de gestión de empleados desarrollado con **microarquitectura híbrida**: **Node.js Audit Lambda Functions** + **Spring Boot CRUD REST API** + **Oracle Database** + **DynamoDB Audit Logs** para demostrar capacidades técnicas en arquitectura empresarial moderna.

## 🏗️ Arquitectura

```
┌─────────────────┐    ┌──────────────────┐    ┌─────────────────┐
│  Spring Boot    │────│   JPA/Hibernate  │────│  Oracle RRHH DB │
│   CRUD API      │    │     Repository   │    │   (rrhh_user)   │
└─────────────────┘    └──────────────────┘    └─────────────────┘
        │
        │              ┌──────────────────┐
        │              │       SQS        │
        └──────────────│   Audit Queue    │
                       └──────────────────┘
                                │
                    ┌──────────────────┐    ┌─────────────────┐
                    │ Node.js Lambda   │────│   DynamoDB      │
                    │ Audit Processor  │    │  Audit Logs     │
                    └──────────────────┘    └─────────────────┘
                                │
                    ┌──────────────────┐
                    │    S3 Bucket     │
                    │ Audit Reports    │
                    └──────────────────┘
```

## 🚀 Características Técnicas

### **Audit Lambda Functions (Node.js 20)**
- ✅ **Node.js 20** serverless para auditoría únicamente
- ✅ **Serverless Framework** multi-ambiente (dev/qa/prod)  
- ✅ **LocalStack** para desarrollo local
- ✅ **DynamoDB** para almacenar logs de auditoría
- ✅ **SQS** para procesar eventos del microservicio
- ✅ **S3** para reportes y archivos de auditoría
- ✅ **Event-driven architecture** con procesamiento batch

### **Spring Boot Microservice**
- ✅ **Spring Boot 3.5** con Java 21
- ✅ **JPA/Hibernate** para ORM
- ✅ **Oracle Database** 21c integración
- ✅ **REST API** completa con documentación Swagger
- ✅ **Spring Security** con JWT
- ✅ **Validación avanzada** y manejo de errores
- ✅ **Auditoría completa** de operaciones

### **Base de Datos RRHH**
- ✅ **Oracle Database 21c Express Edition**
- ✅ **Esquema RRHH** con usuario `rrhh_user`
- ✅ **Tabla employees** optimizada
- ✅ **PDB XEPDB1** (Pluggable Database)
- ✅ **Datos de prueba** incluidos

## 📁 Estructura del Proyecto

```
postular/
├── lambda-functions/           # Funciones Lambda Node.js (Solo Auditoría)
│   ├── src/handlers/          # Handlers de auditoría
│   │   ├── auditHandler.js    # Procesar eventos SQS
│   ├── results/               # Archivos de resultados txt
│   ├── test-audit-local.js    # Tests locales
│   ├── test-multiple-audit.js # Tests batch
│   ├── config/                # Configuraciones serverless
│   ├── package.json           # Dependencies Node.js 20
│   └── serverless.yml         # Infraestructura AWS
├── springboot/Employee/        # Microservicio Spring Boot (CRUD Principal)
│   ├── src/main/java/         # Código fuente microservicio  
│   ├── src/main/resources/    # Configuraciones Spring Boot
│   └── build.gradle           # Dependencies Java 21
├── database/                  # Scripts Oracle RRHH
│   └── scripts/
│       ├── 01_init_schema.sql # Creación esquema y usuario
│       └── 02_sample_data.sql # Datos de prueba
├── docker-compose.yml         # Oracle DB + LocalStack + DynamoDB
├── postman/                   # Colecciones API testing
└── comandos.txt              # Comandos útiles y conexiones
```

## 🛠️ Instalación y Setup

### Prerrequisitos
- **Java 21+** (para Spring Boot únicamente)
- **Node.js 20+** (para Lambda Functions)
- **Gradle 7+** (para Spring Boot)
- **npm/yarn** (para dependencias Node.js)
- **Docker & Docker Compose**
- **Serverless Framework 3+**
- **AWS CLI** (para LocalStack)
- **PowerShell** (para visualizar resultados en Windows)

### 1. Iniciar Base de Datos Oracle
```bash
# Iniciar Oracle Database + LocalStack
docker-compose up -d

# Verificar que Oracle está corriendo
docker ps

# Esperar a que Oracle esté listo (1-2 minutos)
docker logs oracle-postular -f
```

### 2. Configurar Esquema RRHH
```bash
# Ejecutar scripts de inicialización
docker exec -i oracle-postular bash -c "sqlplus system/TestOracle2025@localhost:1521/XE"

# Los scripts se ejecutan automáticamente al iniciar el contenedor
# Verificar conexión RRHH:
docker exec -i oracle-postular bash -c "sqlplus rrhh_user/qS9GVvw6GMVJE97vj7@localhost:1521/XEPDB1"
```

### 3. Ejecutar Audit Lambda Functions (Node.js)
```bash
# Ir al directorio lambda-functions
cd lambda-functions

# Instalar dependencias Node.js
npm install
npm run install-serverless
npm run install-plugins

# Ejecutar localmente con Serverless Offline
npm run start-local

# O desplegar a LocalStack (requiere LocalStack ejecutándose)
npm run deploy-localstack
```

### 4. Ejecutar Spring Boot Microservice
```bash
# Ir al directorio springboot
cd springboot/Employee

# Compilar proyecto
./gradlew build -x test

# Ejecutar con perfil dev (sin seguridad para testing)
java -jar -Dspring.profiles.active=dev build/libs/Employee-0.0.1-SNAPSHOT.jar
```

## 🧪 Testing

### **Pasos de Ejecución Completos**

#### 1. **Preparar el Entorno**
```bash
# 1. Iniciar servicios de base de datos
docker-compose up -d

# 2. Verificar que Oracle está listo (esperar 1-2 minutos)
docker logs oracle-postular -f
```

#### 2. **Iniciar Lambda Functions (Terminal 1)**
```bash
cd lambda-functions

# Instalar dependencias si es la primera vez
npm install
npm run install-serverless
npm run install-plugins

# Iniciar serverless offline
npm run start-local
```

#### 3. **Iniciar Spring Boot (Terminal 2)**
```bash
cd springboot/Employee

# Compilar si hay cambios
./gradlew build -x test

# Ejecutar microservicio
java -jar -Dspring.profiles.active=dev build/libs/Employee-0.0.1-SNAPSHOT.jar
```

#### 4. **Probar el Sistema (Terminal 3)**
```bash
cd lambda-functions

# Testing local directo
node test-audit-local.js          # Test individual
node test-multiple-audit.js       # Test en batch

# Enviar mensajes SQS de prueba
npm run test-create-employee      # CREATE_EMPLOYEE audit
npm run test-update-employee      # UPDATE_EMPLOYEE audit
npm run test-delete-employee      # DELETE_EMPLOYEE audit
npm run test-get-employee         # GET_EMPLOYEE audit
npm run test-list-employees       # LIST_EMPLOYEES audit

# Verificar estado de servicios (guardar en archivos)
npm run check-sqs-queue           # Guardar estado SQS → results/sqs-status.txt
npm run check-dynamodb-table      # Guardar logs DynamoDB → results/dynamodb-logs.txt

# Ver resultados guardados
npm run view-sqs-results          # Mostrar contenido de sqs-status.txt
npm run view-dynamodb-results     # Mostrar contenido de dynamodb-logs.txt

# Generar reportes completos
npm run save-audit-report         # → results/audit-system-report.txt
npm run save-sqs-status           # → results/sqs-queue-status.txt
npm run save-dynamodb-data        # → results/dynamodb-audit-logs.txt
```

### **Spring Boot REST API**
- Base URL: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Health Check: `http://localhost:8080/actuator/health`

#### Endpoints principales:
- `GET /api/employees` - Listar empleados activos (paginado)
- `POST /api/employees` - Crear empleado
- `GET /api/employees/{id}` - Obtener por ID  
- `PUT /api/employees/{id}` - Actualizar empleado
- `DELETE /api/employees/{id}` - Eliminar (soft delete)

#### Endpoints adicionales:
- `GET /api/employees/search?query=` - Buscar empleados
- `GET /api/employees/department/{dept}` - Por departamento
- `GET /api/employees/departments` - Listar departamentos
- `GET /api/employees/count` - Contar empleados activos
- `PATCH /api/employees/{id}/activate` - Activar empleado
- `PATCH /api/employees/{id}/deactivate` - Desactivar empleado

```bash
# Probar Spring Boot endpoints (sin autenticación)
curl http://localhost:8080/actuator/health

# Para endpoints protegidos, configurar JWT primero
curl -X GET http://localhost:8080/api/employees
```

### Respuesta Esperada (Audit Health)
```json
{
  "timestamp": "2025-01-09T10:00:00.000Z",
  "service": "audit-system",
  "version": "2.0.0",
  "environment": "dev",
  "status": "healthy",
  "checks": {
    "dynamodb": {
      "service": "DynamoDB",
      "status": "healthy",
      "details": {
        "tableName": "rrhh-employee_audit_logs_dev",
        "responseTime": "45ms",
        "itemCount": 150
      }
    },
    "sqs": {
      "service": "SQS",
      "status": "healthy",
      "details": {
        "messagesInQueue": 0,
        "messagesInFlight": 2
      }
    }
  }
}
```

### Respuesta Esperada (Spring Boot)
```json
{
  "success": true,
  "message": "Employees retrieved successfully",
  "data": {
    "content": [...],
    "totalElements": 3,
    "size": 10,
    "number": 0
  }
}
```

## 🔧 Comandos Útiles

### Desarrollo Audit Lambda Functions
```bash
cd lambda-functions
npm install                     # Instalar dependencias Node.js
npm run install-serverless      # Instalar Serverless Framework
npm run install-plugins         # Instalar plugins necesarios

# Testing local
node test-audit-local.js        # Test función individual
node test-multiple-audit.js     # Test procesamiento en batch

# Testing con SQS
npm run test-create-employee    # Enviar CREATE_EMPLOYEE a SQS
npm run test-update-employee    # Enviar UPDATE_EMPLOYEE a SQS
npm run test-delete-employee    # Enviar DELETE_EMPLOYEE a SQS
npm run test-get-employee       # Enviar GET_EMPLOYEE a SQS
npm run test-list-employees     # Enviar LIST_EMPLOYEES a SQS
npm run test-batch-messages     # Enviar todos los mensajes en secuencia

# Verificación de estado (guarda en archivos txt)
npm run check-sqs-queue         # Guardar estado SQS → results/sqs-status.txt
npm run check-dynamodb-table    # Guardar logs DynamoDB → results/dynamodb-logs.txt

# Ver resultados guardados
npm run view-sqs-results        # Mostrar contenido del archivo SQS
npm run view-dynamodb-results   # Mostrar contenido del archivo DynamoDB

# Reportes completos
npm run save-audit-report       # Generar reporte completo → results/audit-system-report.txt
npm run save-sqs-status         # Guardar estado SQS → results/sqs-queue-status.txt
npm run save-dynamodb-data      # Guardar logs DynamoDB → results/dynamodb-audit-logs.txt

# Deployment
npm run deploy-localstack       # Desplegar a LocalStack
npm run logs-audit              # Ver logs de Lambda
```

### Desarrollo Spring Boot
```bash
cd springboot/Employee
./gradlew build              # Compilar microservicio
./gradlew bootRun           # Ejecutar en desarrollo (puerto 8080)
./gradlew test              # Ejecutar tests
```

### Base de Datos Oracle
```bash
# Conectarse como SYSTEM (admin)
docker exec -it oracle-postular sqlplus system/TestOracle2025@XE

# Conectarse como RRHH user  
docker exec -it oracle-postular sqlplus rrhh_user/qS9GVvw6GMVJE97vj7@localhost:1521/XEPDB1

# Ver empleados en la tabla
SELECT employee_id, first_name, last_name, email, position_title, department, status FROM employees;
```

### Docker y Servicios
```bash
# Iniciar servicios
docker-compose up -d

# Ver logs
docker-compose logs oracle-postular
docker-compose logs localstack-postular

# Limpiar todo
docker-compose down -v
```

## 🔒 Características de Seguridad

### Audit Lambda Functions
- **Event Processing**: Procesamiento asíncrono de eventos SQS
- **DynamoDB Integration**: Almacenamiento seguro de logs de auditoría
- **S3 Reports**: Generación automática de reportes
- **Health Monitoring**: Monitoreo de estado del sistema
- **TTL Management**: Eliminación automática de logs antiguos
- **Batch Processing**: Procesamiento eficiente de múltiples eventos

### Spring Boot
- **Spring Security**: Autenticación y autorización  
- **JWT Tokens**: Autenticación stateless
- **Validación Bean**: Validación automática de DTOs
- **Auditoría completa**: Registro de todas las operaciones
- **XSS Protection**: Filtros de seguridad customizados
- **SQL Injection Prevention**: Validación avanzada de entrada

## 📊 Bases de Datos

### Configuración Oracle RRHH (Datos Principales)
- **Host**: localhost:1521
- **PDB**: XEPDB1  
- **Usuario**: rrhh_user
- **Contraseña**: qS9GVvw6GMVJE97vj7
- **Esquema**: RRHH

### Configuración DynamoDB (Auditoría)
- **Tabla**: `rrhh-employee_audit_logs_dev`
- **Partition Key**: `auditId`
- **Sort Key**: `timestamp`
- **GSI**: `UserIndex` (userId + timestamp)
- **TTL**: 365 días
- **Endpoint LocalStack**: http://localhost:4566

### Tabla employees
```sql
CREATE TABLE employees (
    employee_id NUMBER PRIMARY KEY,
    employee_uuid VARCHAR2(36) UNIQUE,
    first_name VARCHAR2(100) NOT NULL,
    last_name VARCHAR2(100) NOT NULL, 
    email VARCHAR2(255) UNIQUE NOT NULL,
    position_title VARCHAR2(100) NOT NULL,
    department VARCHAR2(100) NOT NULL,
    hire_date DATE DEFAULT SYSDATE,
    salary NUMBER(10,2),
    status VARCHAR2(20) DEFAULT 'ACTIVE',
    created_by VARCHAR2(100),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_by VARCHAR2(100),
    modified_date TIMESTAMP
);
```

## 🚀 Arquitectura de Despliegue

### Ambientes Disponibles
- **DEV**: Desarrollo local (Lambda + Spring Boot)
- **QA**: Testing de integración  
- **PROD**: Producción (solo Lambda por ahora)

### Estrategia Híbrida
1. **Spring Boot**: Microservicio principal para CRUD de empleados
2. **Node.js Lambda**: Sistema de auditoría especializado
3. **Oracle Database**: Almacenamiento de datos principales
4. **DynamoDB**: Logs de auditoría y eventos
5. **SQS**: Queue para comunicación asíncrona
6. **S3**: Almacenamiento de reportes y archivos

## 🤝 Tecnologías Utilizadas

### Backend
- **Node.js 20** (Lambda Auditoría)
- **Java 21** (Spring Boot CRUD)
- **AWS Lambda** + **Spring Boot 3.5**
- **JPA/Hibernate** (Spring Boot)
- **AWS SDK v3** (Lambda)

### Base de Datos  
- **Oracle Database 21c Express Edition** (Datos principales)
- **DynamoDB** (Logs de auditoría)
- **HikariCP** connection pooling (Oracle)
- **AWS SDK DynamoDB** (NoSQL)

### Cloud & DevOps
- **AWS**: API Gateway, SQS, S3
- **LocalStack**: Simulación AWS local
- **Docker Compose**: Orquestación de servicios
- **Serverless Framework**: Deploy y configuración

### Seguridad & Validación
- **Spring Security** + **JWT**
- **Bean Validation** + **XSS Protection**
- **CORS** + **Security Headers**

---

## 📝 Estado Actual

✅ **Completado**:
- Base de datos Oracle RRHH configurada y funcionando
- **Sistema de Auditoría Lambda Node.js** operativo
- Spring Boot microservice CRUD ejecutándose correctamente  
- APIs REST completas con autenticación JWT
- **DynamoDB** para logs de auditoría configurado
- **SQS** para eventos de auditoría implementado
- **Integración completa SQS entre Spring Boot y Lambda**
- **S3** para reportes de auditoría configurado
- Validación y seguridad implementadas (XSS, SQL Injection)
- **Comandos npm mejorados** para Windows con guardado en archivos txt
- **Deploy completo a LocalStack** funcional
- Postman collection actualizada

⚠️ **En desarrollo**:
- Monitoreo con CloudWatch
- Tests automatizados completos
- Documentación adicional de endpoints

---

**Desarrollado para demostrar capacidades en:**
- **Arquitectura híbrida serverless y microservicios**
- **Node.js 20** (Lambda) + **Java 21** (Spring Boot)
- **Multi-database**: Oracle + DynamoDB
- **Event-driven architecture** con SQS
- **Auditoría completa** con reportes automáticos
- **Seguridad JWT** y validación robusta
- **DevOps con Docker y LocalStack**
- **Monitoreo y observabilidad**