# Kafka on k3d — Spring Boot Producer & Consumer

A complete setup for running **Apache Kafka 3.9 (KRaft mode)** in a local **k3d** Kubernetes cluster, with two **Spring Boot** microservices (Producer & Consumer) tested end-to-end.

---

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     k3d Cluster: micro-lab                  │
│                                                             │
│  ┌──────────────┐     ┌─────────────────┐                  │
│  │  namespace:  │     │  namespace: apps │                  │
│  │    kafka     │     │                 │                   │
│  │              │     │ kafka-producer  │──POST /api/msgs   │
│  │  kafka-0     │◄────│                 │                   │
│  │  (KRaft)     │     │ kafka-consumer  │──GET  /api/msgs   │
│  │  port: 9092  │────►│                 │                   │
│  └──────────────┘     └─────────────────┘                  │
└─────────────────────────────────────────────────────────────┘
```

| Component | Image | Namespace | Port |
|-----------|-------|-----------|------|
| Kafka 3.9 (KRaft, no Zookeeper) | `apache/kafka:3.9.0` | `kafka` | 9092 |
| Spring Boot Producer | `kafka-producer:1.0.0` | `apps` | 8080 |
| Spring Boot Consumer | `kafka-consumer:1.0.0` | `apps` | 8080 |

**Kafka Topic:** `test-topic` (3 partitions, replication factor 1)

---

## Prerequisites

| Tool | Purpose |
|------|---------|
| WSL2 (Ubuntu) | Linux runtime on Windows |
| k3d | Kubernetes in Docker |
| kubectl | Kubernetes CLI |
| Docker | Container runtime |
| Helm | Kubernetes package manager |
| Java 17 | Spring Boot build |
| Maven | Build tool |

---

## Project Structure

```
D:/Kafka/
├── README.md
├── deploy-all.sh                  # One-shot deploy script
├── install-helm.sh                # Helm installer (no sudo)
├── install-kafka.sh               # Kafka-only deploy
├── reinstall-kafka.sh             # Reinstall Kafka from scratch
│
├── k8s/
│   ├── 00-namespace.yaml          # Creates kafka + apps namespaces
│   ├── 01-kafka.yaml              # Kafka StatefulSet + Services + topic Job
│   ├── 02-producer-deployment.yaml # Producer Deployment + Service
│   └── 03-consumer-deployment.yaml # Consumer Deployment + Service
│
├── kafka-producer/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/producer/
│       │   ├── KafkaProducerApplication.java
│       │   ├── controller/MessageController.java
│       │   └── service/KafkaProducerService.java
│       └── resources/application.yaml
│
└── kafka-consumer/
    ├── Dockerfile
    ├── pom.xml
    └── src/main/
        ├── java/com/example/consumer/
        │   ├── KafkaConsumerApplication.java
        │   ├── consumer/KafkaMessageConsumer.java
        │   └── controller/MessageController.java
        └── resources/application.yaml
```

---

## Step 1 — Install Helm (in WSL)

```bash
# Install to ~/bin (no sudo needed)
mkdir -p ~/bin
curl -fsSL https://raw.githubusercontent.com/helm/helm/main/scripts/get-helm-3 \
  | HELM_INSTALL_DIR=$HOME/bin USE_SUDO=false bash

# Add to PATH permanently
echo 'export PATH="$HOME/bin:$PATH"' >> ~/.bashrc
source ~/.bashrc

# Verify
helm version
```

---

## Step 2 — Deploy Everything (One Command)

```bash
bash /mnt/d/Kafka/deploy-all.sh
```

This script does:
1. Creates `kafka` and `apps` namespaces
2. Deploys Kafka 3.9 (KRaft StatefulSet)
3. Creates `test-topic` via a Kubernetes Job
4. Builds Spring Boot Docker images
5. Imports images into k3d cluster (`micro-lab`)
6. Deploys Producer and Consumer

---

## Step 3 — Manual Deploy (Step-by-Step)

### 3.1 Create Namespaces + Deploy Kafka

```bash
kubectl apply -f /mnt/d/Kafka/k8s/00-namespace.yaml
kubectl apply -f /mnt/d/Kafka/k8s/01-kafka.yaml

# Wait for Kafka to be ready
kubectl rollout status statefulset/kafka -n kafka --timeout=5m

