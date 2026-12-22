# Testing preferences

- Run tests, benchmarks and Minecraft client or server launches on GitHub Actions only unless the user explicitly requests local execution. Do not run test-triggering builds locally. Apply this to delegated work.
- Push only task changes on a working branch. Use `gh workflow run remote.yml --ref BRANCH -f suite=gameplay -f profile=26.3:fabric:window-controls` with the relevant suite and profile. See [hosted suites](qa/README.md). Verify the exact checkout, job status and evidence. Report blockers without falling back to local execution.

- For ordinary changes, test only the menus, controls, and features affected by the change. Use focused checks appropriate to its scope.
- `python qa/focused.py` previews affected profiles and their estimated cost. See [focused testing](qa/README.md) for source runs, specific scenarios, and saved evidence. Use exact cases when the worktree contains unrelated edits.
- Do not run the complete functional or gameplay suite after each change. Run a complete functional suite only when the user explicitly requests it.
- Report which focused checks ran and any relevant coverage limits. Do not describe focused checks as a complete functional test.

# Mod compatibility and UI design guidance

- Before adding or extending mod compatibility, read the [compatibility window design guide](docs/markdown/compatibility-window-design-guide.md) first. Use it to compare the original mod's interface with existing SIU patterns, choose an integration approach, and plan the layout, interactions and verification.
- For SIU window mockups and compatibility UI work, read [the window design philosophy](docs/markdown/siu-window-design-philosophy.md). It records the native-artwork, layout, clipping, attachment and verification principles refined during Project Everything. Follow the user's current instructions and approved designs when they differ from its examples.
