# Employee Management Service

Sistema completo de gestión de empleados desarrollado con Spring Boot 3, Java 21, que incluye CRUD completo, auditoría con AWS SQS, seguridad JWT, y despliegue en contenedores.

## 🚀 Características

### Funcionalidades Principales
- ✅ CRUD completo de empleados
- ✅ Gestión de departamentos
- ✅ Validaciones robustas (XSS, SQL Injection)
- ✅ Auditoría automática con AWS SQS
- ✅ Autenticación y autorización JWT
- ✅ Multi-ambiente (dev, qa, prd)
- ✅ Documentación automática con Swagger
- ✅ Métricas y monitoreo con Actuator
- ✅ Cache distribuido
- ✅ Despliegue en contenedores Docker

### Seguridad
- 🔒 JWT Token Authentication
- 🔒 XSS Protection con filtros personalizados
- 🔒 Validación de esquemas contra inyecciones
- 🔒 Headers de seguridad HTTP
- 🔒 CORS configurado por ambiente
- 🔒 Encriptación de contraseñas BCrypt

### Auditoría
- 📋 Eventos de auditoría automáticos (CRUD)
- 📋 Integración con AWS SQS
- 📋 Tracking de IP, usuario y timestamps
- 📋 Metadatos de transacciones

## 🏗️ Arquitectura

```
src/main/java/com/app/employee/
├── config/           # Configuraciones (AWS, DB, Seguridad)
├── controller/       # Controladores REST
├── dto/             # DTOs de request/response
├── entity/          # Entidades JPA
├── exception/       # Excepciones personalizadas
├── mapper/          # Mappers MapStruct
├── repository/      # Repositorios JPA
├── security/        # Configuración JWT y filtros
├── service/         # Lógica de negocio
├── utils/           # Utilidades
└── validation/      # Validadores personalizados
```

## 🛠️ Tecnologías

- **Java 21** - LTS Version
- **Spring Boot 3.2.1** - Framework principal
- **Spring Security** - Autenticación y autorización
- **Spring Data JPA** - Persistencia de datos
- **Hibernate** - ORM
- **Oracle Database** - Base de datos
- **Flyway** - Migraciones de BD
- **AWS SDK** - Integración con servicios AWS
- **MapStruct** - Mapeo de objetos
- **Lombok** - Reducción de código boilerplate
- **JWT** - Tokens de autenticación
- **Docker** - Contenedorización
- **Gradle** - Gestión de dependencias

## 🚀 Inicio Rápido

### Prerrequisitos
- Java 21+
- Docker y Docker Compose
- Gradle 8+

### 1. Clonar el repositorio
```bash
git clone <repository-url>
cd springboot/Employee
```

### 2. Configurar variables de entorno
```bash
export SPRING_PROFILES_ACTIVE=dev
export JWT_SECRET=your-secret-key
```

### 3. Iniciar servicios con Docker
```bash
docker-compose up -d
```

### 4. Construir y ejecutar la aplicación
```bash
./gradlew build
./gradlew bootRun
```

### 5. Verificar el funcionamiento
```bash
curl http://localhost:8080/actuator/health
```

## 🔧 Configuración por Ambientes

### Development (dev)
- Base de datos: Oracle local (localhost:1521)
- AWS: LocalStack (localhost:4566)
- JWT: Clave de desarrollo
- Logs: DEBUG level

### QA (qa)
- Base de datos: Oracle QA
- AWS: Servicios reales con credenciales limitadas
- JWT: Clave de QA
- Logs: INFO level

### Production (prd)
- Base de datos: Oracle producción
- AWS: Servicios reales con credenciales completas
- JWT: Clave segura desde variables de entorno
- Logs: WARN level

## 📚 Documentación API

### Swagger UI
```
http://localhost:8080/swagger-ui.html
```

### Endpoints Principales

