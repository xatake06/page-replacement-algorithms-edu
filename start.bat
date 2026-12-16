@echo off
chcp 65001 > nul

start "Server" cmd /k "java -jar server\target\server-0.0.1-SNAPSHOT.jar"
start "Client" cmd /k "java -jar client\target\client-0.0.1-SNAPSHOT.jar"
