#!/bin/bash
# Builds the jars the Newervaine parser depends on, from their upstream sources:
#   fame-java-<commit>.jar                FameJava (moosetechnology/FameJava): the Fame runtime the model
#                                         classes are written for, and the MSE / JSON exporters.
#   akuhn-util-r28011.jar                 a library FameJava needs at run time, copied from its repository.
#   famix-java-model-<commit>.jar         the generated FamixJava model classes (org.moosetechnology.model.famix.*:
#                                         entities, traits, Moose base classes), taken from VerveineJ's repository.
#   famix-java-model-<commit>-sources.jar their sources, to read them from an IDE.
#
# Why build them here rather than depend on published artifacts:
# - FameJava is published only on GitHub Packages, which needs a GitHub token in every build.
# - The model classes are not published on their own: they live inside VerveineJ. We take only the
#   generated model folder, never VerveineJ's extractor (the parser is written from scratch, see #19).
#
# Usage: build-libs.sh [FameJava checkout] [VerveineJ checkout]
#   The checkouts can also be given by the environment variables FAMEJAVA_DIR and VERVEINEJ_DIR
#   (arguments win over variables, variables over the default paths below).
# Rerun it after the model classes are regenerated upstream (e.g. moosetechnology/Famix#1163).
set -euo pipefail

W=/home/anquetil/Documents/RMod/Tools/workspace.eclipse
FAME=${1:-${FAMEJAVA_DIR:-$W/FameJava}}
VJ=${2:-${VERVEINEJ_DIR:-$W/verveinej}}
OUT=$(cd "$(dirname "$0")" && pwd)          # the jars are written next to this script
TMP=$(mktemp -d); trap 'rm -rf "$TMP"' EXIT
# Compiled for Java 21 so the jars run on 21 and later (the parser runs on 25, Corese targets 21).
RELEASE=21

# Sources come from the last commit of each checkout (git archive), not the working tree:
# uncommitted local edits are left out, and the commit id in the jar name says exactly what was built.
# Plain javac instead of the projects' Gradle builds: no network and no Gradle plugins needed.

# 1. FameJava
fc=$(git -C "$FAME" rev-parse --short HEAD)
mkdir -p "$TMP/fame/src" "$TMP/fame/classes"
git -C "$FAME" archive HEAD lib/src/main/java | tar -x -C "$TMP/fame/src"
git -C "$FAME" show HEAD:lib/lib/akuhn-util-r28011.jar > "$OUT/akuhn-util-r28011.jar"
find "$TMP/fame/src" -name '*.java' > "$TMP/fame/files"
javac -nowarn --release $RELEASE -encoding UTF-8 -cp "$OUT/akuhn-util-r28011.jar" -d "$TMP/fame/classes" @"$TMP/fame/files"
rm -f "$OUT"/fame-java-*.jar               # keep only the jar of the current commit
jar --create --file "$OUT/fame-java-$fc.jar" -C "$TMP/fame/classes" .

# 2. FamixJava model classes: only app/src/main/java/org/moosetechnology/model/famix of VerveineJ.
#    They depend on FameJava and the JDK only.
vc=$(git -C "$VJ" rev-parse --short HEAD)
mkdir -p "$TMP/model/src" "$TMP/model/classes"
git -C "$VJ" archive HEAD app/src/main/java/org/moosetechnology/model/famix | tar -x -C "$TMP/model/src"
find "$TMP/model/src" -name '*.java' > "$TMP/model/files"
javac -nowarn --release $RELEASE -encoding UTF-8 -cp "$OUT/fame-java-$fc.jar" -d "$TMP/model/classes" @"$TMP/model/files"
rm -f "$OUT"/famix-java-model-*.jar        # keep only the jars of the current commit
jar --create --file "$OUT/famix-java-model-$vc.jar" -C "$TMP/model/classes" .
( cd "$TMP/model/src/app/src/main/java" && jar --create --file "$OUT/famix-java-model-$vc-sources.jar" . )

echo "FameJava $fc, VerveineJ model $vc:"; ls -la "$OUT"/*.jar
