@echo off
chcp 65001 >nul
cd /d "%~dp0"
title Urna Cidada
if not exist target\UrnaCidada.jar (
  echo Compilando o projeto pela primeira vez, aguarde...
  call mvn -q clean package
  if errorlevel 1 (
    echo.
    echo Falha ao compilar. Confira se o JDK 17+ e o Maven estao instalados.
    pause
    exit /b 1
  )
)
java -jar target\UrnaCidada.jar %*
if errorlevel 1 pause
