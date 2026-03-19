#!/bin/bash
set -e
export PATH="$HOME/bin:$PATH"

echo "=== Removing failed Kafka release ==="
helm uninstall kafka -n kafka 2>/dev/null || true

echo "=== Reinstalling Kafka with pinned image ==="
helm upgrade --install kafka bitnami/kafka \
  --namespace kafka \
  --values /mnt/d/Kafka/k8s/01-kafka-values.yaml \
  --wait --timeout 8m

echo "=== Kafka pods ==="
kubectl get pods -n kafka

echo "=== Kafka services ==="
kubectl get svc -n kafka

echo "=== Done ==="
