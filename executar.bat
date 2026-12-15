@echo off
setlocal
call docker compose up -d
if errorlevel 1 exit /b %errorlevel%
call mvn spring-boot:run
