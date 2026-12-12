@echo off
cd /d "%~dp0"
call gradlew.bat build
echo.
echo If it says BUILD SUCCESSFUL, the mod is in build\libs
pause
