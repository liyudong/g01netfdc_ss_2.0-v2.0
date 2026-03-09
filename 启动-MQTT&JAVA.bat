@echo off
title ——启动MQTT服务 ——启动java web服务 starting......
color 3E
echo 启动MQTT......

start /b .\emqx\bin\emqx start
echo 启动java web......
cd d:\java-webserver\
start /min javaw -jar -Dloader.path=.,resources,lib  data-admin.jar
echo .
echo ------------ 启动成功 --------------
echo .
echo ------------ 启动成功 --------------
echo .
echo ------------ 启动成功 --------------
echo .
echo ------------ 启动成功 --------------
echo .
timeout /t 6

taskkill -f -im cmd.exe && exit