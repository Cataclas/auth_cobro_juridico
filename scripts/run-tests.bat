@echo off
echo ========================================
echo Ejecutando pruebas unitarias
echo ========================================

echo Limpiando proyecto...
call mvn clean

echo Ejecutando tests...
call mvn test

echo Generando reporte de cobertura...
call mvn jacoco:report

echo Ejecutando análisis de código estático...
call mvn checkstyle:check
call mvn spotbugs:check

echo ========================================
echo Pruebas completadas
echo ========================================
echo Reporte de cobertura: target/site/jacoco/index.html
echo Reporte de Checkstyle: target/checkstyle-result.xml
echo Reporte de SpotBugs: target/spotbugsXml.xml
echo ========================================

pause