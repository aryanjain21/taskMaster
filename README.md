# Task Master - Task Tracking & Management Application

A full-featured backend system for task tracking and team collaboration, built with **Java 17**, **Spring Boot 3.2**, **PostgreSQL**, and **JWT authentication**. Includes real-time WebSocket notifications and optional AI-powered task generation.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Setup & Run](#setup--run)
- [API Documentation](#api-documentation)
  - [Authentication](#1-authentication)
  - [Tasks](#2-tasks)
  - [Teams](#3-teams)
  - [Comments & Attachments](#4-comments--attachments)
  - [Notifications](#5-notifications)
  - [AI Generation](#6-ai-generation)
- [WebSocket (Real-time Notifications)](#websocket-real-time-notifications)
- [Environment Variables](#environment-variables)

---

## Features

- **User Authentication** — Register, login, logout, profile management with BCrypt password hashing and JWT tokens
- **Task Management** — Full CRUD with filtering by status, sorting, pagination, and text search
- **Team Collaboration** — Create teams, invite members, assign roles (Owner/Admin/Member)
- **Task Assignment** — Assign tasks to team members within teams
- **Comments** — Add, view, and delete comments on tasks
- **Attachments** — Upload, download, and delete file attachments on tasks
- **Real-time Notifications** — WebSocket (STOMP over SockJS) push notifications for task assignments, updates, and comments
- **AI Task Generation** — Generate task titles and descriptions from natural language input using OpenAI API
- **Swagger UI** — Interactive API documentation

---

## Tech Stack

| Component        | Technology                     |
| ---------------- | ------------------------------ |
| Language         | Java 17                        |
| Framework        | Spring Boot 3.2.3              |
| Build Tool       | Maven                          |
| Database         | PostgreSQL                     |
| Authentication   | JWT (jjwt 0.12.5)              |
| Password Hashing | BCrypt                         |
| Real-time        | WebSocket (STOMP + SockJS)     |
| AI Integration   | OpenAI API (via WebClient)     |
| API Docs         | SpringDoc OpenAPI (Swagger UI) |
| Validation       | Jakarta Bean Validation        |

---

## Project Structure

```
src/main/java/com/taskmaster/
├── TaskMasterApplication.java          # Application entry point
├── config/
│   ├── SecurityConfig.java             # Spring Security + JWT configuration
│   ├── WebSocketConfig.java            # STOMP WebSocket configuration
│   └── OpenApiConfig.java              # Swagger/OpenAPI configuration
├── controller/
│   ├── AuthController.java             # Auth endpoints (register/login/profile)
│   ├── TaskController.java             # Task CRUD + filtering/search/assignment
│   ├── TeamController.java             # Team management + member management
│   ├── CollaborationController.java    # Comments + Attachments
│   ├── NotificationController.java     # Notification management
│   └── AiController.java              # AI task generation
├── dto/
│   ├── request/                        # Request DTOs with validation
│   └── response/                       # Response DTOs
├── entity/                             # JPA entities (User, Task, Team, etc.)
├── enums/                              # Enums (TaskStatus, TaskPriority, etc.)
├── exception/                          # Custom exceptions + GlobalExceptionHandler
├── repository/                         # Spring Data JPA repositories
├── security/
│   ├── JwtTokenProvider.java           # JWT token generation & validation
│   ├── JwtAuthenticationFilter.java    # JWT request filter
│   ├── CustomUserDetailsService.java   # UserDetailsService implementation
│   └── AuthUtil.java                   # Current user utility
└── service/
    ├── impl/                           # Service implementations
    └── *.java                          # Service interfaces
```

---

## Prerequisites

1. **Java 17+** — [Download](https://adoptium.net/)
2. **Maven 3.8+** — [Download](https://maven.apache.org/download.cgi)
3. **PostgreSQL 14+** — [Download](https://www.postgresql.org/download/)
4. **(Optional) OpenAI API Key** — For AI task generation feature

---

## Setup & Run

### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd "Task Master"
```

### Step 2: Create PostgreSQL Database

```sql
-- Connect to PostgreSQL and run:
CREATE DATABASE taskmaster_db;
```

Or via command line:

```bash
psql -U postgres -c "CREATE DATABASE taskmaster_db;"
```

### Step 3: Configure Database Credentials

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/taskmaster_db
spring.datasource.username=postgres
spring.datasource.password=your_password_here
```

### Step 4: (Optional) Set OpenAI API Key

For AI task generation, set the environment variable:

```bash
# Windows (PowerShell)
$env:OPENAI_API_KEY="sk-your-api-key-here"

# Linux/Mac
export OPENAI_API_KEY=sk-your-api-key-here
```

### Step 5: Build the Project

```bash
mvn clean install -DskipTests
```

### Step 6: Run the Application

```bash
mvn spring-boot:run
```

The application starts on **http://localhost:8080**

### Step 7: Access Swagger UI

Open your browser and navigate to:

```
http://localhost:8080/swagger-ui.html
```

---

## API Documentation

**Base URL:** `http://localhost:8080/api`

All protected endpoints require the `Authorization: Bearer <token>` header.

---

### 1. Authentication

| Method | Endpoint             | Description              | Auth Required |
| ------ | -------------------- | ------------------------ | ------------- |
| POST   | `/api/auth/register` | Register a new user      | No            |
| POST   | `/api/auth/login`    | Login and get JWT token  | No            |
| GET    | `/api/auth/profile`  | Get current user profile | Yes           |
| PUT    | `/api/auth/profile`  | Update user profile      | Yes           |
| POST   | `/api/auth/logout`   | Logout (discard token)   | Yes           |

#### Register

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "fullName": "John Doe"
}
```

**Response (201):**

```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
    "tokenType": "Bearer",
    "userId": 1,
    "username": "johndoe"
  },
  "timestamp": "2026-03-08T10:00:00"
}
```

#### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "password123"
}
```

#### Update Profile

```http
PUT /api/auth/profile
Authorization: Bearer <token>
Content-Type: application/json

{
  "fullName": "John D.",
  "bio": "Full-stack developer",
  "email": "newemail@example.com"
}
```

---

### 2. Tasks

| Method | Endpoint                              | Description                   | Auth Required |
| ------ | ------------------------------------- | ----------------------------- | ------------- |
| POST   | `/api/tasks`                          | Create a new task             | Yes           |
| GET    | `/api/tasks/{taskId}`                 | Get task by ID                | Yes           |
| PUT    | `/api/tasks/{taskId}`                 | Update a task                 | Yes           |
| DELETE | `/api/tasks/{taskId}`                 | Delete a task                 | Yes           |
| PATCH  | `/api/tasks/{taskId}/assign/{userId}` | Assign task to a user         | Yes           |
| PATCH  | `/api/tasks/{taskId}/status?status=X` | Update task status            | Yes           |
| GET    | `/api/tasks/my`                       | Get my tasks (with filters)   | Yes           |
| GET    | `/api/tasks/team/{teamId}`            | Get team tasks (with filters) | Yes           |

#### Create Task

```http
POST /api/tasks
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Design database schema",
  "description": "Create ER diagram and implement PostgreSQL schema",
  "priority": "HIGH",
  "dueDate": "2026-03-15",
  "assigneeId": 2,
  "teamId": 1
}
```

#### Get My Tasks (with filtering, searching, sorting, pagination)

```http
GET /api/tasks/my?status=OPEN&query=design&page=0&size=10&sort=dueDate,asc
Authorization: Bearer <token>
```

**Query Parameters:**
| Parameter | Type | Description |
|-----------|--------|--------------------------------------------------|
| status | String | Filter by status: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| query | String | Search in title and description |
| page | int | Page number (0-based, default: 0) |
| size | int | Page size (default: 20) |
| sort | String | Sort field and direction (e.g., `dueDate,asc`) |

#### Update Task Status (Mark as Completed)

```http
PATCH /api/tasks/1/status?status=COMPLETED
Authorization: Bearer <token>
```

**Task Status Values:** `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`

**Task Priority Values:** `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`

---

### 3. Teams

| Method | Endpoint                                 | Description            | Auth Required |
| ------ | ---------------------------------------- | ---------------------- | ------------- |
| POST   | `/api/teams`                             | Create a new team      | Yes           |
| GET    | `/api/teams/{teamId}`                    | Get team details       | Yes           |
| PUT    | `/api/teams/{teamId}`                    | Update team            | Yes (Admin+)  |
| DELETE | `/api/teams/{teamId}`                    | Delete team            | Yes (Owner)   |
| GET    | `/api/teams/my`                          | Get my teams           | Yes           |
| POST   | `/api/teams/{teamId}/members?username=X` | Add member by username | Yes (Admin+)  |
| DELETE | `/api/teams/{teamId}/members/{userId}`   | Remove a member        | Yes (Admin+)  |

#### Create Team

```http
POST /api/teams
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Backend Team",
  "description": "Backend development team for Task Master"
}
```

#### Add Team Member

```http
POST /api/teams/1/members?username=janedoe
Authorization: Bearer <token>
```

---

### 4. Comments & Attachments

| Method | Endpoint                                        | Description         | Auth Required  |
| ------ | ----------------------------------------------- | ------------------- | -------------- |
| POST   | `/api/tasks/{taskId}/comments`                  | Add comment         | Yes            |
| GET    | `/api/tasks/{taskId}/comments`                  | Get comments        | Yes            |
| DELETE | `/api/tasks/{taskId}/comments/{commentId}`      | Delete comment      | Yes (Author)   |
| POST   | `/api/tasks/{taskId}/attachments`               | Upload attachment   | Yes            |
| GET    | `/api/tasks/{taskId}/attachments`               | List attachments    | Yes            |
| GET    | `/api/tasks/{taskId}/attachments/{id}/download` | Download attachment | Yes            |
| DELETE | `/api/tasks/{taskId}/attachments/{id}`          | Delete attachment   | Yes (Uploader) |

#### Add Comment

```http
POST /api/tasks/1/comments
Authorization: Bearer <token>
Content-Type: application/json

{
  "content": "The schema looks good. Let's proceed with implementation."
}
```

#### Upload Attachment

```http
POST /api/tasks/1/attachments
Authorization: Bearer <token>
Content-Type: multipart/form-data

file: <binary file data>
```

---

### 5. Notifications

| Method | Endpoint                          | Description           | Auth Required |
| ------ | --------------------------------- | --------------------- | ------------- |
| GET    | `/api/notifications`              | Get all notifications | Yes           |
| GET    | `/api/notifications/unread-count` | Get unread count      | Yes           |
| PATCH  | `/api/notifications/{id}/read`    | Mark as read          | Yes           |
| PATCH  | `/api/notifications/read-all`     | Mark all as read      | Yes           |

---

### 6. AI Generation

| Method | Endpoint                | Description                       | Auth Required |
| ------ | ----------------------- | --------------------------------- | ------------- |
| POST   | `/api/ai/generate-task` | Generate task title & description | Yes           |

#### Generate Task via AI

```http
POST /api/ai/generate-task
Authorization: Bearer <token>
Content-Type: application/json

{
  "input": "Need to refactor the user authentication module to support OAuth2"
}
```

**Response:**

```json
{
  "success": true,
  "message": "Task generated by AI",
  "data": {
    "generatedTitle": "Refactor Authentication Module for OAuth2 Support",
    "generatedDescription": "Refactor the existing user authentication module to integrate OAuth2 authentication flow. This includes updating the security configuration, adding OAuth2 client credentials, implementing token exchange, and updating the login/registration endpoints to support third-party authentication providers."
  }
}
```

> **Note:** Requires `OPENAI_API_KEY` environment variable to be set.

---

## WebSocket (Real-time Notifications)

### Connection

Connect to the WebSocket endpoint:

```
ws://localhost:8080/ws
```

Uses **STOMP** protocol over **SockJS**.

### Subscribe to Notifications

After connecting, subscribe to receive personal notifications:

```
/user/{username}/queue/notifications
```

### Notification Types

| Type            | Trigger                              |
| --------------- | ------------------------------------ |
| TASK_ASSIGNED   | When a task is assigned to you       |
| TASK_UPDATED    | When an assigned task is updated     |
| TASK_COMPLETED  | When a task you created is completed |
| TASK_COMMENTED  | When someone comments on your task   |
| TEAM_INVITATION | When you are added to a team         |

### JavaScript Client Example

```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function (frame) {
  stompClient.subscribe(
    '/user/johndoe/queue/notifications',
    function (message) {
      const notification = JSON.parse(message.body);
      console.log('New notification:', notification);
    },
  );
});
```

---

## Environment Variables

| Variable         | Description                   | Default                         |
| ---------------- | ----------------------------- | ------------------------------- |
| `OPENAI_API_KEY` | OpenAI API key for AI feature | _(empty — AI feature disabled)_ |

---

## Error Response Format

All errors follow a consistent format:

```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "title": "Title is required",
    "email": "Email must be valid"
  },
  "timestamp": "2026-03-08T10:00:00"
}
```

**HTTP Status Codes Used:**

| Code | Meaning                              |
| ---- | ------------------------------------ |
| 200  | Success                              |
| 201  | Created                              |
| 400  | Bad Request / Validation Error       |
| 401  | Unauthorized (invalid credentials)   |
| 403  | Forbidden (insufficient permissions) |
| 404  | Not Found                            |
| 500  | Internal Server Error                |

---

## License

This project is for educational purposes.
