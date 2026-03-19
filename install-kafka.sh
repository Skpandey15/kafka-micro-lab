#!/bin/bash
set -e
export PATH="$HOME/bin:$PATH"

echo "=== Creating namespaces ==="
kubectl apply -f /mnt/d/Kafka/k8s/00-namespace.yaml

echo "=== Adding Bitnami Helm repo ==="
helm repo add bitnami https://charts.bitnami.com/bitnami 2>/dev/null || true
helm repo update

echo "=== Installing Kafka ==="
helm upgrade --install kafka bitnami/kafka \
  --namespace kafka \
  --values /mnt/d/Kafka/k8s/01-kafka-values.yaml \
  --wait --timeout 5m

echo "=== Kafka pods ==="
kubectl get pods -n kafka

echo "=== Kafka services ==="
kubectl get svc -n kafka

echo "=== Done ==="
