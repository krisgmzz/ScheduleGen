@echo off
setlocal

for %%I in ("%~dp0.") do set "PROJECT_DIR=%%~fI"
set "BUILD_DIR=%PROJECT_DIR%\build"
set "CLASSES_DIR=%BUILD_DIR%\classes"
set "JAR_PATH=%BUILD_DIR%\ScheduleGen.jar"

if not exist "%CLASSES_DIR%" mkdir "%CLASSES_DIR%"
javac -encoding UTF-8 -sourcepath "%PROJECT_DIR%" -d "%CLASSES_DIR%" "%PROJECT_DIR%\app\Main.java"
if errorlevel 1 exit /b 1

jar --create --file "%JAR_PATH%" --main-class app.Main -C "%CLASSES_DIR%" .
if errorlevel 1 exit /b 1

echo JAR creado: %JAR_PATH%
