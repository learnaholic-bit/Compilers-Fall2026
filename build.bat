@echo off
setlocal

echo [1/4] Cleaning previous build artifacts...
if exist bin rmdir /s /q bin
if exist staging rmdir /s /q staging
if exist TinyParser rmdir /s /q TinyParser
if exist tiny-parser.jar del /f /q tiny-parser.jar
mkdir bin
mkdir staging

echo [2/4] Compiling all Java packages (org.project, parser, ui)...
dir /s /b src\main\java\*.java > sources.txt
javac --release 23 -d bin @sources.txt
set COMPILE_ERR=%errorlevel%
del /f /q sources.txt
if %COMPILE_ERR% neq 0 (
    echo Compilation failed!
    exit /b %COMPILE_ERR%
)

echo [3/4] Creating executable JAR (tiny-parser.jar)...
jar --create --file staging\tiny-parser.jar --main-class org.project.Main -C bin .
copy staging\tiny-parser.jar tiny-parser.jar > nul

echo [4/4] Packaging standalone Windows EXE with jpackage...
jpackage ^
  --type app-image ^
  --name TinyParser ^
  --input staging ^
  --main-jar tiny-parser.jar ^
  --main-class org.project.Main ^
  --dest .

if %errorlevel% neq 0 (
    echo jpackage failed! Ensure JDK 23 jpackage is on PATH.
    exit /b %errorlevel%
)

rmdir /s /q staging
echo Build succeeded! Run TinyParser\TinyParser.exe to launch the GUI.
endlocal