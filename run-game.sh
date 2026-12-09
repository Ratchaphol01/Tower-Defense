#!/bin/sh
set -eu

script_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
jar_name=towerD-1.0-SNAPSHOT.jar
artifact_dir="$script_dir/build/libs"
if [ -f "$script_dir/$jar_name" ]; then
    artifact_dir=$script_dir
fi

if [ ! -f "$artifact_dir/$jar_name" ]; then
    echo "Game JAR missing. Run ./gradlew build, or keep this script beside the JAR." >&2
    exit 1
fi

java_command=java
if [ -n "${JAVA_HOME:-}" ]; then
    java_command="$JAVA_HOME/bin/java"
fi

exec "$java_command" -jar "$artifact_dir/$jar_name" "$@"
