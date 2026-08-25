#!/usr/bin/env bash
# Run once on a fresh Ubuntu 24.04 box as root.
# Installs Java 21, git, Caddy, firejail, creates users, clones repo,
# builds Morel, installs systemd unit.
set -euo pipefail

REPO_URL="${REPO_URL:-https://github.com/spiculedata/morel-cookbook.git}"
MOREL_URL="${MOREL_URL:-https://github.com/hydromatic/morel.git}"
MOREL_TAG="${MOREL_TAG:-morel-0.9.0}"
DOMAIN="${DOMAIN:-morel.concepttocloud.com}"

log() { echo "==> $*"; }

log "Installing packages"
apt-get update -qq
DEBIAN_FRONTEND=noninteractive apt-get install -y -qq \
  git curl ca-certificates openjdk-21-jdk maven firejail ufw \
  debian-keyring debian-archive-keyring apt-transport-https

log "Installing Caddy"
curl -fsSL 'https://dl.cloudsmith.io/public/caddy/stable/gpg.key' \
  | gpg --dearmor -o /usr/share/keyrings/caddy-stable-archive-keyring.gpg
curl -fsSL 'https://dl.cloudsmith.io/public/caddy/stable/debian.deb.txt' \
  > /etc/apt/sources.list.d/caddy-stable.list
apt-get update -qq
DEBIAN_FRONTEND=noninteractive apt-get install -y -qq caddy

log "Creating user"
# -M so useradd doesn't clobber /opt/morel-cookbook (we may have already rsync'd).
id -u morel >/dev/null 2>&1 || useradd -r -M -d /opt/morel-cookbook -s /bin/bash morel
mkdir -p /opt/morel-cookbook
chown -R morel:morel /opt/morel-cookbook

log "Cloning repo into /opt/morel-cookbook (skipped if already populated)"
if [ ! -d /opt/morel-cookbook/.git ] && [ -z "$(ls -A /opt/morel-cookbook 2>/dev/null)" ]; then
  sudo -u morel git clone "$REPO_URL" /opt/morel-cookbook
fi

log "Cloning and building Morel $MOREL_TAG"
if [ ! -d /opt/morel-cookbook/morel/.git ]; then
  sudo -u morel git clone "$MOREL_URL" /opt/morel-cookbook/morel
fi
sudo -u morel bash -c "cd /opt/morel-cookbook/morel && git fetch --tags && git checkout $MOREL_TAG && ./mvnw install -DskipTests -q && ./mvnw -DskipTests dependency:build-classpath -Dmdep.outputFile=target/classpath.txt compile test-compile -q"

log "Installing systemd unit"
cp /opt/morel-cookbook/deploy/systemd/morel-cookbook.service /etc/systemd/system/
systemctl daemon-reload
systemctl enable morel-cookbook

log "Configuring Caddy"
cat > /etc/caddy/Caddyfile <<EOF
$DOMAIN {
  encode zstd gzip
  reverse_proxy localhost:8080
}
EOF
systemctl reload caddy || systemctl restart caddy

log "Firewall"
ufw --force reset >/dev/null
ufw default deny incoming
ufw default allow outgoing
ufw allow 22/tcp
ufw allow 80/tcp
ufw allow 443/tcp
ufw --force enable

log "Bootstrap complete. Run deploy.sh to build and start the service."
