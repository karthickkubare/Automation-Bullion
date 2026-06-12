@echo off
setlocal

REM ===========================================================================
REM  mobile_run.bat - Compile and Run Mobile Responsive Framework
REM  Usage:
REM    mobile_run.bat trade    -> Bullion Trade (Bullion1.xlsx)
REM    mobile_run.bat lite     -> Bullion Lite  (Bullion2.xlsx)
REM    mobile_run.bat          -> prompts for selection
REM ===========================================================================

set BASE=D:\work practise\trade
set SRC=%BASE%\src\main\java
set OUT=%BASE%\target\classes
set RES=%BASE%\src\main\resources

REM -- Classpath (same jars as compile_and_run.bat) -----------------
set CP=C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-api\4.25.0\selenium-api-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-chrome-driver\4.25.0\selenium-chrome-driver-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-chromium-driver\4.25.0\selenium-chromium-driver-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-support\4.25.0\selenium-support-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-remote-driver\4.25.0\selenium-remote-driver-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-http\4.25.0\selenium-http-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-json\4.25.0\selenium-json-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-manager\4.25.0\selenium-manager-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-os\4.25.0\selenium-os-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-edge-driver\4.25.0\selenium-edge-driver-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-firefox-driver\4.25.0\selenium-firefox-driver-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-devtools-v127\4.25.0\selenium-devtools-v127-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-devtools-v128\4.25.0\selenium-devtools-v128-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-devtools-v129\4.25.0\selenium-devtools-v129-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\seleniumhq\selenium\selenium-devtools-v85\4.25.0\selenium-devtools-v85-4.25.0.jar;C:\Users\Logimax\.m2\repository\org\apache\poi\poi\5.4.1\poi-5.4.1.jar;C:\Users\Logimax\.m2\repository\org\apache\poi\poi-ooxml\5.3.0\poi-ooxml-5.3.0.jar;C:\Users\Logimax\.m2\repository\org\apache\poi\poi-ooxml-lite\5.3.0\poi-ooxml-lite-5.3.0.jar;C:\Users\Logimax\.m2\repository\io\github\bonigarcia\webdrivermanager\6.3.2\webdrivermanager-6.3.2.jar;C:\Users\Logimax\.m2\repository\com\aventstack\extentreports\5.1.1\extentreports-5.1.1.jar;C:\Users\Logimax\.m2\repository\com\fasterxml\jackson\core\jackson-databind\2.19.2\jackson-databind-2.19.2.jar;C:\Users\Logimax\.m2\repository\com\fasterxml\jackson\core\jackson-annotations\2.19.2\jackson-annotations-2.19.2.jar;C:\Users\Logimax\.m2\repository\com\fasterxml\jackson\core\jackson-core\2.19.2\jackson-core-2.19.2.jar;C:\Users\Logimax\.m2\repository\com\fasterxml\jackson\dataformat\jackson-dataformat-yaml\2.19.2\jackson-dataformat-yaml-2.19.2.jar;C:\Users\Logimax\.m2\repository\org\slf4j\slf4j-api\2.0.12\slf4j-api-2.0.12.jar;C:\Users\Logimax\.m2\repository\org\slf4j\slf4j-nop\2.0.13\slf4j-nop-2.0.13.jar;C:\Users\Logimax\.m2\repository\commons-codec\commons-codec\1.19.0\commons-codec-1.19.0.jar;C:\Users\Logimax\.m2\repository\commons-io\commons-io\2.18.0\commons-io-2.18.0.jar;C:\Users\Logimax\.m2\repository\org\apache\commons\commons-collections4\4.4\commons-collections4-4.4.jar;C:\Users\Logimax\.m2\repository\org\apache\commons\commons-compress\1.28.0\commons-compress-1.28.0.jar;C:\Users\Logimax\.m2\repository\org\apache\commons\commons-exec\1.4.0\commons-exec-1.4.0.jar;C:\Users\Logimax\.m2\repository\org\apache\commons\commons-lang3\3.19.0\commons-lang3-3.19.0.jar;C:\Users\Logimax\.m2\repository\org\apache\commons\commons-math3\3.6.1\commons-math3-3.6.1.jar;C:\Users\Logimax\.m2\repository\org\freemarker\freemarker\2.3.32\freemarker-2.3.32.jar;C:\Users\Logimax\.m2\repository\com\google\guava\guava\33.3.0-jre\guava-33.3.0-jre.jar;C:\Users\Logimax\.m2\repository\com\google\guava\failureaccess\1.0.2\failureaccess-1.0.2.jar;C:\Users\Logimax\.m2\repository\net\bytebuddy\byte-buddy\1.15.1\byte-buddy-1.15.1.jar;C:\Users\Logimax\.m2\repository\io\reactivex\rxjava3\rxjava\3.1.6\rxjava-3.1.6.jar;C:\Users\Logimax\.m2\repository\org\reactivestreams\reactive-streams\1.0.4\reactive-streams-1.0.4.jar;C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\client5\httpclient5\5.4.3\httpclient5-5.4.3.jar;C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\core5\httpcore5\5.3.4\httpcore5-5.3.4.jar;C:\Users\Logimax\.m2\repository\org\apache\httpcomponents\core5\httpcore5-h2\5.3.4\httpcore5-h2-5.3.4.jar;C:\Users\Logimax\.m2\repository\org\apache\xmlbeans\xmlbeans\5.2.1\xmlbeans-5.2.1.jar;C:\Users\Logimax\.m2\repository\com\google\code\findbugs\jsr305\3.0.2\jsr305-3.0.2.jar;C:\Users\Logimax\.m2\repository\org\brotli\dec\0.1.2\dec-0.1.2.jar;C:\Users\Logimax\.m2\repository\dev\failsafe\failsafe\3.3.2\failsafe-3.3.2.jar;C:\Users\Logimax\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar;C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-api\2.23.1\log4j-api-2.23.1.jar;C:\Users\Logimax\.m2\repository\org\apache\logging\log4j\log4j-core\2.23.1\log4j-core-2.23.1.jar;%OUT%;%RES%

