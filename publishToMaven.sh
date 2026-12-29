#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
if (( $# == 0 )); then
  repository=mavenLocal
elif (( $# == 1 )) && [[ "$1" == --remote ]]; then
  repository=mavenCentral
else
  echo "Usage: $0 [--remote]" >&2
  exit 2
fi

# The incremental packager can reuse stale resources when only a symlink's
# target changes. Share build outputs only for identical license inputs.
license_key=$(cksum LICENSE.md LICENSE-APACHE.txt NOTICE kotlinx-io/NOTICE okio/NOTICE | cksum)
exec ./kotlin publish --build-dir="build/publish-${license_key%% *}" "$repository"
