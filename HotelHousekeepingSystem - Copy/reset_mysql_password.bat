@echo off
echo Resetting MySQL Root Password to admin123...
net stop MySQL80
echo ALTER USER 'root'@'localhost' IDENTIFIED BY 'admin123'; > "%~dp0mysql-init.txt"
start "" /B "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld.exe" --defaults-file="C:\ProgramData\MySQL\MySQL Server 8.0\my.ini" --init-file="%~dp0mysql-init.txt" --console
echo Waiting for reset...
timeout /t 10
taskkill /F /IM mysqld.exe
net start MySQL80
del "%~dp0mysql-init.txt"
echo Done! Please update database.properties with password admin123 and run your app.
pause
