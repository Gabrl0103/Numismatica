@echo off
title NuMisMaTica - Coleccionismo Numismatico
echo.
echo  ==========================================
echo    NuMisMaTica - Coleccionismo Numismatico
echo  ==========================================
echo.
if exist "target\numismatica.jar" (
    echo  Iniciando aplicacion...
    java -jar target\numismatica.jar
    goto fin
)
where javac >nul 2>&1
if %ERRORLEVEL%==0 (
    echo  Compilando...
    mkdir target\classes 2>nul
    dir /s /b src\*.java > sources.txt
    javac -encoding UTF-8 -d target\classes @sources.txt
    cd target\classes
    echo Main-Class: com.numismatica.App > MANIFEST.MF
    echo. >> MANIFEST.MF
    jar cfm ..\numismatica.jar MANIFEST.MF -C . .
    cd ..\..
    java -jar target\numismatica.jar
    goto fin
)
echo  ERROR: Se requiere Java JDK 11+
echo  Descarga: https://adoptium.net
pause
exit /b 1
:fin
