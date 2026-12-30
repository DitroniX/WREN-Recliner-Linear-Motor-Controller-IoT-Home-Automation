# WREN C5 Home publication checklist

**Do not publish WREN C5 Home source code.** Home Android, firmware and Windows implementation sources are maintained privately. Public Home releases contain approved compiled objects/binaries and end-user materials only.

The BLE Demo and other community examples retain their public source distribution.

Before publishing a Home release:

1. Build and test from private working source. Keep signing keys, credentials, build projects and implementation files private.
2. Stage only the approved APK, firmware binary, compiled application package or other explicitly approved compiled output. Include the required checksums and release notes.
3. Inspect every archive, including nested archives. Exclude source files, source ZIPs and build projects even when renamed. Approved screenshots, reports and the existing end-user USB flashing utility may accompany the binaries.
4. Run `python .github/scripts/check_home_publication.py` in the public repository. Stop if it fails. The same check runs in CI.
5. Enable the local pre-push check with `git config core.hooksPath .githooks`.
6. Check the rendered download page. It must offer the appropriate binaries/Play link and must not advertise Home source downloads or source builds.
7. Publish from a clean checkout of the current public history. Never merge or push a pre-cleanup clone.
8. Verify the live download, version, date and checksums. Report website publication and Google Play availability separately.

A general instruction to publish a release is not permission to publish its source.
