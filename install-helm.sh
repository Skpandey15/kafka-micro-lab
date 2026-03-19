#!/bin/bash
set -e

echo "=== Installing Helm ==="
mkdir -p ~/bin
curl -fsSL https://get.helm.sh/helm-v3.16.4-linux-amd64.tar.gz -o /tmp/helm.tar.gz
tar -xzf /tmp/helm.tar.gz -C /tmp
mv /tmp/linux-amd64/helm ~/bin/helm
chmod +x ~/bin/helm
export PATH="$HOME/bin:$PATH"

# Add to .bashrc only if not already there
grep -qxF 'export PATH="$HOME/bin:$PATH"' ~/.bashrc || echo 'export PATH="$HOME/bin:$PATH"' >> ~/.bashrc

echo "Helm installed: $(~/bin/helm version --short)"
