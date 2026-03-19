#!/usr/bin/env bash
# =============================================================
# deploy.sh — Full setup: Kafka + Spring Boot producer/consumer
# on a k3d cluster
# =============================================================
set -euo pipefail

CLUSTER_NAME="${1:-mycluster}"   # pass your k3d cluster name as arg
KAFKA_NS="kafka"
APPS_NS="apps"
PRODUCER_IMAGE="kafka-producer:1.0.0"
CONSUMER_IMAGE="kafka-consumer:1.0.0"

echo "========================================"
echo " Kafka + Spring Boot demo on k3d"
echo " Cluster: $CLUSTER_NAME"
echo "========================================"

# ---- 0. Pre-flight checks ----
for cmd in k3d kubectl helm docker; do
  command -v "$cmd" &>/dev/null || { echo "ERROR: $cmd not found. Install it first."; exit 1; }
done

# ---- 1. Ensure cluster is running ----
if ! k3d cluster list | grep -q "^$CLUSTER_NAME "; then
  echo "[1/7] Creating k3d cluster '$CLUSTER_NAME'..."
  k3d cluster create "$CLUSTER_NAME" --agents 1
else
  echo "[1/7] Cluster '$CLUSTER_NAME' already exists."
fi

kubectl config use-context "k3d-$CLUSTER_NAME"

# ---- 2. Create namespaces ----
echo "[2/7] Applying namespaces..."
kubectl apply -f k8s/00-namespace.yaml

# ---- 3. Install Kafka via Helm ----
echo "[3/7] Installing Kafka (Bitnami)..."
helm repo add bitnami https://charts.bitnami.com/bitnami 2>/dev/null || true
helm repo update

helm upgrade --install kafka bitnami/kafka \
  --namespace "$KAFKA_NS" \
  --values k8s/01-kafka-values.yaml \
  --wait --timeout 5m

echo "    Kafka installed. Waiting for broker readiness..."
kubectl rollout status statefulset/kafka-controller -n "$KAFKA_NS" --timeout=3m

# ---- 4. Build Docker images ----
echo "[4/7] Building Docker images..."
docker build -t "$PRODUCER_IMAGE" ./kafka-producer
docker build -t "$CONSUMER_IMAGE" ./kafka-consumer

# ---- 5. Import images into k3d ----
echo "[5/7] Importing images into k3d cluster..."
k3d image import "$PRODUCER_IMAGE" -c "$CLUSTER_NAME"
k3d image import "$CONSUMER_IMAGE" -c "$CLUSTER_NAME"

# ---- 6. Deploy Spring Boot apps ----
echo "[6/7] Deploying producer and consumer..."
kubectl apply -f k8s/02-producer-deployment.yaml
kubectl apply -f k8s/03-consumer-deployment.yaml

kubectl rollout status deployment/kafka-producer -n "$APPS_NS" --timeout=3m
kubectl rollout status deployment/kafka-consumer -n "$APPS_NS" --timeout=3m

echo "[7/7] All done! Port-forwarding for testing..."
echo ""
echo "  Run in separate terminals:"
echo "    kubectl port-forward svc/kafka-producer 8081:8080 -n apps"
echo "    kubectl port-forward svc/kafka-consumer 8082:8080 -n apps"
echo ""
echo "  Then test:"
echo '    curl -s -X POST http://localhost:8081/api/messages \'
echo '      -H "Content-Type: application/json" \'
echo '      -d '"'"'{"key":"k1","message":"Hello Kafka!"}'"'"
echo ""
echo '    curl -s http://localhost:8082/api/messages | python -m json.tool'
