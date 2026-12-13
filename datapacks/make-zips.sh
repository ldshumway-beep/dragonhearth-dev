#!/usr/bin/env bash
# Zip each datapack folder into <name>.zip, ready for the pack repo's config/paxi/datapacks/.
# Then copy the zip into dragonhearth-pack/config/paxi/datapacks/, run pw-tools/reindex.py, commit, push.
set -euo pipefail
cd "$(dirname "$0")"
for d in */; do n=${d%/}; rm -f "$n.zip"; (cd "$n" && zip -qrX "../$n.zip" .); echo "made $n.zip"; done
