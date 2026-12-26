#!/bin/sh
set -eu
if [ -z "${DISPLAY:-}" ]; then
    echo "A graphical or private virtual X display is required." >&2
    exit 2
fi
root=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cd "$root"
mkdir "$tmp/out" "$tmp/resources"
cp -r resources/data "$tmp/resources/"
find src -name '*.java' > "$tmp/sources.txt"
javac -d "$tmp/out" @"$tmp/sources.txt" tests/GuiSmoke.java
cd "$tmp"
java -cp out GuiSmoke
