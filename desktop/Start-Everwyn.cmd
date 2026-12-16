@echo off
setlocal
cd /d "%~dp0"
set "CSC=%SystemRoot%\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
if not exist "%CSC%" set "CSC=%SystemRoot%\Microsoft.NET\Framework\v4.0.30319\csc.exe"
if not exist "%CSC%" (
  echo Windows .NET Framework 4.5+ compiler not found.
  echo Install Java 21 x64 manually from https://adoptium.net/ and run:
  echo java -jar Everwyn-Player.jar
  pause
  exit /b 1
)
"%CSC%" /nologo /target:exe /platform:anycpu /optimize+ /out:"%~dp0Everwyn-Java-Bootstrap.exe" /r:System.Web.Extensions.dll /r:System.IO.Compression.dll /r:System.IO.Compression.FileSystem.dll "%~dp0JavaBootstrap.cs"
if errorlevel 1 (
  echo Could not build bootstrap. See README-RU.txt.
  pause
  exit /b 1
)
"%~dp0Everwyn-Java-Bootstrap.exe" %*
if errorlevel 1 pause
