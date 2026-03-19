#!/bin/bash
set -e
export PATH="$HOME/bin:$PATH"

echo "========================================="
echo " Deploying Kafka + Producer + Consumer"
echo "========================================="

# ---- 1. Kafka ----
echo "[1/4] Deploying Kafka..."
kubectl apply -f /mnt/d/Kafka/k8s/00-namespace.yaml
kubectl apply -f /mnt/d/Kafka/k8s/01-kafka.yaml

echo "      Waiting for Kafka pod to be ready..."
kubectl rollout status statefulset/kafka -n kafka --timeout=5m

echo "      Waiting for test-topic job..."
kubectl wait --for=condition=complete job/kafka-create-topic -n kafka --timeout=3m 2>/dev/null || true

echo "      Kafka pods:"
kubectl get pods -n kafka

# ---- 2. Build Docker images ----
echo "[2/4] Building Spring Boot images..."
docker build -t kafka-producer:1.0.0 /mnt/d/Kafka/kafka-producer 2>&1 | tail -5
docker build -t kafka-consumer:1.0.0 /mnt/d/Kafka/kafka-consumer 2>&1 | tail -5

# ---- 3. Import images into k3d ----
echo "[3/4] Importing images into k3d..."
k3d image import kafka-producer:1.0.0 -c micro-lab
k3d image import kafka-consumer:1.0.0 -c micro-lab

# ---- 4. Deploy apps ----
echo "[4/4] Deploying producer and consumer..."
kubectl apply -f /mnt/d/Kafka/k8s/02-producer-deployment.yaml
kubectl apply -f /mnt/d/Kafka/k8s/03-consumer-deployment.yaml

kubectl rollout status deployment/kafka-producer -n apps --timeout=3m
kubectl rollout status deployment/kafka-consumer -n apps --timeout=3m

echo ""
echo "========================================="
echo " All deployed! Summary:"
echo "========================================="
kubectl get pods -n kafka
kubectl get pods -n apps
kubectl get svc -n kafka
kubectl get svc -n apps
echo ""
echo " To test, run in two terminals:"
echo "   kubectl port-forward svc/kafka-producer 8081:8080 -n apps"
echo "   kubectl port-forward svc/kafka-consumer 8082:8080 -n apps"
echo ""
echo " Send a message:"
echo '   curl -s -X POST http://localhost:8081/api/messages -H "Content-Type: application/json" -d '"'"'{"key":"k1","message":"Hello Kafka!"}'"'"
echo " Read messages:"
echo "   curl -s http://localhost:8082/api/messages | python3 -m json.tool"
