# Load Balancer Service

## Overview

The Load Balancer service distributes sensor data from `device-data-simulator` instances to multiple `monitoring-service` replicas using queue-based load balancing.

## Architecture

1. **Device Data Simulators** (multiple instances) → Send to `sensor.data.queue`
2. **Load Balancer** → Listens to `sensor.data.queue`, distributes to `sensor.data.replica1`, `sensor.data.replica2`, etc.
3. **Monitoring Service** (multiple replicas) → Each listens to its own queue (`sensor.data.replica{{.Task.Slot}}`)

## Load Balancing Algorithm

The load balancer uses **queue-based load balancing**:
- Checks RabbitMQ API for queue lengths (ready + unacked messages)
- Selects the queue with the **lowest load**
- If multiple queues have equal load, uses **least recently used (LRU)**

## Configuration

### Environment Variables

- `REPLICA_SERVICE_NAME`: Docker Swarm service name (default: `a1_monitoring-service`)
- `REPLICA_QUEUE_PREFIX`: Prefix for replica queues (default: `sensor.data.replica`)
- `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USER`, `RABBITMQ_PASSWORD`: RabbitMQ connection
- `rabbitmq.api.url`: RabbitMQ Management API URL (default: `http://rabbitmq:15672/api/queues`)

### Docker Swarm Integration

The load balancer:
- Polls Docker Swarm API every 5 seconds to discover replica count
- Automatically creates queues for new replicas
- Uses `dockersock-proxy` to access Docker Swarm API safely

## Usage

### With Docker Swarm

```bash
# Initialize Docker Swarm (if not already initialized)
docker swarm init

# Deploy the stack
docker stack deploy -c docker-compose.yml a1

# Scale monitoring-service replicas
docker service scale a1_monitoring-service=5

# View services
docker service ls
```

### With Docker Compose (for testing)

For testing without Docker Swarm, you can use regular docker-compose, but you'll need to:
1. Remove `deploy.replicas` from docker-compose.yml
2. Manually set `REPLICA_QUEUE` environment variable for each monitoring-service instance
3. Use different queue names for each instance

## Queue Names

- Input queue: `sensor.data.queue` (from device-data-simulator)
- Replica queues: `sensor.data.replica1`, `sensor.data.replica2`, `sensor.data.replica3`, etc.

Each monitoring-service replica listens to its own queue based on Docker Swarm task slot.




