#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
if (( $# == 0 )); then
  exec ./kotlin publish mavenLocal
elif (( $# == 1 )) && [[ "$1" == --remote ]]; then
  exec ./kotlin publish mavenCentral
else
  echo "Usage: $0 [--remote]" >&2
  exit 2
fi
