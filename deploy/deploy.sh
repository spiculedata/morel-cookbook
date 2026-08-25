#!/usr/bin/env bash
# Run on the box as `morel` user. Pulls, syncs the Morel runtime, builds, restarts.
set -euo pipefail

# Keep in step with MOREL_TAG in bootstrap.sh. The recipes quote Morel's output
# verbatim, so the runtime version is part of the deployment, not an environment
# detail — deploying content built against a newer Morel onto an older runtime
# silently breaks the playground.
MOREL_TAG="${MOREL_TAG:-morel-0.9.0}"

cd /opt/morel-cookbook

echo "==> Pulling"
git pull --ff-only

echo "==> Syncing Morel runtime to $MOREL_TAG"
cd /opt/morel-cookbook/morel
git fetch --tags --quiet
current="$(git describe --tags --exact-match 2>/dev/null || echo none)"
if [ "$current" = "$MOREL_TAG" ]; then
  echo "    already at $MOREL_TAG, skipping rebuild"
else
  echo "    $current -> $MOREL_TAG (rebuilding, this takes a few minutes)"
  git checkout --quiet "$MOREL_TAG"
  ./mvnw install -DskipTests -q
  ./mvnw -DskipTests dependency:build-classpath \
    -Dmdep.outputFile=target/classpath.txt compile test-compile -q
fi
cd /opt/morel-cookbook

echo "==> Building site"
./gradlew :server:buildSite --no-daemon

echo "==> Building server distribution"
./gradlew :server:installDist --no-daemon

echo "==> Restarting"
sudo systemctl restart morel-cookbook
sudo systemctl --no-pager status morel-cookbook | head -20

echo "==> Smoke test"
sleep 3
if curl -fsS --max-time 15 -X POST localhost:8080/run \
     -H 'Content-Type: application/json' \
     -d '{"source":"from i in [1..3] yield i * 2;"}' | grep -q '\[2,4,6\]'; then
  echo "    playground OK (0.9 range syntax evaluated)"
else
  echo "    SMOKE TEST FAILED — playground did not return the expected result" >&2
  exit 1
fi
