#!/usr/bin/env bash
# Compiles :domain:model (a plain JVM library with no dependencies) together with the
# host assertions and runs them. Needs kotlinc on PATH, and since r32a one jar:
#
# The template parser (framework/asset-manager, AppSettingTemplateParser.kt) is compiled in
# too. It uses org.json, which ships inside Android but not on a desktop JVM, so it compiles
# here against the reference org.json — org.json:json 20240303 from Maven Central, saved as
# tools/host-tests/lib/json.jar. That folder is gitignored: F-Droid's scanner rejects binary
# jars in the source tree, so the jar is a local download and never committed.
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
OUT="$(mktemp -d)"
trap 'rm -rf "$OUT"' EXIT

JSON_JAR="$ROOT/tools/host-tests/lib/json.jar"

# Refuse rather than skip: a run without the parser tests must not read as a pass.
if [[ ! -f "$JSON_JAR" ]]; then
  echo "missing $JSON_JAR" >&2
  echo "download https://repo1.maven.org/maven2/org/json/json/20240303/json-20240303.jar" >&2
  echo "and save it there as json.jar" >&2
  exit 2
fi

kotlinc -nowarn -cp "$JSON_JAR" -d "$OUT/tests.jar" \
  "$ROOT"/domain/model/src/main/kotlin/com/android/geto/domain/model/*.kt \
  "$ROOT"/framework/asset-manager/src/main/kotlin/com/android/geto/framework/assetmanager/AppSettingTemplateParser.kt \
  "$ROOT"/tools/host-tests/DomainLogicTests.kt

# IMD_ROOT lets the parser tests read the real AppSettingTemplates.json.
IMD_ROOT="$ROOT" kotlin -cp "$OUT/tests.jar:$JSON_JAR" DomainLogicTestsKt
