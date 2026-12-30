@echo off
cd /d "%~dp0"
call gradlew.bat build
if errorlevel 1 (echo. & echo BUILD FAILED - copy the error text above) else (echo. & echo Done. Your mod is build\libs\totemrush-1.0.0.jar)
pause
