@echo off
rem Launches the IAg Development Kit editor (IDE) on Windows.
rem Usage: scripts\run-editor.bat
rem Uses %JAVA_HOME%\bin\java.exe if JAVA_HOME is set, otherwise java from PATH
rem (JDK 17 or later).
setlocal
set "ROOT_DIR=%~dp0.."
set "EDITOR_DIR=%ROOT_DIR%\editor"

if not exist "%EDITOR_DIR%\lib\ingeniaseditor.jar" (
    echo Error: %EDITOR_DIR%\lib\ingeniaseditor.jar not found. Build it first with: gradlew.bat compile
    pause
    exit /b 1
)

if defined JAVA_HOME (
    set "JAVA=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA=java"
)
"%JAVA%" -version >nul 2>&1
if errorlevel 1 (
    echo Error: no Java runtime found. Install a JDK 17 or later or set JAVA_HOME.
    pause
    exit /b 1
)

rem The editor loads modules from ext\ and configuration relative to editor\.
rem ingeniaseditor.jar goes first: it overrides some org.jgraph classes of jgraph.jar.
cd /d "%EDITOR_DIR%"
"%JAVA%" -Xmx300m --enable-native-access=ALL-UNNAMED -cp "lib\ingeniaseditor.jar;lib\*;lib\commons-codec\*" ingenias.editor.IDE %*
if errorlevel 1 pause