# Wait for topic creation job
kubectl wait --for=condition=complete job/kafka-create-topic -n kafka --timeout=3m
```

### 3.2 Build Docker Images

```bash
docker build -t kafka-producer:1.0.0 /mnt/d/Kafka/kafka-producer
docker build -t kafka-consumer:1.0.0 /mnt/d/Kafka/kafka-consumer
```

### 3.3 Import Images into k3d

```bash
k3d image import kafka-producer:1.0.0 -c micro-lab
k3d image import kafka-consumer:1.0.0 -c micro-lab
```

### 3.4 Deploy Spring Boot Apps

```bash
kubectl apply -f /mnt/d/Kafka/k8s/02-producer-deployment.yaml
kubectl apply -f /mnt/d/Kafka/k8s/03-consumer-deployment.yaml

kubectl rollout status deployment/kafka-producer -n apps --timeout=3m
kubectl rollout status deployment/kafka-consumer -n apps --timeout=3m
```

---

## Kubernetes Manifests

### `00-namespace.yaml`

```yaml
apiVersion: v1
kind: Namespace
metadata:
  name: kafka
---
apiVersion: v1
kind: Namespace
metadata:
  name: apps
```

### `01-kafka.yaml` — Kafka StatefulSet (KRaft Mode)

```yaml
apiVersion: apps/v1
kind: StatefulSet
metadata:
  name: kafka
  namespace: kafka
spec:
  serviceName: kafka-headless
  replicas: 1
  selector:
    matchLabels:
      app: kafka
  template:
    metadata:
      labels:
        app: kafka
    spec:
      containers:
        - name: kafka
          image: apache/kafka:3.9.0
          ports:
            - containerPort: 9092  # client
            - containerPort: 9093  # controller
          env:
            - name: KAFKA_NODE_ID
              value: "1"
            - name: KAFKA_PROCESS_ROLES
              value: "broker,controller"
            - name: KAFKA_LISTENERS
              value: "PLAINTEXT://:9092,CONTROLLER://:9093"
            - name: KAFKA_ADVERTISED_LISTENERS
              value: "PLAINTEXT://kafka.kafka.svc.cluster.local:9092"
            - name: KAFKA_CONTROLLER_LISTENER_NAMES
              value: "CONTROLLER"
            - name: KAFKA_LISTENER_SECURITY_PROTOCOL_MAP
              value: "PLAINTEXT:PLAINTEXT,CONTROLLER:PLAINTEXT"
            - name: KAFKA_CONTROLLER_QUORUM_VOTERS
              value: "1@localhost:9093"
            - name: KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR
              value: "1"
            - name: KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR
              value: "1"
            - name: KAFKA_TRANSACTION_STATE_LOG_MIN_ISR
              value: "1"
            - name: KAFKA_LOG_DIRS
              value: "/var/lib/kafka/data"
            - name: KAFKA_AUTO_CREATE_TOPICS_ENABLE
              value: "true"
            - name: KAFKA_CLUSTER_ID
              value: "MkU3OEVBNTcwNTJENDM2Qg"
          resources:
            requests:
              cpu: 250m
              memory: 512Mi
            limits:
              cpu: 1000m
              memory: 1Gi
          volumeMounts:
            - name: data
              mountPath: /var/lib/kafka/data
  volumeClaimTemplates:
    - metadata:
        name: data
      spec:
        accessModes: ["ReadWriteOnce"]
        resources:
          requests:
            storage: 1Gi
---
apiVersion: v1
kind: Service
metadata:
  name: kafka
  namespace: kafka
spec:
  selector:
    app: kafka
  ports:
    - name: client
      port: 9092
      targetPort: 9092
  type: ClusterIP
---
apiVersion: v1
kind: Service
metadata:
  name: kafka-headless
  namespace: kafka
spec:
  selector:
    app: kafka
  clusterIP: None
  ports:
    - name: client
      port: 9092
    - name: controller
      port: 9093
---
# Job to pre-create the topic
apiVersion: batch/v1
kind: Job
metadata:
  name: kafka-create-topic
  namespace: kafka
spec:
  ttlSecondsAfterFinished: 120
  template:
    spec:
      restartPolicy: OnFailure
      initContainers:
        - name: wait-for-kafka
          image: busybox:1.36
          command: ['sh','-c','until nc -z kafka.kafka.svc.cluster.local 9092; do sleep 3; done']
      containers:
        - name: create-topic
          image: apache/kafka:3.9.0
          command:
            - /opt/kafka/bin/kafka-topics.sh
            - --bootstrap-server
            - kafka.kafka.svc.cluster.local:9092
            - --create
            - --if-not-exists
            - --topic
            - test-topic
            - --partitions
            - "3"
            - --replication-factor
            - "1"
```

---

## Spring Boot — Producer

### `application.yaml`

```yaml
server:
  port: 8080

