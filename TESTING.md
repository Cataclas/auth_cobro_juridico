# Guía de Testing - Auth Service

## Cobertura de Pruebas

### Objetivo: ≥90% de cobertura

### Pruebas Implementadas

#### 1. Casos de Uso (Application Layer)
- ✅ `LoginUseCaseTest` - Autenticación de usuarios
- ✅ `CreateUserUseCaseTest` - Creación de usuarios
- Cobertura: Casos de éxito y error, validaciones de negocio

#### 2. Entidades de Dominio
- ✅ `UsuarioTest` - Lógica de negocio de usuarios
- Cobertura: Métodos de dominio, validaciones, estados

#### 3. Servicios de Infraestructura
- ✅ `JwtTokenServiceTest` - Generación y validación de tokens
- ✅ `BCryptPasswordServiceTest` - Manejo de contraseñas
- Cobertura: Funcionalidades core de seguridad

#### 4. Repositorios
- ✅ `UsuarioRepositoryImplTest` - Adaptadores de persistencia
- Cobertura: Operaciones CRUD, filtros, validaciones

#### 5. Controladores REST
- ✅ `AuthControllerTest` - Endpoints de autenticación
- Cobertura: Casos HTTP, validaciones, respuestas

## Ejecutar Pruebas

### Comando Maven
```bash
# Ejecutar todas las pruebas
mvn test

# Generar reporte de cobertura
mvn jacoco:report

# Ver reporte
target/site/jacoco/index.html
```

### Script Windows
```bash
# Ejecutar script completo
scripts/run-tests.bat
```

## Análisis de Código Estático

### Herramientas Configuradas

#### 1. JaCoCo (Cobertura)
- Umbral mínimo: 90%
- Exclusiones: DTOs, configuración, entidades
- Reporte: `target/site/jacoco/`

#### 2. Checkstyle (Estilo de código)
- Configuración: `checkstyle.xml`
- Reglas: Naming, imports, whitespace, etc.
- Comando: `mvn checkstyle:check`

#### 3. SpotBugs (Detección de bugs)
- Nivel: Max effort, Low threshold
- Formato: XML output
- Comando: `mvn spotbugs:check`

#### 4. SonarQube (Calidad integral)
- Configuración: `sonar-project.properties`
- Métricas: Cobertura, duplicación, complejidad
- Comando: `mvn sonar:sonar`

## Configuración de Test

### Perfil de Test
- Base de datos: H2 en memoria
- Configuración: `application-test.yml`
- Mocks: Servicios externos

### TestContainers (Opcional)
- Oracle XE para tests de integración
- Configuración automática de BD

## Tipos de Pruebas

### 1. Unitarias
- Clases individuales
- Mocks para dependencias
- Rápidas y aisladas

### 2. Integración
- Contexto Spring completo
- Base de datos real
- APIs externas mockeadas

### 3. End-to-End
- Flujos completos
- Todos los componentes
- Datos reales

## Métricas de Calidad

### Cobertura por Capa
- Domain: ≥95%
- Application: ≥90%
- Infrastructure: ≥85%
- Presentation: ≥80%

### Indicadores SonarQube
- Bugs: 0
- Vulnerabilidades: 0
- Code Smells: <10
- Duplicación: <3%
- Complejidad ciclomática: <10

## CI/CD Pipeline

### GitHub Actions
- Ejecución automática en push/PR
- Tests + análisis estático
- Reportes de cobertura
- Build de artefactos

### Comandos Útiles

```bash
# Solo tests unitarios
mvn test -Dtest="**/*Test"

# Solo tests de integración  
mvn test -Dtest="**/*IT"

# Test específico
mvn test -Dtest="LoginUseCaseTest"

# Con perfil específico
mvn test -Dspring.profiles.active=test

# Generar todos los reportes
mvn clean verify
```

## Buenas Prácticas

### Naming
- Tests: `ClassNameTest`
- Métodos: `methodName_scenario_expectedResult`
- Datos: Descriptivos y realistas

### Estructura
- Arrange/Act/Assert
- Given/When/Then
- Setup común en @BeforeEach

### Cobertura
- Casos felices y de error
- Validaciones de entrada
- Lógica de negocio completa
- Manejo de excepciones