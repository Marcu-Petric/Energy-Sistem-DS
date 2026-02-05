# Distributed Energy Management System

A microservices-based distributed system for managing energy monitoring devices, user accounts, and real-time data processing. This project demonstrates a complete distributed architecture with custom load balancing, real-time communication, AI-powered support, and event-driven data synchronization.

## What This System Does

This application provides a platform where users can:
- Register and login to their accounts
- Create and manage energy monitoring devices with consumption limits
- View real-time sensor data and consumption history
- Receive instant notifications when devices exceed consumption limits
- Chat with customer support using both rule-based and AI-powered responses
- Admins can manage all users and devices across the system

## System Architecture

The system is built using a microservices architecture with nine main components:

### 1. Authorization Service

Handles user authentication. Users register or login and receive a JWT token that proves their identity. The service uses Spring Security with BCrypt password hashing and generates JWT tokens with user information and roles.

### 2. User Management Service

Stores and manages user profiles including names and birthdates. Regular users can view and update their own profiles. Administrators can view and manage all users in the system. This service maintains its own PostgreSQL database.

### 3. Device Management Service

Manages energy monitoring devices. Users can create devices, set maximum consumption limits, and view their device list. Administrators can manage all devices across all users. Each device has a unique serial number and belongs to a specific user.

### 4. Monitoring Service

Receives sensor readings from devices, stores measurements in a database, and checks for overconsumption. When a device exceeds its maximum consumption limit, the service triggers a notification. Two instances of this service run simultaneously for load balancing and high availability. Each instance has its own RabbitMQ queue for receiving sensor data.

### 5. Custom Load Balancer

A custom-built load balancer that distributes incoming sensor data to multiple monitoring service instances. The load balancer uses a queue-based algorithm: it checks the number of messages waiting in each monitoring service's RabbitMQ queue and sends new data to the instance with fewer pending messages. The load balancer also implements sticky sessions, ensuring that all data from the same device always goes to the same monitoring service instance. This maintains data consistency and makes it easier to track device history.

### 6. Customer Support Service

Provides customer support through two methods: rule-based responses and AI-powered chat. The service handles WebSocket connections for real-time communication. It also sends device overconsumption notifications to users via WebSocket. The service integrates with Google Gemini API for generating intelligent responses when user messages don't match predefined rules.

### 7. Device Data Simulator

Simulates energy monitoring devices by generating random sensor readings and sending them to the system. Two simulator instances run to test the load balancing and system capacity. The simulator sends data through RabbitMQ to the load balancer, which then distributes it to monitoring services.

### 8. Frontend

A React-based web application that provides the user interface. Users can manage their accounts, create and view devices, see consumption graphs, chat with support, and receive real-time notifications. The frontend uses WebSocket connections for real-time updates and communicates with backend services through REST APIs.

### 9. Traefik API Gateway

Acts as a reverse proxy and API gateway. All requests from the frontend go through Traefik, which routes them to the appropriate microservice. Traefik validates JWT tokens before allowing access to protected endpoints. It extracts user information from valid tokens and injects it as HTTP headers so backend services know who is making the request. Traefik also handles WebSocket connections, routing them to the customer support service.

## Authentication and Security

The system uses JWT-based authentication. When a user logs in, the authorization service generates a JWT token containing the user's ID, username, and role. The frontend stores this token and includes it in every API request.

Traefik validates the token before forwarding requests. If valid, it extracts information from the token and adds three custom headers to the request:
- X-User-ID: The user's unique identifier
- X-Username: The username
- X-Role: Either USER or ADMIN

Backend services read these headers to identify the authenticated user. This means services don't need to parse JWT tokens themselves - Traefik handles all the token validation centrally.

The system implements role-based access control. Regular users can only manage their own devices and profiles. Administrators can manage all users and devices. Separate API endpoints exist for user operations versus admin operations to prevent privilege escalation.

## Data Synchronization

Services stay synchronized using RabbitMQ message queues. When a user is created in the authorization service, a message is published to notify other services. The user management service receives this message and creates a corresponding user profile. Similarly, when a device is created or updated, the device management service publishes a message that the monitoring service receives, allowing it to track which devices exist and their consumption limits.

This event-driven architecture ensures that all services have consistent data without requiring direct database access between services. Each service maintains its own database, following the database-per-service pattern.

## Load Balancing

The system runs two instances of the monitoring service to handle high volumes of sensor data. The custom load balancer distributes incoming data based on queue depth. It periodically checks how many messages are waiting in each monitoring service's RabbitMQ queue and routes new sensor readings to the instance with fewer pending messages.

The load balancer also implements sticky sessions. It maintains a mapping of device serial numbers to monitoring service instances. Once a device's data goes to a specific instance, all future data from that device goes to the same instance. This ensures that a device's complete history stays in one place and makes queries faster.

## Real-Time Communication

The system uses WebSocket connections for real-time features. WebSocket connections are established using the STOMP protocol over WebSocket, with SockJS as a fallback for browsers that don't support WebSocket natively.

There are two main WebSocket use cases:

