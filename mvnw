#!/bin/sh

# Minimal Maven Wrapper Script (Apache Maven Wrapper kompatibel)
# Lädt bei Bedarf die Wrapper-JAR und die definierte Maven Distribution.

set -e

BASE_DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
WRAPPER_DIR="$BASE_DIR/.mvn/wrapper"
PROPERTIES_FILE="$WRAPPER_DIR/maven-wrapper.properties"
WRAPPER_JAR="$WRAPPER_DIR/maven-wrapper.jar"

# Wrapper URL aus Properties lesen (Fallback: bekannte zentrale URL)
WRAPPER_URL=$(grep -E '^wrapperUrl=' "$PROPERTIES_FILE" 2>/dev/null | cut -d= -f2- | tr -d '\r')
if [ -z "$WRAPPER_URL" ]; then
  WRAPPER_URL="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.4/maven-wrapper-3.3.4.jar"
fi

# Wrapper-JAR herunterladen, falls sie fehlt
if [ ! -f "$WRAPPER_JAR" ]; then
  mkdir -p "$WRAPPER_DIR"
  echo "[mvnw] Lade Maven Wrapper JAR: $WRAPPER_URL" 1>&2
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$WRAPPER_URL" -o "$WRAPPER_JAR"
  elif command -v wget >/dev/null 2>&1; then
    wget -q "$WRAPPER_URL" -O "$WRAPPER_JAR"
  else
    echo "[mvnw] Fehler: Weder curl noch wget gefunden. Bitte Maven installieren oder curl/wget bereitstellen." 1>&2
    exit 1
  fi
fi

# Java finden
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
  JAVA_CMD="$JAVA_HOME/bin/java"
else
  JAVA_CMD=java
fi

exec "$JAVA_CMD" \
  $MAVEN_OPTS \
  -Dmaven.multiModuleProjectDirectory="$BASE_DIR" \
  -classpath "$WRAPPER_JAR" \
  org.apache.maven.wrapper.MavenWrapperMain \
  "$@"
