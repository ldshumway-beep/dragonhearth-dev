#!/usr/bin/env bash
# Build Dragonhearth Tweaks with plain javac (no Gradle/Maven). Needs JDK 21 (javac, jar, javap).
#
# Usage (Git Bash / Linux):
#   LIBS=<Prism libraries dir> SERVER=<server dir> MODS=<mods dir> ./build.sh
#     LIBS   e.g. "$APPDATA/PrismLauncher/libraries"          (client NeoForge + Mojmap client jar)
#     SERVER e.g. /h/Servers/Minecraft/Dragonhearth             (its libraries/ folder)
#     MODS   e.g. /h/Servers/Minecraft/Dragonhearth/mods        (mod jars listed below)
# Output: dragonhearth_tweaks-<version>.jar, version taken from res/META-INF/neoforge.mods.toml.
# Bump the version there, rebuild, copy the jar into the pack repo's mods/ (remove the old one), reindex.
set -euo pipefail
cd "$(dirname "$0")"
: "${LIBS:?set LIBS}"; : "${SERVER:?set SERVER}"; : "${MODS:?set MODS}"
SL="$SERVER/libraries"
VERSION=$(grep -m1 '^version' res/META-INF/neoforge.mods.toml | cut -d'"' -f2)

# Exact jars 1.11.0 was built against (pack 0.1.58, NeoForge 21.1.266, MC 1.21.1).
CP=(
  "$LIBS/net/neoforged/neoforge/21.1.266/neoforge-21.1.266-client.jar"
  "$LIBS/net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar"
  "$SL/net/neoforged/neoforge/21.1.266/neoforge-21.1.266-universal.jar"
  "$SL/net/neoforged/bus/8.0.5/bus-8.0.5.jar"
  "$SL/net/neoforged/fancymodloader/loader/4.0.45/loader-4.0.45.jar"
  "$SL/com/mojang/brigadier/1.3.10/brigadier-1.3.10.jar"
  "$SL/com/mojang/datafixerupper/8.0.16/datafixerupper-8.0.16.jar"
  "$SL/com/mojang/authlib/6.0.54/authlib-6.0.54.jar"
  "$SL/io/netty/netty-buffer/4.1.97.Final/netty-buffer-4.1.97.Final.jar"
  "$SL/io/netty/netty-codec/4.1.97.Final/netty-codec-4.1.97.Final.jar"
  "$SL/io/netty/netty-common/4.1.97.Final/netty-common-4.1.97.Final.jar"
  "$SL/io/netty/netty-transport/4.1.97.Final/netty-transport-4.1.97.Final.jar"
  "$SL/org/joml/joml/1.10.5/joml-1.10.5.jar"
  "$MODS/champions-neoforge-21.1.1.7.jar"                    # Champions hostile-only
  "$MODS/architectury-13.0.12-neoforge.jar"                  # Champions event API
  "$MODS/faunaengine-1.2+1.21.1-neoforge.jar"                # dragon grudge (net.magister.liberanimalium)
  "$MODS/xaerominimap-neoforge-1.21.1-26.6.0.jar"            # Explorer's Map
  "$MODS/xaeroworldmap-neoforge-1.21.1-1.47.0.jar"           # Explorer's Map
  "$MODS/Jade-1.21.1-NeoForge-15.10.6.jar"                   # trap-block disguise
  "$MODS/DistantHorizons-3.3.3-1.21.1-fabric-neoforge.jar"   # performance preset (DhApi)
)
# Petrichor and Iris are reached only by reflection; no jar needed for them.
for j in "${CP[@]}"; do [ -f "$j" ] || { echo "missing: $j" >&2; exit 1; }; done
SEP=":"; case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=";";; esac
CPS=$(IFS="$SEP"; echo "${CP[*]}")

rm -rf ./out ./pkg && mkdir -p out pkg
javac --release 21 -nowarn -encoding UTF-8 -cp "$CPS" -d out $(find src -name '*.java')
cp -r res/. pkg/ && cp -r out/. pkg/
jar cfm "dragonhearth_tweaks-$VERSION.jar" MANIFEST.MF -C pkg .

# RULE: never load a client class on the dedicated server (1.2.0 crashed the server).
# These classes are loaded on the server, so they must not reference net/minecraft/client:
SERVER_SIDE="DragonhearthTweaks ChampionsCompat SunBurn DayLength StarterKit DragonGrudge ExplorersMap"
bad=0
for n in $SERVER_SIDE; do
  for c in out/dev/dragonhearth/tweaks/$n.class out/dev/dragonhearth/tweaks/$n\$*.class; do
    [ -f "$c" ] || continue
    if javap -c -p "$c" | grep -q 'net/minecraft/client'; then echo "ERROR: $(basename "$c") references net/minecraft/client" >&2; bad=1; fi
  done
done
[ $bad = 0 ] || exit 1
echo "built dragonhearth_tweaks-$VERSION.jar (server-side classes are client-free)"
