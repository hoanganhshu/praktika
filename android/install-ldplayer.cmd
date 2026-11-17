@echo off
setlocal
set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=adb"
%ADB% reverse tcp:8080 tcp:8080
%ADB% install -r "%~dp0app\build\outputs\apk\debug\app-debug.apk"
