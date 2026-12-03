@echo off
rem Creates a new empty INGENIAS IAF agent project on Windows.
rem Usage: scripts\create-iaf-project.bat <project-dir>
rem <project-dir> may be absolute or relative to the current directory.
setlocal
if "%~1"=="" (
    echo Usage: %~nx0 ^<project-dir^>
    exit /b 1
)
set "PROJECT_DIR=%~f1"
cd /d "%~dp0.."
call gradlew.bat create "-PmainP=%PROJECT_DIR%"
