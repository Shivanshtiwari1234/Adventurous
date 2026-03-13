@echo off
setlocal

javac ^
-cp lib\* ^
-d out ^
src\*.java

if errorlevel 1 (
    echo BUILD FAILED
    pause
    exit /b
)

echo BUILD SUCCESS
pause
