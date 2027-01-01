#!/usr/bin/env bash
set -euo pipefail

PROJECT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
MOBILE_DIR="$PROJECT_DIR/mobile"

if ! command -v node >/dev/null 2>&1 || ! command -v npm >/dev/null 2>&1; then
  echo "Node.js and npm are required. Install Node.js 22.13 or newer, then retry." >&2
  exit 1
fi

if ! node -e 'const [major, minor] = process.versions.node.split(".").map(Number); process.exit(major > 22 || (major === 22 && minor >= 13) ? 0 : 1)'; then
  echo "Node.js 22.13 or newer is required. Update Node.js, then retry." >&2
  exit 1
fi

if [[ ! -x "$MOBILE_DIR/node_modules/.bin/expo" ]]; then
  echo "Mobile dependencies are missing. Run 'npm install' from the mobile directory, then retry." >&2
  exit 1
fi

cd "$MOBILE_DIR"
echo "Starting the Jarvis mobile app with Expo..."
exec npm run start -- "$@"
