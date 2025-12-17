hat do you mena wens# Integrated Medical Monitoring Platform

A distributed microservices application for managing medical monitoring devices and user accounts in a home-care assistance system.

## What Does This App Do?

This application provides a platform for:
- **User Authentication & Authorization**: Users can register, login, and manage their accounts
- **User Management**: Admins can view and manage all users; regular users can view and update their own profiles
- **Device Management**: Users can create and manage their medical monitoring devices (with max consumption limits); admins can manage all devices across all users
- **Real-time Monitoring**: Designed as the foundation for real-time patient monitoring and remote-assisted care services

## Architecture

The application consists of multiple microservices:

1. **Authorization Service** (`authorization_service`)
   - Handles user registration and login
   - Generates JWT tokens for authentication

2. **User Management Service** (`user_management`)
   - Stores user profiles (name, birthdate)
   - Admins can manage all users; users can manage their own profiles

3. **Device Management Service** (`device_management`)
   - Manages medical monitoring devices
   - Tracks device ownership and maximum consumption limits

4. **Monitoring Service** (`monitoring_service`)
   - Receives sensor data from devices
   - Stores measurements in database
   - Checks for overconsumption and sends notifications
   - Two instances run for load balancing

5. **Customer Support Service** (`Customer-Support-Microservice`)
   - Provides rule-based and AI chat support
   - Handles WebSocket connections for real-time chat
   - Sends device overconsumption notifications via WebSocket

6. **Load Balancer** (`LoadBalancer`)
   - Distributes sensor data to monitoring service instances
   - Uses queue load to decide which instance gets data
   - Ensures same device always goes to same instance

7. **Device Data Simulator** (`Device-Data-Simulator`)
   - Simulates sensor readings from devices
   - Sends data to load balancer via RabbitMQ
   - Two instances run for testing

8. **Frontend** (`front-end`)
   - React web interface
   - Device management, user management, support chat
   - Real-time notifications via WebSocket

9. **Traefik** (API Gateway)
   - Routes requests to microservices
   - Validates JWT tokens
   - Routes WebSocket connections

## Authentication & Authorization

### How It Works

1. **User Registration/Login**: Users register or login through the Authorization Service, which returns a JWT token
2. **Token Storage**: The frontend stores the JWT token in `localStorage`
3. **Request Flow**: When making API requests:
   - Frontend includes the token in the `Authorization: Bearer <token>` header
   - Traefik validates the JWT token
   - If valid, Traefik extracts user information from the token and injects it into request headers

### Traefik Header Injection

Traefik extracts claims from the JWT token and injects them as HTTP headers for backend services:

- **`X-User-ID`**: The user's unique identifier (UUID) from the token's `sub` claim
- **`X-Username`**: The username from the token's `username` claim  
- **`X-Role`**: The user's role (`USER` or `ADMIN`) from the token's `role` claim

**Why?** Backend services don't need to parse JWT tokens themselves. Traefik handles token validation centrally, and services simply read the headers to identify the authenticated user.

### Example Flow

```
User Login → Auth Service → Returns JWT token
Frontend → API Request with "Authorization: Bearer <token>"
Traefik → Validates token → Extracts claims → Adds headers:
  X-User-ID: 01f01675-5502-4dc8-b5fa-9cf79030a7d2
  X-Username: john_doe
  X-Role: ADMIN
Backend Service → Reads headers → Knows who the user is
```

## Key Implementation Details

### Security

- **JWT-based Authentication**: All protected endpoints require a valid JWT token
- **Role-Based Access Control (RBAC)**: 
  - `USER` role: Can manage own devices and profile
  - `ADMIN` role: Can manage all users and devices
- **Backend Security**: Separate endpoints for user vs admin operations prevent privilege escalation
  - Example: Users call `/devices/my-device` (auto-assigns userId), admins call `/devices` (can specify userId)
- **Token Validation**: Traefik validates tokens before forwarding requests to backend services

### Data Synchronization

Services use RabbitMQ to stay synchronized:
- When a user is created, all services are notified
- When a device is created or updated, monitoring service is notified
- Messages are sent through queues to keep data consistent

### Load Balancing

- Two monitoring service instances process sensor data
- Load balancer checks queue sizes and sends data to less busy instance
- Same device always goes to same instance (sticky sessions)

### Real-time Notifications

- When device exceeds maximum consumption, user gets notification
- Notifications sent via WebSocket in real-time
- User sees alert in browser immediately

### Customer Support

**Rule-Based Responses:**
The system has 10 simple one-word rules that trigger instant responses:
1. `hello` - Greeting response
2. `device` - Device help information
3. `account` - Account management help
4. `help` - General help information
5. `status` - Status check information
6. `reset` - Reset help information
7. `delete` - Delete help information
8. `update` - Update help information
9. `create` - Create help information
10. `info` - General information

If message doesn't match any rule, system uses AI (Gemini) to generate response.

**WebSocket Chat:**
- Real-time admin-user communication
- All messages visible to all connected users and admins
- Instant message delivery

### API Documentation

Swagger/OpenAPI documentation is available for all services:
- Authorization Service: `http://localhost:8082/swagger-ui.html`
- User Management: `http://localhost:8081/swagger-ui.html`
- Device Management: `http://localhost:8083/swagger-ui.html`

All Swagger endpoints are publicly accessible (no authentication required).

## Running the Application

### Deployment Architecture

![Deployment Diagram](deployment-diagram.png)

The diagram above illustrates the deployment architecture:
- **Client Browser** accesses the system via Traefik on port 80
- **Traefik** (API Gateway) routes requests and validates JWT tokens
- **Microservices** (Authorization, User Management, Device Management) handle business logic
- **Frontend** serves the React application via Nginx
- **Databases** (PostgreSQL) store data for each service
- **Volumes** provide persistent storage for databases

### Prerequisites
- Docker Desktop
- Maven (for local development)

### Start All Services

```bash
docker-compose up --build -d
```

This starts:
- PostgreSQL databases for each service
- RabbitMQ message broker
- All microservices (authorization, user management, device management, monitoring x2, customer support, load balancer, simulator x2)
- Traefik API Gateway
- Frontend

### Access Points

- **Frontend**: `http://localhost/` (via Traefik on port 80)
- **API (via Traefik)**: `http://localhost/api/*`
- **WebSocket**: `ws://localhost/ws` (via Traefik)
- **Traefik Dashboard**: `http://localhost:8080`
- **RabbitMQ Management**: `http://localhost:15672` (guest/guest)

### Environment Variables

Create a `.env` file in the project root with:
```
JWT_SECRET=your-secret-key-here
```

## Project Structure

```
A1/
├── authorization_service/         # Auth microservice
├── user_management/                # User management microservice
├── device_management/               # Device management microservice
├── monitoring_service/              # Monitoring microservice (2 instances)
├── Customer-Support-Microservice/   # Customer support & WebSocket
├── LoadBalancer/                   # Load balancer service
├── Device-Data-Simulator/          # Sensor data simulator (2 instances)
├── front-end/                      # React frontend
├── docker-compose.yml              # Docker orchestration
├── traefik.yml                     # Traefik configuration
└── dynamic/                        # Traefik dynamic routing rules
```

## Technology Stack

- **Backend**: Spring Boot, Java
- **Frontend**: React
- **Database**: PostgreSQL
- **Message Broker**: RabbitMQ
- **API Gateway**: Traefik
- **WebSocket**: STOMP over WebSocket
- **AI**: Google Gemini API

