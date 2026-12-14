#!/usr/bin/env bash
# Unduh dependency JAR yang tidak di-commit.
set -euo pipefail
cd "$(dirname "$0")"

FLATLAF_VERSION="3.5.4"
POSTGRESQL_VERSION="42.7.8"
FLATLAF_URL="https://repo1.maven.org/maven2/com/formdev/flatlaf/${FLATLAF_VERSION}/flatlaf-${FLATLAF_VERSION}.jar"
POSTGRESQL_URL="https://repo1.maven.org/maven2/org/postgresql/postgresql/${POSTGRESQL_VERSION}/postgresql-${POSTGRESQL_VERSION}.jar"

mkdir -p lib

download() {
    local url="$1" dest="$2"
    echo ">> Mengunduh $(basename "$dest") ..."
    if command -v curl >/dev/null 2>&1; then
        curl -fL --retry 3 -o "$dest" "$url"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$dest" "$url"
    else
        echo "ERROR: butuh 'curl' atau 'wget' untuk mengunduh dependency." >&2
        exit 1
    fi
    if [ ! -s "$dest" ]; then
        echo "ERROR: gagal mengunduh $url" >&2
        exit 1
    fi
}

if [ ! -s lib/flatlaf.jar ]; then
    download "$FLATLAF_URL" lib/flatlaf.jar
else
    echo ">> lib/flatlaf.jar sudah ada."
fi

if [ ! -s lib/postgresql.jar ]; then
    # Pakai driver sistem bila tersedia (Linux), agar tidak perlu unduh.
    if [ -f /usr/share/java/postgresql-jdbc.jar ]; then
        ln -sf /usr/share/java/postgresql-jdbc.jar lib/postgresql.jar
        echo ">> lib/postgresql.jar -> /usr/share/java/postgresql-jdbc.jar"
    else
        download "$POSTGRESQL_URL" lib/postgresql.jar
    fi
else
    echo ">> lib/postgresql.jar sudah ada."
fi

echo ">> Dependency siap:"
ls -lh lib
