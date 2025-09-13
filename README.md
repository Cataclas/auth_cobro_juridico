# Sistema de Autenticación y Autorización - Cobro Jurídico

## Descripción
Microservicio de autenticación y autorización para el sistema de gestión de casos legales con abogados externos.

## Arquitectura y Principios

### Arquitectura Hexagonal
- **Dominio**: Entidades de negocio y reglas de dominio
- **Aplicación**: Casos de uso y servicios de aplicación
- **Infraestructura**: Adaptadores para BD, APIs externas, etc.
- **Presentación**: Controladores REST y DTOs

### Principios SOLID
- **S**: Single Responsibility - Cada clase tiene una única responsabilidad
- **O**: Open/Closed - Abierto para extensión, cerrado para modificación
- **L**: Liskov Substitution - Las subclases deben ser sustituibles por sus clases base
- **I**: Interface Segregation - Interfaces específicas mejor que una general
- **D**: Dependency Inversion - Depender de abstracciones, no de concreciones

### Buenas Prácticas
- Inyección de dependencias
- Manejo centralizado de excepciones
- Logging estructurado
- Validación de entrada
- Documentación con Swagger/OpenAPI
- Pruebas unitarias con cobertura ≥90%
- Análisis de código estático

## Funcionalidades

### Core Features
1. **Gestión de Usuarios**
   - Creación de usuarios por administrador
   - Generación automática de contraseña temporal
   - Envío de credenciales por correo

2. **Autenticación**
   - Login con correo y contraseña
   - Cambio obligatorio de contraseña en primer acceso
   - Recuperación de contraseña

3. **Autorización**
   - Validación de tokens JWT
   - Control de acceso basado en roles y permisos
   - Refresh tokens

4. **Seguridad**
   - Encriptación de contraseñas con BCrypt
   - Tokens JWT con expiración
   - Bloqueo de usuarios por intentos fallidos
   - Auditoría de accesos

## Configuración

### Variables de Entorno
```properties
# Base de datos
DB_URL=jdbc:oracle:thin:@localhost:1521:XE
DB_USERNAME=${DB_USERNAME}
DB_PASSWORD=${DB_PASSWORD}

# JWT
JWT_SECRET=${JWT_SECRET}
JWT_EXPIRATION=${JWT_EXPIRATION:3600000}
JWT_REFRESH_EXPIRATION=${JWT_REFRESH_EXPIRATION:86400000}

# APIs Externas
OTP_SERVICE_URL=${OTP_SERVICE_URL:http://localhost:8081}
EMAIL_SERVICE_URL=${EMAIL_SERVICE_URL:http://localhost:8082}

# Seguridad
MAX_LOGIN_ATTEMPTS=${MAX_LOGIN_ATTEMPTS:3}
PASSWORD_MIN_LENGTH=${PASSWORD_MIN_LENGTH:8}
```

### Parámetros de Sistema (Tabla parametros)
- `AUTH.MAX_LOGIN_ATTEMPTS`: Máximo intentos de login
- `AUTH.PASSWORD_EXPIRATION_DAYS`: Días para expiración de contraseña
- `AUTH.TOKEN_EXPIRATION_MINUTES`: Minutos de expiración del token
- `EMAIL.TEMPLATE_NEW_USER`: Plantilla de correo para nuevo usuario
- `EMAIL.TEMPLATE_PASSWORD_RESET`: Plantilla de recuperación de contraseña

## Estructura del Proyecto

```
auth_cobro_juridico/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── cobrojuridico/
│   │   │           └── auth/
│   │   │               ├── domain/          # Entidades y reglas de negocio
│   │   │               │   ├── entities/
│   │   │               │   ├── repositories/
│   │   │               │   └── services/
│   │   │               ├── application/     # Casos de uso
│   │   │               │   ├── usecases/
│   │   │               │   ├── dtos/
│   │   │               │   └── ports/
│   │   │               ├── infrastructure/  # Adaptadores
│   │   │               │   ├── persistence/
│   │   │               │   ├── external/
│   │   │               │   └── config/
│   │   │               └── presentation/    # Controladores
│   │   │                   ├── controllers/
│   │   │                   ├── dtos/
│   │   │                   └── config/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── logback-spring.xml
│   └── test/
│       └── java/
└── pom.xml
```

## APIs Integradas

### Service OTP Mail
- **URL**: `http://localhost:8081` (desarrollo)
- **Funcionalidad**: Generación y validación de códigos OTP
- **Uso**: Recuperación de contraseña

### Service Email
- **URL**: `http://localhost:8082` (desarrollo)  
- **Funcionalidad**: Envío de correos electrónicos
- **Uso**: Notificaciones de usuario, recuperación de contraseña

## Endpoints Principales

### Autenticación
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/refresh` - Renovar token
- `POST /api/auth/logout` - Cerrar sesión
- `POST /api/auth/change-password` - Cambiar contraseña
- `POST /api/auth/forgot-password` - Recuperar contraseña
- `POST /api/auth/reset-password` - Restablecer contraseña

### Gestión de Usuarios (Admin)
- `POST /api/users` - Crear usuario
- `GET /api/users` - Listar usuarios
- `PUT /api/users/{id}` - Actualizar usuario
- `DELETE /api/users/{id}` - Desactivar usuario

### Validación y Autorización
- `GET /api/auth/validate` - Validar token
- `GET /api/auth/permissions` - Obtener permisos del usuario

## Tecnologías

- **Framework**: Spring Boot 3.x
- **Seguridad**: Spring Security 6.x
- **Base de Datos**: Oracle Database
- **ORM**: Spring Data JPA
- **Documentación**: SpringDoc OpenAPI 3
- **Testing**: JUnit 5, Mockito, TestContainers
- **Análisis de Código**: SonarQube, SpotBugs
- **Build**: Maven

## Plan de Desarrollo

### Fase 1: Configuración Base
1. Configuración del proyecto Spring Boot
2. Configuración de base de datos
3. Configuración de seguridad básica
4. Configuración de documentación (Swagger)

### Fase 2: Dominio y Entidades
1. Entidades de dominio (Usuario, Rol, Permiso)
2. Repositorios y servicios de dominio
3. Validaciones de negocio

### Fase 3: Casos de Uso
1. Autenticación (login, logout)
2. Gestión de usuarios
3. Autorización y permisos

### Fase 4: Infraestructura
1. Adaptadores de persistencia
2. Integración con APIs externas
3. Configuración de JWT

### Fase 5: Presentación
1. Controladores REST
2. DTOs y mappers
3. Manejo de excepciones

### Fase 6: Testing y Calidad
1. Pruebas unitarias
2. Pruebas de integración
3. Análisis de código estático
4. Documentación final

## Comandos Útiles

```bash
# Ejecutar aplicación
mvn spring-boot:run

# Ejecutar tests
mvn test

# Generar reporte de cobertura
mvn jacoco:report

# Análisis de código estático
mvn sonar:sonar

# Construir aplicación
mvn clean package
```

## Notas de Desarrollo

- Usar UUIDs para todas las claves primarias
- Implementar auditoría en todas las entidades
- Validar entrada en todos los endpoints
- Manejar excepciones de forma centralizada
- Usar variables de entorno para configuración sensible
- Mantener cobertura de pruebas ≥90%