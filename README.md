# Integrated Medical Monitoring Platform

A distributed microservices application for managing medical monitoring devices and user accounts in a home-care assistance system.

## What Does This App Do?

This application provides a platform for:
- **User Authentication & Authorization**: Users can register, login, and manage their accounts
- **User Management**: Admins can view and manage all users; regular users can view and update their own profiles
- **Device Management**: Users can create and manage their medical monitoring devices (with max consumption limits); admins can manage all devices across all users
- **Real-time Monitoring**: Designed as the foundation for real-time patient monitoring and remote-assisted care services

## Architecture

The application consists of three microservices:

1. **Authorization Service** (`authorization_service`)
   - Handles user registration and login
   - Generates JWT tokens for authentication
   - Manages user credentials (username, password, role)

2. **User Management Service** (`user_management`)
   - Stores user profiles (name, birthdate)
   - Provides endpoints for viewing and updating user information
   - Admins can manage all users; users can manage their own profiles

3. **Device Management Service** (`device_management`)
   - Manages medical monitoring devices
   - Tracks device ownership and maximum consumption limits
   - Users can manage their own devices; admins can manage all devices

4. **Frontend** (`front-end`)
   - React-based web interface
   - User authentication and role-based UI
   - Device and user management interfaces

5. **Traefik** (API Gateway)
   - Routes requests to appropriate microservices
   - Validates JWT tokens and injects user information into headers
   - Handles CORS and security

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

### Distributed Transaction Handling

When creating a new user, three services must be updated:
1. Authorization Service (creates user account)
2. User Management Service (creates user profile)
3. Device Management Service (creates user record)

**Rollback Mechanism**: If any step fails, the frontend triggers rollback:
- Uses the registration token to delete the user from auth service
- Uses self-delete endpoint to remove user from user_management
- Ensures consistency across all services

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
- All three microservices
- Traefik API Gateway
- Frontend

### Access Points

- **Frontend**: `http://localhost/` (via Traefik on port 80)
- **API (via Traefik)**: `http://localhost/api/*`
- **Traefik Dashboard**: `http://localhost:8080`
- **Direct Service Ports**:
  - Authorization: `http://localhost:8082`
  - User Management: `http://localhost:8081`
  - Device Management: `http://localhost:8083`

### Environment Variables

Create a `.env` file in the project root with:
```
JWT_SECRET=your-secret-key-here
```

## Project Structure

```
A1/
├── authorization_service/    # Auth microservice
├── user_management/          # User management microservice
├── device_management/        # Device management microservice
├── front-end/                # React frontend
├── docker-compose.yml        # Docker orchestration
├── traefik.yml               # Traefik configuration
└── dynamic/                  # Traefik dynamic routing rules
```

## Technology Stack

