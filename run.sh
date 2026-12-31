#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
MAVEN_VERSION="3.9.11"
TOOLS_DIR="$PROJECT_DIR/.tools"
LOCAL_MAVEN="$TOOLS_DIR/apache-maven-$MAVEN_VERSION/bin/mvn"

if [[ -f "$PROJECT_DIR/.env" ]]; then
  set -a
  source "$PROJECT_DIR/.env"
  set +a
else
  echo "Missing .env. Copy .env.example to .env and set the project values first." >&2
  exit 1
fi

if command -v mvn >/dev/null 2>&1; then
  MAVEN_COMMAND="$(command -v mvn)"
elif [[ -x "$LOCAL_MAVEN" ]]; then
  MAVEN_COMMAND="$LOCAL_MAVEN"
elif [[ -x "${TMPDIR:-/tmp}/apache-maven-$MAVEN_VERSION/bin/mvn" ]]; then
  MAVEN_COMMAND="${TMPDIR:-/tmp}/apache-maven-$MAVEN_VERSION/bin/mvn"
else
  if ! command -v curl >/dev/null 2>&1 || ! command -v tar >/dev/null 2>&1; then
    echo "Maven is missing. Install Maven, or install curl and tar to download it." >&2
    exit 1
  fi

  mkdir -p "$TOOLS_DIR"
  ARCHIVE="$TOOLS_DIR/apache-maven-$MAVEN_VERSION-bin.tar.gz"
  MAVEN_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.tar.gz"
  echo "Downloading Maven $MAVEN_VERSION..."
  curl --fail --location --retry 2 "$MAVEN_URL" --output "$ARCHIVE"
  tar -xzf "$ARCHIVE" -C "$TOOLS_DIR"
  rm -f "$ARCHIVE"
  MAVEN_COMMAND="$LOCAL_MAVEN"
fi

MAVEN_OPTIONS=()
if [[ -d "${TMPDIR:-/tmp}/jarvis-maven-repo" ]]; then
  MAVEN_OPTIONS+=("-Dmaven.repo.local=${TMPDIR:-/tmp}/jarvis-maven-repo")
fi

cd "$PROJECT_DIR/backend"
echo "Starting Jarvis with the dev profile..."
echo "PostgreSQL must be running with the connection settings in .env."
exec "$MAVEN_COMMAND" "${MAVEN_OPTIONS[@]}" spring-boot:run -Dspring-boot.run.profiles=dev
