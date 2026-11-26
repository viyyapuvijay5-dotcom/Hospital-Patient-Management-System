@echo off
cd /d "%~dp0"
"C:\Program Files\Java\jdk-21.0.12.1\bin\javac.exe" -cp ".;mysql-connector-j-26.7.0.jar" HospitalDashboard.java HospitalGUI.java
if errorlevel 1 pause
java -cp ".;mysql-connector-j-26.7.0.jar" HospitalDashboard
pause