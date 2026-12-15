@echo off
setlocal
set "DB_URL=jdbc:postgresql://localhost:5433/maquina_cafe"
call mvn spring-boot:run