First, device overconsumption notifications. When the monitoring service detects that a device has exceeded its consumption limit, it sends a message through RabbitMQ to the customer support service. The customer support service then sends a WebSocket message to the specific user who owns that device. The frontend receives this message instantly and displays a notification to the user.

Second, customer support chat. Users and administrators can chat in real-time through WebSocket connections. Messages are broadcast to all connected clients, creating a shared chat room. The customer support service handles WebSocket message routing using Spring's STOMP message broker.

## Customer Support Features

The customer support system has two response modes:

Rule-based responses handle ten specific keywords: hello, device, account, help, status, reset, delete, update, create, and info. When a user sends a message that exactly matches one of these keywords, the system responds with a predefined helpful message instantly.

For messages that don't match any rule, the system uses Google Gemini API to generate an intelligent response. The service sends the user's message to Gemini along with context about the system, and Gemini generates a helpful reply. This provides a natural language interface for users who need help beyond the predefined rules.

## Technology Stack

Backend services are built with Spring Boot and Java. Each microservice is a separate Spring Boot application that can be developed, tested, and deployed independently.

The frontend is built with React. It uses React Router for navigation, Axios for HTTP requests, and SockJS with STOMP for WebSocket connections. The frontend displays data using Recharts for graphs and React Bootstrap for UI components.

PostgreSQL databases store data for each service. Each microservice has its own database, ensuring data isolation and allowing services to use database schemas optimized for their specific needs.

RabbitMQ serves as the message broker for asynchronous communication between services. Services publish messages to exchanges, which route them to queues based on routing keys. Other services consume messages from their queues to stay synchronized.

Traefik acts as the API gateway and reverse proxy. It handles request routing, JWT validation, WebSocket proxying, and load balancing across service instances. Traefik uses a plugin for JWT validation that supports HS256 signing.

WebSocket communication uses STOMP over WebSocket. The Spring framework provides STOMP support on the backend, and the frontend uses the SockJS client library with STOMP.js for WebSocket connections.

Google Gemini API provides AI-powered responses for customer support. The customer support service makes HTTP requests to Gemini's REST API when user messages don't match predefined rules.

Docker and Docker Compose orchestrate all services. Each microservice has its own Dockerfile, and docker-compose.yml defines how all services work together, including networks, volumes, and environment variables.

## Running the System

### Prerequisites

You need Docker Desktop installed. The system runs entirely in Docker containers, so you don't need Java, Maven, or Node.js installed locally.

### Setup

First, create a `.env` file in the project root. Copy `env.example` to `.env` and fill in your values:
- JWT_SECRET: A secret key for signing JWT tokens
- DB_PASSWORD: Password for PostgreSQL databases
- RABBITMQ_PASSWORD: Password for RabbitMQ
- GEMINI_API_KEY: Your Google Gemini API key (get from https://aistudio.google.com/app/apikey)
- INTERNAL_SERVICE_API_KEY: A key for service-to-service communication

Also create `dynamic/secrets.yml` with your JWT secret for Traefik's JWT validation plugin.

### Starting the System

Run this command to start all services:

```bash
docker-compose up --build -d
```

This starts:
- Four PostgreSQL databases (one for each service that needs one)
- RabbitMQ message broker
- Authorization service
- User management service
- Device management service
- Two monitoring service instances
- Customer support service
- Load balancer
- Two device data simulators
- Traefik API gateway
- Frontend web application

### Accessing the System

Once all services are running:
- Frontend: http://localhost/
- API endpoints: http://localhost/api/*
- WebSocket: ws://localhost/ws
- Traefik dashboard: http://localhost:8080
- RabbitMQ management UI: http://localhost:15672

### API Documentation

Swagger documentation is available for backend services:
- Authorization service: http://localhost:8082/swagger-ui.html
- User management: http://localhost:8081/swagger-ui.html
- Device management: http://localhost:8083/swagger-ui.html

## Project Structure

```
A1/
├── authorization_service/         # JWT authentication service
├── user_management/               # User profile management
├── device_management/             # Device CRUD operations
├── monitoring_service/            # Sensor data processing and storage
├── Customer-Support-Microservice/ # WebSocket chat and AI support
├── LoadBalancer/                  # Custom queue-based load balancer
├── Device-Data-Simulator/          # Sensor data generator
├── front-end/                     # React web application
├── docker-compose.yml             # Service orchestration
├── traefik.yml                    # Traefik static configuration
├── dynamic/                       # Traefik dynamic routing rules
│   ├── path.yml                   # API routing configuration
│   └── secrets.yml                # JWT validation secret (not in git)
├── env.example                    # Environment variables template
└── README.md                      # This file
```

## Key Features Implemented

- Microservices architecture with independent services and databases
- JWT-based authentication with role-based access control
- Custom load balancer with queue-based routing and sticky sessions
- Real-time WebSocket communication for notifications and chat
- Event-driven data synchronization using RabbitMQ
- AI-powered customer support using Google Gemini API
- Rule-based response system with ten predefined keywords
- RESTful APIs for all service operations
- Docker containerization for easy deployment
- Traefik API gateway with JWT validation
- React frontend with real-time updates
- Swagger API documentation for all services
- Database-per-service pattern for data isolation
- Horizontal scaling with multiple service instances
