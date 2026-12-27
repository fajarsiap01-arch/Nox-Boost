#!/bin/sh
# Bootstrap the official Gradle wrapper when it has not been generated yet.
set -eu
APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if [ -f "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" ]; then
  exec java -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
fi
if command -v gradle >/dev/null 2>&1; then
  exec gradle -p "$APP_HOME" "$@"
fi
echo 'Gradle 8.7 required. Install Gradle 8.7 or generate the wrapper with: gradle wrapper --gradle-version 8.7' >&2
exit 1
