@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>nul || (echo JDK 21 required. & exit /b 1)
where jar >nul 2>nul || (echo JDK jar tool required. & exit /b 1)
if not exist build mkdir build
javac --release 21 -encoding UTF-8 -d build EverwynPlayer.java PlayerPack.java MiniJson.java
if errorlevel 1 exit /b 1
jar --create --file Everwyn-Player.jar --main-class EverwynPlayer -C build .
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -jar Everwyn-Player.jar --self-test
