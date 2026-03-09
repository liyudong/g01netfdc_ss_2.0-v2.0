@echo off
title ——关闭MQTT服务 ——关闭emq.x服务 stop......
color 3E
echo 关闭MQTT......
start /b .\emqx\bin\emqx stop 
echo 关闭java web服务......
taskkill -f -t -im javaw.exe
echo .
echo ------------关闭成功!-------------------- 
echo .
echo ------------关闭成功!-------------------- 
echo .
echo ------------关闭成功!-------------------- 
echo .
echo ------------关闭成功!-------------------- 
echo .

timeout /t 5

taskkill -f -t -im cmd.exe && exit