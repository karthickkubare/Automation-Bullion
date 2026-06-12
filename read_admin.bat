@echo off
setlocal enabledelayedexpansion
set cp=
for /f "delims=" %%a in (run.cp) do set cp=%%a
set cp=!cp!;C:\Users\Logimax\.m2\repository\org\apache\xmlbeans\xmlbeans\5.2.1\xmlbeans-5.2.1.jar;C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar;C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar;.
javac -cp "!cp!" ReadAdminInfo.java
java -cp "!cp!" ReadAdminInfo