echo.
echo ===========================================================
echo   BULLION MOBILE RESPONSIVE FRAMEWORK - BUILD ^& RUN
echo ===========================================================

REM -- Create output directory ---------------------------------------
if not exist "%OUT%" mkdir "%OUT%"

REM -- Screenshot output directory -----------------------------------
if not exist "%BASE%\Screenshot\Mobile" mkdir "%BASE%\Screenshot\Mobile"

REM == STEP 1: Compile shared dependencies (Utils + Winbull) =========
echo.
echo [1/2] Compiling shared dependencies...
echo.

javac -cp "%CP%" -d "%OUT%" ^
  "%SRC%\Utils\PropertyUtil.java" ^
  "%SRC%\Utils\ReportUtil.java" ^
  "%SRC%\Utils\BugReporter.java" ^
  "%SRC%\Winbull\trade\package-info.java" ^
  "%SRC%\Winbull\trade\ExcelUtils.java" ^
  "%SRC%\Winbull\trade\Bfun.java" ^
  "%SRC%\Winbull\trade\Login.java" ^
  "%SRC%\Winbull\trade\RcommodityType.java" ^
  "%SRC%\Winbull\trade\commaster.java" ^
  "%SRC%\Winbull\trade\Commoditygrp.java" ^
  "%SRC%\Winbull\trade\Trader.java" ^
  "%SRC%\Winbull\trade\Premium.java" ^
  "%SRC%\Winbull\trade\Customer_group.java" ^
  "%SRC%\Winbull\trade\Margin.java" ^
  "%SRC%\Winbull\trade\Rpanel.java" ^
  "%SRC%\Winbull\trade\RpanelSet.java" ^
  "%SRC%\Winbull\trade\Marquee.java" ^
  "%SRC%\Winbull\trade\Popup.java" ^
  "%SRC%\Winbull\trade\NewsEvents.java" ^
  "%SRC%\Winbull\trade\admininfo.java" ^
  "%SRC%\Winbull\trade\Userlogin.java" ^
  "%SRC%\Winbull\trade\Register.java" ^
  "%SRC%\Winbull\trade\Trade.java" ^
  "%SRC%\Winbull\trade\Bookreq.java" ^
  "%SRC%\Winbull\trade\PendingOrder.java" ^
  "%SRC%\Winbull\trade\Main.java"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Shared dependency compilation FAILED.
    exit /b 1
)
echo [OK] Shared dependencies compiled.

REM == STEP 2: Compile Mobile package ===============================
echo.
echo [2/2] Compiling Mobile Responsive Framework...
echo.

javac -cp "%CP%" -d "%OUT%" ^
  "%SRC%\Mobile\DeviceProfile.java" ^
  "%SRC%\Mobile\MobileViewUtil.java" ^
  "%SRC%\Mobile\MobileScreenValidator.java" ^
  "%SRC%\Mobile\MobileExcelUtil.java" ^
  "%SRC%\Mobile\modules\MobileUserLogin.java" ^
  "%SRC%\Mobile\modules\MobileRegister.java" ^
  "%SRC%\Mobile\modules\MobileMarquee.java" ^
  "%SRC%\Mobile\modules\MobilePopup.java" ^
  "%SRC%\Mobile\modules\MobileTrade.java" ^
  "%SRC%\Mobile\MobileMain.java"

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo [ERROR] Mobile framework compilation FAILED.
    exit /b 1
)
echo [OK] Mobile framework compiled successfully.

REM == STEP 3: Run ==================================================
echo.
echo ===========================================================
echo   COMPILATION SUCCESS - LAUNCHING MOBILE SUITE
echo ===========================================================
echo.

cd /d "%BASE%"

if "%~1"=="" (
    java -cp "%CP%" Mobile.MobileMain
) else (
    java -cp "%CP%" Mobile.MobileMain %~1
)

echo.
echo ===========================================================
echo   DONE - Check MobileResponsiveReport.html
echo   Screenshots -> Screenshot\Mobile\
echo ===========================================================
