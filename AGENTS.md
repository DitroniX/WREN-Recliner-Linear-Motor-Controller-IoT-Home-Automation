# WREN publication rules

## WREN C5 Home: private implementation, binary releases only

The owner explicitly prohibits publishing WREN C5 Home implementation source. This applies to Android, board firmware, Windows Home, stable releases, betas and archived versions.

- Keep implementation source and build projects in private working storage. Do not commit, push, upload, attach, mirror or package them in a public repository, release, website, build artifact or download.
- Publish only approved compiled release outputs, checksums, end-user documentation, screenshots and the existing approved USB flashing utility. A request to publish an app or firmware never authorizes publishing its source.
- Inspect every distribution archive. Do not include source ZIPs, nested source archives, source folders, build projects or implementation files under another filename.
- Do not reintroduce pre-cleanup repository history. Use a clean clone of the rewritten public repository. Do not merge old clones into it.
- Run `python .github/scripts/check_home_publication.py` before any push or publication. Enable the supplied pre-push hook with `git config core.hooksPath .githooks`.
- Follow `Code/WREN C5 Home/PUBLICATION-CHECKLIST.md`. Changing this policy requires a new explicit instruction from the owner that specifically authorizes public source publication.

## Community source exception

WREN C5 BLE Demo, Arduino examples and PlatformIO community examples remain public. Do not remove their source because of the Home restriction.
