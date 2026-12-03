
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
    src/ru/edu/pr06/Category.java ^
    src/ru/edu/pr06/MovementType.java ^
    src/ru/edu/pr06/StockItem.java ^
    src/ru/edu/pr06/StockMovement.java ^
    src/ru/edu/pr06/Warehouse.java ^
    src/ru/edu/pr06/SelfCheck.java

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

java -cp out ru.edu.pr06.SelfCheck

set "EXIT_CODE=%ERRORLEVEL%"

popd
pause
exit /b %EXIT_CODE%
