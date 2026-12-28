#!/usr/bin/env bash
set -euo pipefail
profile=$(jq -er '.inputs.profile' "$GITHUB_EVENT_PATH")
case "$profile" in
  atm10-stage|atm11-stage)
    bash .github/ci/atm-stage.sh "${profile%-stage}"
    if [[ "$profile" == atm10-stage ]]; then
      timeout 3m python -B -m qa.atm.embedded "$RUNNER_TEMP/atm10"
    fi
    ;;
  multiplayer-fly)         exec bash .github/ci/multiplayer.sh fly ;;
  multiplayer-lootr)       exec bash .github/ci/multiplayer.sh lootr ;;
  multiplayer)             exec bash .github/ci/multiplayer.sh multiplayer ;;
  multiplayer-client-only) exec bash .github/ci/multiplayer.sh client-only ;;
  multiplayer-server-only) exec bash .github/ci/multiplayer.sh server-only ;;
  *)                       exec bash .github/ci/gameplay.sh ;;
esac
