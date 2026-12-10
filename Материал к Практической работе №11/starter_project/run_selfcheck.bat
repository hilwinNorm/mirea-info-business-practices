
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
    src/ru/edu/pr08/Client.java ^
    src/ru/edu/pr08/ClientCsvParser.java ^
    src/ru/edu/pr08/ClientDraft.java ^
    src/ru/edu/pr08/ClientImporter.java ^
    src/ru/edu/pr08/ClientRepository.java ^
    src/ru/edu/pr08/ClientValidator.java ^
    src/ru/edu/pr08/ImportError.java ^
    src/ru/edu/pr08/ImportResult.java ^
    src/ru/edu/pr08/SelfCheck.java

java -cp out ru.edu.pr08.SelfCheck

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

java -cp out ru.edu.pr08.SelfCheck

set "EXIT_CODE=%ERRORLEVEL%"

popd
pause
exit /b %EXIT_CODE%
