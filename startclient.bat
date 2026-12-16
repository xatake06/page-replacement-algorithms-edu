@echo off
chcp 65001 > nul

start "Client" cmd /k "java -jar client\target\client-0.0.1-SNAPSHOT.jar"
