@echo off
cls
echo ===================================================
echo     BUILDING LIBRARY MANAGEMENT SYSTEM (UTF-8)      
echo ===================================================
if not exist "bin" mkdir bin
javac -encoding UTF-8 -cp "lib/h2.jar" -d bin src/model/*.java src/util/*.java src/dao/*.java src/LibraryApp.java
if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed. Please check your JDK setup.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo ===================================================
echo     RUNNING SYSTEM CONSOLE...                      
echo ===================================================
java -Dfile.encoding=UTF-8 -cp "bin;lib/h2.jar" LibraryApp
pause
