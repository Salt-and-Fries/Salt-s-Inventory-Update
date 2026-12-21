#!/usr/bin/env bash
set -euo pipefail
./gradlew --no-daemon --max-workers=2 :common:test :controlify:model:test \
  :1.20.1:fabric:test --tests '*ResilienceTest' --tests '*SlotRollbackTest' --tests '*DesktopItemSourceLocksTest' --tests '*InstructionsPageTest' --tests '*RecipeTransferTest' --tests '*CreativeTabLayoutTest' --tests '*CreativeCatalogTest' \
  :26.3:fabric:test --tests '*ResilienceTest' --tests '*SlotRollbackTest' --tests '*DesktopItemSourceLocksTest' --tests '*InstructionsPageTest' --tests '*RecipeTransferTest' --tests '*CreativeTabLayoutTest' --tests '*CreativeCatalogTest' --tests '*DesktopPayloadCodecsTest'
python .github/ci/junit-summary.py
