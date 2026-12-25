.PHONY: deploy remove-deployment release publish

export JAVA_HOME ?= /opt/android-studio/jbr
export ANDROID_HOME ?= $(HOME)/Android/Sdk

GRADLE = ./gradlew
GH = gh
BUILD_FILE = app/build.gradle.kts
BUILT_APK = app/build/outputs/apk/release/app-release.apk
APK = bat-chooser.apk

deploy:
	$(GRADLE) installDebug

# Uninstalls the debug build. The release build is left alone.
remove-deployment:
	$(GRADLE) uninstallDebug

# Raises versionCode by one and the last part of versionName, builds the signed
# APK and its checksum, commits and tags the new version, then publishes it.
# The old version is restored if anything fails before the commit.
release:
	@test -f keystore.properties || { echo "No keystore.properties; see RELEASING.md"; exit 1; }
	@$(GH) auth status >/dev/null 2>&1 || { echo "gh is not logged in; run: gh auth login"; exit 1; }
	@test "$$(git branch --show-current)" = main || { echo "Switch to main first"; exit 1; }
	@test -z "$$(git status --porcelain)" || { echo "Commit or stash your changes first"; exit 1; }
	@git fetch -q origin main && git merge-base --is-ancestor origin/main HEAD || { echo "Could not fetch, or main is behind origin"; exit 1; }
	@set -e; \
	code=$$(sed -n 's/^ *versionCode = \([0-9]*\)$$/\1/p' $(BUILD_FILE)); \
	name=$$(sed -n 's/^ *versionName = "\([0-9.]*\)"$$/\1/p' $(BUILD_FILE)); \
	test -n "$$code" && test -n "$$name" || { echo "No version found in $(BUILD_FILE)"; exit 1; }; \
	set_version() { \
		sed -i -e "s/^\( *versionCode = \).*/\1$$1/" \
			-e "s/^\( *versionName = \).*/\1\"$$2\"/" $(BUILD_FILE); \
	}; \
	new_code=$$((code + 1)); \
	new_name=$${name%.*}.$$(($${name##*.} + 1)); \
	! git rev-parse -q --verify "refs/tags/v$$new_name" >/dev/null || { echo "Tag v$$new_name already exists"; exit 1; }; \
	trap 'status=$$?; test $$status = 0 || set_version $$code $$name; exit $$status' EXIT; \
	trap 'exit 130' INT TERM; \
	set_version $$new_code $$new_name; \
	echo "Building $$new_name (versionCode $$new_code)"; \
	$(GRADLE) testDebugUnitTest lintDebug assembleRelease; \
	cp $(BUILT_APK) $(APK); \
	sha256sum $(APK) > $(APK).sha256; \
	git commit -q -m "Release $$new_name" $(BUILD_FILE); \
	trap - EXIT; \
	git tag -a -m "Release $$new_name" "v$$new_name"
	@$(MAKE) --no-print-directory publish

# Pushes the tag for the current version and makes its GitHub release. Run
# this by itself to retry if "make release" fails at this stage.
publish:
	@set -e; \
	tag=v$$(sed -n 's/^ *versionName = "\([0-9.]*\)"$$/\1/p' $(BUILD_FILE)); \
	test "$$(git rev-parse HEAD)" = "$$(git rev-parse -q --verify "$$tag^{commit}")" || { echo "HEAD is not tagged $$tag"; exit 1; }; \
	sha256sum -c $(APK).sha256; \
	git push --atomic origin main "$$tag"; \
	$(GH) release create "$$tag" $(APK) $(APK).sha256 \
		--verify-tag --title "$$tag" --generate-notes
