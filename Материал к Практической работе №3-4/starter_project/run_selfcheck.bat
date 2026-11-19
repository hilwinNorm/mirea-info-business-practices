@echo off
chcp 65001 > nul
if exist out rmdir /s /q out
mkdir out
set "OUT_DIR=%CD%\out"
::for /r "src" %%f in (*.java) do echo "%%f">>sources.txt
cd src
javac -encoding UTF-8 -d "%OUT_DIR%" ru\edu\pr01\*.java
::javac -encoding UTF-8 -d out @sources.txt
cd ..
::del sources.txt
java -cp out ru.edu.pr01.SelfCheck
pause