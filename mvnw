#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper script for UNIX
# ----------------------------------------------------------------------------

WRAPPER_JAR="$(dirname "$0")/.mvn/wrapper/maven-wrapper.jar"

if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/java" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

if [ -f "$WRAPPER_JAR" ]; then
    exec "$JAVACMD" $MAVEN_OPTS -jar "$WRAPPER_JAR" "$@"
else
    if command -v mvn >/dev/null 2>&1; then
        exec mvn "$@"
    else
        echo "Maven wrapper jar not found and 'mvn' command not available in PATH."
        exit 1
    fi
fi
