@echo off
chcp 65001 > nul

start "Server" cmd /k "java -jar server\target\server-0.0.1-SNAPSHOT.jar"
