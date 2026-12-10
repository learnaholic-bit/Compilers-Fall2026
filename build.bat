@echo off
setlocal enabledelayedexpansion

echo [1/4] Cleaning previous build artifacts...
if exist bin rmdir /s /q bin
if exist staging rmdir /s /q staging
if exist TinyParser rmdir /s /q TinyParser
if exist tiny-parser.jar del /f /q tiny-parser.jar
if exist TinyScanner rmdir /s /q TinyScanner
if exist tiny-scanner.jar del /f /q tiny-scanner.jar
mkdir bin
mkdir staging

echo [2/4] Compiling all Java packages (org.project, parser, ui)...
(for /r "src\main\java" %%f in (*.java) do @(
    set "SRC_PATH=%%f"
    set "SRC_PATH=!SRC_PATH:\=/!"
    echo "!SRC_PATH!"
)) > sources.txt
javac -encoding UTF-8 --release 23 -d bin @sources.txt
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
echo win-console=true> cli-launcher.properties
jpackage ^
  --type app-image ^
  --name TinyParser ^
  --input staging ^
  --main-jar tiny-parser.jar ^
  --main-class org.project.Main ^
  --add-launcher TinyParserCLI=cli-launcher.properties ^
  --dest .
set JPKG_ERR=%errorlevel%
del /f /q cli-launcher.properties

if %JPKG_ERR% neq 0 (
    echo jpackage failed! Ensure JDK 23 jpackage is on PATH.
    exit /b %JPKG_ERR%
)

rmdir /s /q staging
echo Build succeeded!
echo   GUI: TinyParser\TinyParser.exe
echo   CLI: TinyParser\TinyParserCLI.exe ^<input_file^> [output_file]
endlocal