@echo off
echo Compiling Java files...
javac AdmissionsEngine.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b
)

echo Running project...
java AdmissionsEngine

echo.
echo Program finished.
pause
