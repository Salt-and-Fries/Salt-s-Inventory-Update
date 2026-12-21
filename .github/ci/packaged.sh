#!/usr/bin/env bash
set -euo pipefail
# These tests prepare a dedicated server and separate client JVMs.
case "$(jq -er '.inputs.profile' "$GITHUB_EVENT_PATH")" in
  multiplayer)             exec bash .github/ci/multiplayer.sh multiplayer ;;
  multiplayer-client-only) exec bash .github/ci/multiplayer.sh client-only ;;
  multiplayer-server-only) exec bash .github/ci/multiplayer.sh server-only ;;
  *)                       exec bash .github/ci/gameplay.sh ;;
esac
