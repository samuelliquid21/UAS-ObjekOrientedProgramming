#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"

if [ ! -s lib/flatlaf.jar ] || [ ! -s lib/postgresql.jar ]; then
    echo ">> Dependency belum lengkap, menyiapkan lib/ ..."
    bash ./setup-lib.sh
fi

CP="lib/flatlaf.jar:lib/postgresql.jar"
mkdir -p out
find src/main/java -name '*.java' > out/sources.txt
javac --add-modules jdk.httpserver -encoding UTF-8 -cp "$CP" -d out @out/sources.txt
java --add-modules jdk.httpserver -cp "out:$CP" com.mallfood.app.Main
