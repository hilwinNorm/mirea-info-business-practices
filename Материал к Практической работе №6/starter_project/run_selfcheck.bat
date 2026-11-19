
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
    src/ru/edu/pr03/ApprovalRoute.java ^
    src/ru/edu/pr03/RiskLevel.java ^
    src/ru/edu/pr03/ApprovalRouter.java ^
    src/ru/edu/pr03/SelfCheck.java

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

java -cp out ru.edu.pr03.SelfCheck

set "EXIT_CODE=%ERRORLEVEL%"

popd
pause
exit /b %EXIT_CODE%
