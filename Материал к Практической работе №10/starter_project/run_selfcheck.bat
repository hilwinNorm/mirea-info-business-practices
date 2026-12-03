
@echo off
setlocal

rem Move to the directory containing this script
pushd "%~dp0" || exit /b 1

rem Clean previous build
if exist out rmdir /s /q out
mkdir out

rem Compile project
echo Compiling project...

javac -encoding UTF-8 -d out ^
    src/ru/edu/pr07/DeliveryType.java ^
    src/ru/edu/pr07/DeliveryRequest.java ^
    src/ru/edu/pr07/DeliveryPolicy.java ^
    src/ru/edu/pr07/DeliveryPolicyFactory.java ^
    src/ru/edu/pr07/DeliveryService.java ^
    src/ru/edu/pr07/StandardCourierPolicy.java ^
    src/ru/edu/pr07/ExpressPolicy.java ^
    src/ru/edu/pr07/PickupPolicy.java ^
    src/ru/edu/pr07/DronePolicy.java ^
    src/ru/edu/pr07/SelfCheck.java

java -cp out ru.edu.pr07.SelfCheck

if errorlevel 1 (
    echo.
    echo ERROR: Compilation failed.
    popd
    pause
    exit /b 1
)

rem Run SelfCheck
echo.
echo Running SelfCheck...
echo.

java -cp out ru.edu.pr07.SelfCheck

set "EXIT_CODE=%ERRORLEVEL%"

popd
pause
exit /b %EXIT_CODE%
