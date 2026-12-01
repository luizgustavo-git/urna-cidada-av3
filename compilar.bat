@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo Recompilando a Urna Cidada...
call mvn -q clean package
if errorlevel 1 ( pause & exit /b 1 )
echo Pronto: target\UrnaCidada.jar
pause