spring:
  application:
    name: kafka-producer
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:kafka.kafka.svc.cluster.local:9092}
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.apache.kafka.common.serialization.StringSerializer
      acks: all
      retries: 3
      properties:
        enable.idempotence: true

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

### `KafkaProducerService.java`

```java
@Service
public class KafkaProducerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC = "test-topic";

    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(String key, String message) {
        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, key, message);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Message sent: key={}, message={}, offset={}",
                        key, message, result.getRecordMetadata().offset());
            } else {
                log.error("Failed to send message: key={}, message={}", key, message, ex);
            }
        });
    }
}
```

### `MessageController.java` (Producer)

```java
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final KafkaProducerService producerService;

    public MessageController(KafkaProducerService producerService) {
        this.producerService = producerService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> sendMessage(@RequestBody Map<String, String> request) {
        String message = request.getOrDefault("message", "Hello from producer!");
        String key = request.getOrDefault("key", UUID.randomUUID().toString());
        producerService.sendMessage(key, message);
        return ResponseEntity.accepted().body(Map.of(
                "status", "sent",
                "key", key,
                "message", message,
                "topic", "test-topic"
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "Producer is running"));
    }
}
```

---

## Spring Boot — Consumer

### `application.yaml`

```yaml
server:
  port: 8080

spring:
  application:
    name: kafka-consumer
  kafka:
    bootstrap-servers: ${KAFKA_BOOTSTRAP_SERVERS:kafka.kafka.svc.cluster.local:9092}
    consumer:
      group-id: consumer-group
      auto-offset-reset: earliest
      key-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      value-deserializer: org.apache.kafka.common.serialization.StringDeserializer
      enable-auto-commit: false
    listener:
      ack-mode: manual

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

### `KafkaMessageConsumer.java`

```java
@Component
public class KafkaMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(KafkaMessageConsumer.class);

    private final CopyOnWriteArrayList<Map<String, Object>> receivedMessages = new CopyOnWriteArrayList<>();

    @KafkaListener(topics = "test-topic", groupId = "consumer-group")
    public void consume(ConsumerRecord<String, String> record, Acknowledgment ack) {
        log.info("Received: key={}, value={}, partition={}, offset={}",
                record.key(), record.value(), record.partition(), record.offset());

        receivedMessages.add(Map.of(
                "key",       record.key() != null ? record.key() : "",
                "value",     record.value(),
                "partition", record.partition(),
                "offset",    record.offset(),
                "timestamp", Instant.ofEpochMilli(record.timestamp()).toString()
        ));

        if (receivedMessages.size() > 100) receivedMessages.remove(0);
        ack.acknowledge();
    }

    public List<Map<String, Object>> getReceivedMessages() {
        List<Map<String, Object>> copy = new ArrayList<>(receivedMessages);
        Collections.reverse(copy); // most-recent first
        return copy;
    }
}
```

### `MessageController.java` (Consumer)

```java
@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final KafkaMessageConsumer consumer;

    public MessageController(KafkaMessageConsumer consumer) {
        this.consumer = consumer;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getMessages() {
        List<Map<String, Object>> messages = consumer.getReceivedMessages();
        return ResponseEntity.ok(Map.of(
                "total", messages.size(),
                "messages", messages
        ));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "Consumer is running"));
    }
}
```

---

## Dockerfile (same for both apps)

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apk add --no-cache maven && mvn package -DskipTests -q

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## Testing

### Port-Forward (run in two separate terminals)

```bash
# Terminal 1 — Producer
kubectl port-forward svc/kafka-producer 8081:8080 -n apps

# Terminal 2 — Consumer
kubectl port-forward svc/kafka-consumer 8082:8080 -n apps
```

### Health Check

```bash
curl -s http://localhost:8081/api/messages/health
# {"status":"Producer is running"}

curl -s http://localhost:8082/api/messages/health
# {"status":"Consumer is running"}
```

### Send Messages (INPUT)

```bash
# Use a JSON file to avoid bash special-character issues
cat > /tmp/msg.json << 'EOF'
{"key":"k1","message":"Hello Kafka from Spring Boot"}
EOF
curl -s -X POST http://localhost:8081/api/messages \
     -H "Content-Type: application/json" \
     -d @/tmp/msg.json | python3 -m json.tool
