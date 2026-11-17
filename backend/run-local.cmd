@echo off
setlocal
powershell.exe -NoProfile -Command "if (Test-NetConnection 127.0.0.1 -Port 5432 -InformationLevel Quiet) { exit 0 } else { exit 1 }" >nul 2>&1
if errorlevel 1 (
  docker info >nul 2>&1
  if errorlevel 1 (
    echo [ERROR] PostgreSQL is not running and Docker Desktop is closed.
    echo [ACTION] Open Docker Desktop, wait until it is ready, then run this command again.
    exit /b 1
  )
  echo [INFO] Starting the local PostgreSQL database...
  docker compose -f "%~dp0compose.yml" up -d --wait
  if errorlevel 1 exit /b %ERRORLEVEL%
)
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0run-local.ps1"
exit /b %ERRORLEVEL%
