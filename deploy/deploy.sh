#!/usr/bin/env bash
# Run on the box as `morel` user. Pulls, builds, restarts.
set -euo pipefail

cd /opt/morel-cookbook

echo "==> Pulling"
git pull --ff-only

echo "==> Building site"
./gradlew :server:buildSite --no-daemon

echo "==> Building server distribution"
./gradlew :server:installDist --no-daemon

echo "==> Restarting"
sudo systemctl restart morel-cookbook
sudo systemctl --no-pager status morel-cookbook | head -20