#### Autenticación
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/refresh` - Renovar token

#### Empleados
- `GET /api/employees` - Listar empleados (paginado)
- `GET /api/employees/{id}` - Obtener empleado por ID
- `POST /api/employees` - Crear empleado
- `PUT /api/employees/{id}` - Actualizar empleado
- `DELETE /api/employees/{id}` - Eliminar empleado
- `PATCH /api/employees/{id}/activate` - Activar empleado
- `PATCH /api/employees/{id}/deactivate` - Desactivar empleado
- `GET /api/employees/search?query=` - Buscar empleados
- `GET /api/employees/department/{id}` - Empleados por departamento

## 🔒 Seguridad

### Autenticación JWT
```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# Usar token en requests
curl -X GET http://localhost:8080/api/employees \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### Roles y Permisos
- `ADMIN`: Acceso completo (CRUD)
- `USER`: Solo lectura

## 📊 Monitoreo y Métricas

### Actuator Endpoints
- `/actuator/health` - Estado de la aplicación
- `/actuator/metrics` - Métricas de la aplicación
- `/actuator/prometheus` - Métricas para Prometheus

### Logs
```bash
# Ver logs en desarrollo
docker-compose logs -f employee-service

# Logs en producción
tail -f /var/log/employee-service/app.log
```

## 🐳 Despliegue Docker

### Desarrollo Local
```bash
docker-compose up -d
```

### Despliegue en ECS (LocalStack)
```bash
# Linux/Mac
./scripts/ecs/deploy-to-ecs.sh

# Windows
scripts/ecs/deploy-to-ecs.bat
```

### Build manual
```bash
docker build -t employee-service:latest .
docker run -p 8080:8080 employee-service:latest
```

## 🗄️ Base de Datos

### Migraciones Flyway
Las migraciones se ejecutan automáticamente al iniciar la aplicación:

- `V1__Create_departments_table.sql` - Tabla de departamentos
- `V2__Create_employees_table.sql` - Tabla de empleados
- `V3__Create_employee_skills_table.sql` - Tabla de habilidades

### Conexión Oracle
```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@localhost:1521:XE
    username: system
    password: TestOracle2025
```

## 🔍 Auditoría

### Eventos Auditados
- Creación de empleados
- Actualización de empleados
- Eliminación de empleados
- Consultas de empleados
- Errores de sistema

### Configuración SQS
```yaml
aws:
  sqs:
    audit-queue-url: http://localhost:4566/000000000000/rrhh-employee-audit-queue-dev
```

## 🧪 Testing

### Ejecutar tests
```bash
./gradlew test
```

### Tests de integración
```bash
./gradlew integrationTest
```

## 🚨 Troubleshooting

### Problemas Comunes

#### 1. Error de conexión Oracle
```bash
# Verificar que Oracle esté ejecutándose
docker ps | grep oracle

# Verificar logs
docker logs oracle-db
```

#### 2. Error de conexión AWS
```bash
# Verificar LocalStack
curl http://localhost:4566/health

# Verificar logs
docker logs localstack
```

#### 3. Error de autenticación JWT
```bash
# Verificar configuración de JWT secret
echo $JWT_SECRET
```

## 📝 Contribución

1. Fork el proyecto
2. Crear una rama para la feature (`git checkout -b feature/amazing-feature`)
3. Commit los cambios (`git commit -m 'Add amazing feature'`)
4. Push a la rama (`git push origin feature/amazing-feature`)
5. Abrir un Pull Request

## 📄 Licencia

Este proyecto está licenciado bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.

## 👥 Equipo

- **Backend**: Spring Boot + Java 21
- **Database**: Oracle Database
- **Cloud**: AWS (SQS, SSM, ECS)
- **DevOps**: Docker, Docker Compose

## 📞 Soporte

Para soporte técnico, crear un issue en el repositorio o contactar al equipo de desarrollo.

---

⭐ Si este proyecto te fue útil, no olvides darle una estrella en GitHub!