```

**Response:**
```json
{
    "status": "sent",
    "key": "k1",
    "message": "Hello Kafka from Spring Boot",
    "topic": "test-topic"
}
```

### Read Messages (OUTPUT)

```bash
curl -s http://localhost:8082/api/messages | python3 -m json.tool
```

**Response (actual test output — 2026-03-17):**
```json
{
    "total": 3,
    "messages": [
        {
            "key": "k3",
            "value": "Kafka on k3d works perfectly",
            "partition": 1,
            "offset": 0,
            "timestamp": "2026-03-17T08:40:54.154Z"
        },
        {
            "key": "k1",
            "value": "Hello Kafka from Spring Boot",
            "partition": 2,
            "offset": 0,
            "timestamp": "2026-03-17T08:40:54.119Z"
        },
        {
            "key": "k2",
            "value": "Second message to test-topic",
            "partition": 0,
            "offset": 0,
            "timestamp": "2026-03-17T08:40:22.780Z"
        }
    ]
}
```

> Messages are distributed across **3 partitions** (0, 1, 2) based on key hash — exactly as expected.

---

## Verify Cluster State

```bash
# Kafka
kubectl get all -n kafka

# Apps
kubectl get all -n apps
```

**Expected output:**

```
NAME          READY   STATUS    RESTARTS   AGE
pod/kafka-0   1/1     Running   0          18h

NAME                     TYPE        CLUSTER-IP     EXTERNAL-IP   PORT(S)
service/kafka            ClusterIP   10.43.32.188   <none>        9092/TCP
service/kafka-headless   ClusterIP   None           <none>        9092/TCP,9093/TCP

NAME                     READY   AGE
statefulset.apps/kafka   1/1     18h

---

NAME                                  READY   STATUS    RESTARTS   AGE
pod/kafka-consumer-5b5b69b586-hm6ch   1/1     Running   0          18h
pod/kafka-producer-577fb897dd-c57fx   1/1     Running   0          18h

NAME                     TYPE        CLUSTER-IP      PORT(S)
service/kafka-consumer   ClusterIP   10.43.117.17    8080/TCP
service/kafka-producer   ClusterIP   10.43.79.190    8080/TCP

NAME                             READY   UP-TO-DATE   AVAILABLE
deployment.apps/kafka-consumer   1/1     1            1
deployment.apps/kafka-producer   1/1     1            1
```

---

## Useful kubectl Commands

```bash
# View Kafka logs
kubectl logs statefulset/kafka -n kafka -f

# View Producer logs
kubectl logs deployment/kafka-producer -n apps -f

# View Consumer logs
kubectl logs deployment/kafka-consumer -n apps -f

# List Kafka topics (from inside cluster)
kubectl exec -it kafka-0 -n kafka -- \
  /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server localhost:9092 \
  --list

# Describe test-topic
kubectl exec -it kafka-0 -n kafka -- \
  /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server localhost:9092 \
  --describe --topic test-topic

# Consume from topic manually
kubectl exec -it kafka-0 -n kafka -- \
  /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 \
  --topic test-topic \
  --from-beginning

# Produce manually
kubectl exec -it kafka-0 -n kafka -- \
  /opt/kafka/bin/kafka-console-producer.sh \
  --bootstrap-server localhost:9092 \
  --topic test-topic
```

---

## Reinstall / Cleanup

```bash
# Delete everything and redeploy
bash /mnt/d/Kafka/reinstall-kafka.sh

# Delete manually
kubectl delete namespace kafka
kubectl delete namespace apps
```

---

## Key Design Decisions

| Decision | Choice | Reason |
|----------|--------|--------|
| Kafka mode | KRaft (no Zookeeper) | Simpler, modern, fewer pods |
| Kafka image | `apache/kafka:3.9.0` | Official image, no registry auth |
| Helm for Kafka | No (plain YAML) | Bitnami chart requires registry auth |
| Namespace | Separate (`kafka` / `apps`) | Clean separation of concerns |
| Image pull | `imagePullPolicy: Never` | Images imported directly into k3d |
| Consumer ACK | Manual (`ack-mode: manual`) | Reliable message processing |
| Topic partitions | 3 | Demonstrates partition distribution |

---

## API Reference

### Producer — `POST http://localhost:8081/api/messages`

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `key` | string | No | Message key (used for partition routing) |
| `message` | string | Yes | Message body |

### Consumer — `GET http://localhost:8082/api/messages`

Returns last 100 received messages (most recent first).

| Field | Type | Description |
|-------|------|-------------|
| `total` | int | Number of messages received |
| `messages[].key` | string | Message key |
| `messages[].value` | string | Message body |
| `messages[].partition` | int | Kafka partition number |
| `messages[].offset` | long | Offset within partition |
| `messages[].timestamp` | ISO-8601 | Message timestamp |

---

*Tested on k3d v5.x · Kafka 3.9.0 (KRaft) · Spring Boot 3.x · Java 17 · 2026-03-17*
