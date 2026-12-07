#!/usr/bin/env bash
set -euo pipefail

version="2.8.2"
commit="b3ec1e5994373d952c22a72942fab29b100cf672"
repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source_dir="${MORPHE_PATCHER_SOURCE_DIR:-${XDG_CACHE_HOME:-$HOME/.cache}/modstudio/morphe-patcher-$version}"

if [[ ! -d "$source_dir/.git" ]]; then
    mkdir -p "$(dirname "$source_dir")"
    git clone --depth 1 --branch "v$version" \
        https://github.com/MorpheApp/morphe-patcher.git "$source_dir"
fi

actual_commit="$(git -C "$source_dir" rev-parse HEAD)"
if [[ "$actual_commit" != "$commit" ]]; then
    git -C "$source_dir" fetch --depth 1 origin "v$version"
    git -C "$source_dir" checkout --detach FETCH_HEAD
fi
actual_commit="$(git -C "$source_dir" rev-parse HEAD)"
if [[ "$actual_commit" != "$commit" ]]; then
    echo "Morphe Patcher v$version moved unexpectedly: expected $commit, got $actual_commit" >&2
    exit 1
fi

# Build with Patcher's own supported Gradle version, not the older Android app wrapper.
# Publishing is local only; no GitHub Packages credentials are needed. Remove only Patcher's
# release-signing block, which otherwise makes local publication require a GPG secret key.
unsigned_patch="$repo_root/scripts/morphe-patcher-unsigned.patch"
if ! git -C "$source_dir" apply --reverse --check "$unsigned_patch" 2>/dev/null; then
    git -C "$source_dir" apply "$unsigned_patch"
fi
"$source_dir/gradlew" \
    -p "$source_dir" \
    --no-daemon \
    --console=plain \
    --init-script "$repo_root/scripts/maven-central-mirror.init.gradle.kts" \
    publishToMavenLocal \
    -x test

echo "Published app.morphe:morphe-patcher:$version to Maven Local."
