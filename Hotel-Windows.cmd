@echo off
setlocal
cd /d "%~dp0" || exit /b 1
set "DRIVER=%MYSQL_CONNECTOR_JAR%"
if not defined DRIVER set "DRIVER=%~dp0..\mysql-connector-j.jar"
if not exist "%DRIVER%" set "DRIVER=%USERPROFILE%\Downloads\mysql-connector-j-9.4.0\mysql-connector-j-9.4.0\mysql-connector-j-9.4.0.jar"
if not exist "%DRIVER%" (
  echo Set MYSQL_CONNECTOR_JAR to your trusted MySQL Connector/J jar and retry.
  pause
  exit /b 1
)
echo Use JDK 17 or later. Verify the driver path before continuing.
echo "%DRIVER%"
choice /C YN /M "Use this driver"
if errorlevel 2 exit /b 1
javac -encoding UTF-8 AdminDashboard.java Database.java HotelApp.java LocalHotel.java LoginSystem.java Passwords.java StaffManagementSystem.java
if errorlevel 1 goto failed
choice /C SLQ /M "S for local setup and password rotation, L for login, Q to quit"
if errorlevel 3 exit /b 0
if errorlevel 2 goto login
java -cp ".;%DRIVER%" LocalHotel setup
if errorlevel 1 goto failed
pause
exit /b 0
:login
java -cp ".;%DRIVER%" LocalHotel
if errorlevel 1 goto failed
exit /b 0
:failed
echo Setup or launch stopped. Check JDK, MySQL service and Connector/J.
pause
exit /b 1
