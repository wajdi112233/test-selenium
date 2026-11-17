@echo off
REM Lance la suite complete et genere le rapport. Double-clic ou : run-tests.bat [-Dheadless=true]
cd /d "%~dp0"
mvn clean test %*
echo.
echo Rapport : reports\rapport-execution.html
if exist reports\rapport-execution.html start "" reports\rapport-execution.html
pause
