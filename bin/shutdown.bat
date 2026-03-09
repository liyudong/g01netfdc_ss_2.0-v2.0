@echo off
REM 获取Java进程ID
for /f "tokens=1" %%a in ('jps -l ^| find "data-admin"') do set "PID=%%a"
echo 关闭的进程ID为 %PID%
taskkill /F /PID  %PID%

@echo off
set "current_directory=%cd%"
set "activemq_home=%current_directory%\apache-activemq-5.18.3"

echo 关闭 ActiveMQ...
call "%activemq_home%\bin\activemq-admin" stop

echo ActiveMQ 已关闭。
