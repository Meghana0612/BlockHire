@echo off
title BlockHire Launcher

set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.7.6-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"

echo ==========================================
echo          BLOCKHIRE STARTING
echo ==========================================
echo.

echo [1/4] Starting MySQL...
net start MySQL80 >nul 2>&1
echo MySQL ready.
echo.

echo [2/4] Starting IPFS...
start "BlockHire IPFS" cmd /k "cd /d C:\Users\megha\Apps\kubo_v0.43.0\kubo && ipfs.exe daemon"
timeout /t 5 /nobreak >nul

echo [3/4] Starting Backend...
start "BlockHire Backend" cmd /k "set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.7.6-hotspot&& set PATH=C:\Program Files\Eclipse Adoptium\jdk-21.0.7.6-hotspot\bin;%%PATH%%&& cd /d C:\Users\megha\Downloads\BlockhireBackend\blockhire-backend&& mvnw.cmd spring-boot:run"
timeout /t 20 /nobreak >nul

echo [4/4] Starting Desktop...
start "BlockHire Desktop" cmd /k "set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.7.6-hotspot&& set PATH=C:\Program Files\Eclipse Adoptium\jdk-21.0.7.6-hotspot\bin;%%PATH%%&& cd /d C:\Users\megha\Downloads\BlockhireBackend\BlockHireDesktop&& mvnw.cmd javafx:run"

echo.
echo BlockHire is starting...
exit