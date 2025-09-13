@echo off
echo ========================================
echo Construyendo y ejecutando aplicación
echo ========================================

echo Construyendo aplicación...
call mvn clean package -DskipTests

if %ERRORLEVEL% NEQ 0 (
    echo Error en la construcción
    pause
    exit /b 1
)

echo Ejecutando aplicación...
java -jar target/auth-service-1.0.0.jar

pause