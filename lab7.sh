#!/bin/sh
set -eu

case "${1:-}" in
    dev|test) ;;
    *)
        echo 'Использование: ./lab7.sh dev|test' >&2
        exit 2
        ;;
esac

cd "$(dirname "$0")"
jar=target/lab1_library-1.0-SNAPSHOT.jar
if [ ! -f "$jar" ]; then
    mvn package
fi

APP_CONFIG="config/$1.properties" exec java -cp "$jar" by.ipprpo.library.ConfigApp --demo
