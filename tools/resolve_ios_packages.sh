#!/usr/bin/env bash
# Downloads the iOS app's Swift packages before the long build, and tries again when GitHub drops
# the connection. Extra arguments go to xcodebuild, such as the build's own -derivedDataPath.
set -euo pipefail

attempts=3
for attempt in $(seq "$attempts"); do
    if xcodebuild -resolvePackageDependencies -project iosApp/iosApp.xcodeproj -scheme Loom "$@"; then
        exit 0
    fi
    echo "Attempt $attempt of $attempts could not download the Swift packages."
    if [ "$attempt" -lt "$attempts" ]; then sleep $((attempt * 20)); fi
done
exit 1
