#!/bin/bash
echo " =========================================="
echo "   NuMisMática - Coleccionismo Numismático"
echo " =========================================="
echo ""
if [ -f "target/numismatica.jar" ]; then
    echo " Iniciando aplicación..."
    java -jar target/numismatica.jar
    exit 0
fi
if command -v javac &>/dev/null; then
    echo " Compilando..."
    mkdir -p target/classes
    find src -name "*.java" > sources.txt
    javac -encoding UTF-8 -d target/classes @sources.txt
    cd target/classes
    printf "Main-Class: com.numismatica.App\n\n" > MANIFEST.MF
    jar cfm ../numismatica.jar MANIFEST.MF -C . .
    cd ../..
    java -jar target/numismatica.jar
    exit 0
fi
echo " ERROR: Se requiere Java JDK 11+"
echo " Descarga: https://adoptium.net"
exit 1
