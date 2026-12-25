
# Schedule Reminder

A full-stack academic schedule and reminder management application built using Java, Spring Boot, React, and MySQL.

Schedule Reminder helps users organize their academic activities by managing subjects, timetable entries, and reminders through a centralized dashboard. It also provides secure authentication, role-based access control, and a dedicated administration dashboard.

---

## Table of Contents

1. [Overview](#overview)
2. [Features](#features)
3. [Technology Stack](#technology-stack)
4. [Application Architecture](#application-architecture)
5. [Authentication and Authorization](#authentication-and-authorization)
6. [API Documentation](#api-documentation)
7. [Standard API Responses](#standard-api-responses)
8. [Validation and Error Handling](#validation-and-error-handling)
9. [Database Design](#database-design)
10. [Project Structure](#project-structure)
11. [Installation and Setup](#installation-and-setup)
12. [Testing](#testing)
13. [Security Considerations](#security-considerations)
14. [Future Improvements](#future-improvements)
15. [Author](#author)

---

## 1. Overview

Schedule Reminder is designed to simplify academic schedule management.

Users can create subjects, organize timetable entries, and maintain reminders associated with their academic activities.

The application supports two roles:

- **USER:** Can manage their own subjects, timetable entries, and reminders.
- **ADMIN:** Can access administrative functionality, view registered users, and manage account status.

The backend follows a layered architecture that separates request handling, business logic, database operations, security, and exception handling.

Authentication is implemented using Spring Security and JSON Web Tokens (JWT).

---

## 2. Features

### 2.1 User Authentication

- User registration with input validation.
- Secure password storage using BCrypt.
- Login using email and password.
- JWT generation after successful authentication.
- Stateless authentication.
- Token-based access to protected endpoints.

### 2.2 Subject Management

Users can:

- Create subjects.
- Retrieve their subjects.
- Update subject information.
- Delete individual subjects.
- Delete all their subjects.
- Assign a color to each subject.
- Maintain subject ownership.

Duplicate subject titles are restricted for the same user.

### 2.3 Timetable Management

The timetable module provides endpoints for managing timetable entries.

Users can:

- Create timetable entries.
- Retrieve their timetable entries.
- Update existing entries.
- Delete individual entries.
- Delete all their entries.

### 2.4 Reminder Management

Users can:

- Create reminders.
- Retrieve all their reminders.
- Retrieve an individual reminder.
- Update reminders.
- Delete individual reminders.
- Delete all their reminders.
- Associate reminders with subjects.
- Specify reminder deadlines.
- Configure recurring reminder types.

Supported repeat types:

| Repeat Type | Description |
|---|---|
| ONCE | One-time reminder |
| HOURLY | Hourly recurrence |
| DAILY | Daily recurrence |
| WEEKLY | Weekly recurrence |

Reminder records also maintain creation time, next reminder time, and completion status.

### 2.5 Administration Dashboard

Administrators can:

- Retrieve all registered users.
- View individual user details.
- Enable user accounts.
- Disable user accounts.
- Access administrative operations through role-based authorization.

Administrative operations are protected on the backend using Spring Security method-level authorization.

---

## 3. Technology Stack

| Layer | Technology |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot 4.1.0 |
| Web Framework | Spring MVC |
| Security | Spring Security |
| Authentication | JSON Web Tokens (JWT) |
| Password Hashing | BCrypt |
| Database | MySQL |
| ORM | Hibernate |
| Persistence | Spring Data JPA |
| Validation | Jakarta Bean Validation |
| Frontend | React |
| Frontend Language | JavaScript |
| Frontend Build Tool | Vite |
| Build Automation | Maven |
| API Testing | Postman |
| Backend Testing | Spring Boot Test, JUnit |
| Test Database | H2 |
| Version Control | Git and GitHub |

---

## 4. Application Architecture

The application follows a layered architecture.

```text
                  React Frontend
                        |
                        |
                  REST API Requests
                        |
                        v
                Spring Boot Backend
                        |
          +-------------+-------------+
          |             |             |
          v             v             v
      Controller     Security       Exception
        Layer          Layer        Handling
          |             |
          v             v
       Service      JWT Filter
        Layer           |
          |             |
          v             |
      Repository <------+
        Layer
          |
          v
      MySQL Database
```

### Backend Layers

**Controller Layer**

Handles HTTP requests, extracts request data, obtains the authenticated user's identity, and returns appropriate HTTP responses.

**Service Layer**

Contains application logic and handles operations such as registration, authentication, subject management, reminder management, and administrative operations.

**Repository Layer**

Uses Spring Data JPA to interact with the database.

**Security Layer**

Handles JWT authentication, password encoding, and authorization.

**DTO Layer**

Separates request and response data from internal entity representations.

**Exception Layer**

Provides centralized exception handling and standardized error responses.

---

## 5. Authentication and Authorization

### 5.1 Registration

The registration process follows this flow:

```text
Client
  |
  | POST /auth/register
  v
AuthController
  |
  v
AuthService
  |
  v
Validate Registration Data
  |
  v
Check Existing Email
  |
  v
Encode Password Using BCrypt
  |
  v
Save User in Database
  |
  v
Return Registration Response
```

Public registration creates a normal USER account. Administrative privileges are not assigned through the public registration request.

### 5.2 Login

```text
Client
  |
  | POST /auth/login
  v
AuthController
  |
  v
AuthService
  |
  v
Find User by Email
  |
  v
Verify Password Using BCrypt
  |
  v
Generate JWT
  |
  v
Return Token and User Details
```

The login response contains:

- JWT token.
- Token type.
- Token expiration information.
- User ID.
- User name.
- User role.

### 5.3 JWT Authentication

After login, the client sends the JWT with subsequent protected requests.

```http
Authorization: Bearer <JWT_TOKEN>
```

The JWT authentication filter:

1. Extracts the token from the Authorization header.
2. Validates the token.
3. Retrieves the authenticated user.
4. Establishes the Spring Security authentication context.
5. Allows the request to continue through the security filter chain.

### 5.4 Authorization

The application supports two roles:

| Role | Permissions |
|---|---|
| USER | Access and manage personal application resources |
| ADMIN | Access administrative endpoints |

Administrative controller methods are protected using:

```java
@PreAuthorize("hasRole('ADMIN')")
```

The application uses stateless session management.

---

## 6. API Documentation

**Base URL (local development):**

```text
http://localhost:8081
```

All request and response bodies use JSON unless otherwise specified.

### 6.1 Authentication APIs

#### Register User

**Endpoint**

```http
POST /auth/register
```

**Access:** Public

**Request Body**

```json
{
  "name": "Vidushi",
  "email": "vidushi@example.com",
  "password": "StrongPass1!"
}
```

**Request Fields**

| Field | Type | Validation |
|---|---|---|
| name | String | Required, 4–20 characters |
| email | String | Required, valid email format |
| password | String | Required, 8–64 characters; uppercase, lowercase, number, and supported special character required |

**Success Response**

HTTP `201 Created`

```json
{
  "success": true,
  "message": "User registered successfully",
  "data": null
}
```

**Possible Errors**

- `400 Bad Request` — Invalid registration data.
- `409 Conflict` — Email already registered.

---

#### Login User

**Endpoint**

```http
POST /auth/login
```

**Access:** Public

**Request Body**

```json
{
  "email": "vidushi@example.com",
  "password": "StrongPass1!"
}
```

**Request Fields**

| Field | Type | Validation |
|---|---|---|
| email | String | Required, valid email format |
| password | String | Required |

**Success Response**

HTTP `200 OK`

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "<JWT_TOKEN>",
    "tokenType": "Bearer",
    "expiresIn": 3600,
    "userId": 1,
    "name": "Vidushi",
    "role": "USER"
  }
}
```

The expiration value represents the configured token lifetime in seconds; the example is illustrative.

**Possible Errors**

- `400 Bad Request` — Invalid request data.
- `401 Unauthorized` — Incorrect credentials or unknown email.

---

### 6.2 Subject APIs

All subject endpoints require authentication.

The authenticated user's ID is obtained from the security context. The client does not supply the owner ID.

#### Create Subject

**Endpoint**

```http
POST /Subject
```

**Access:** Authenticated USER

**Request Body**

```json
{
  "title": "Data Structures and Algorithms",
  "color": "#315b43"
}
```

**Success Response**

HTTP `201 Created`

```json
{
  "success": true,
  "message": "Subject created successfully",
  "data": {
    "id": 1,
    "title": "Data Structures and Algorithms",
    "color": "#315b43"
  }
}
```

#### Retrieve All Subjects

**Endpoint**

```http
GET /Subject
```

**Access:** Authenticated USER

**Success Response**

HTTP `200 OK`

```json
{
  "success": true,
  "message": "Subjects retrieved successfully",
  "data": [
    {
      "id": 1,
      "title": "Data Structures and Algorithms",
      "color": "#315b43"
    },
    {
      "id": 2,
      "title": "Database Management Systems",
      "color": "#6a8b73"
    }
  ]
}
```

Only subjects belonging to the authenticated user are returned.

#### Update Subject

**Endpoint**

```http
PUT /Subject/{id}
```

**Access:** Authenticated USER

**Example**

```http
PUT /Subject/1
```

**Request Body**

```json
{
  "title": "Advanced Data Structures",
  "color": "#315b43"
}
```

**Success Response**

HTTP `200 OK`

```json
{
  "success": true,
  "message": "Subject updated successfully",
  "data": {
    "id": 1,
    "title": "Advanced Data Structures",
    "color": "#315b43"
  }
}
```

#### Delete Subject

**Endpoint**

```http
DELETE /Subject/{id}
```

**Access:** Authenticated USER

**Example**

```http
DELETE /Subject/1
```

**Success Response**

```json
{
  "success": true,
  "message": "Subject deleted successfully",
  "data": null
}
```

#### Delete All Subjects

**Endpoint**

```http
DELETE /Subject/all
```

**Access:** Authenticated USER

Deletes the authenticated user's subjects, not subjects belonging to other users.

**Success Response**

```json
{
  "success": true,
  "message": "All subjects deleted successfully",
  "data": null
}
```

**Subject API Notes**

- Subject titles are unique per user.
- Subject ownership is checked during update and deletion.
- Users cannot modify another user's subject.
- Subject responses expose the subject ID, title, and color.

---

### 6.3 Reminder APIs

All reminder endpoints require authentication.

Reminders are associated with subjects and are scoped to their authenticated owner.

#### Create Reminder

**Endpoint**

```http
POST /Reminder
```

**Access:** Authenticated USER

**Request Body**

```json
{
  "title": "Complete DAA Assignment",
  "description": "Finish the dynamic programming problems",
  "deadline": "2026-12-28T18:00:00",
  "repeatType": "ONCE",
  "subject": {
    "id": 1
  }
}
```

**Request Fields**

| Field | Type | Description |
|---|---|---|
| title | String | Reminder title |
| description | String | Additional reminder information |
| deadline | LocalDateTime | Reminder deadline; required |
| repeatType | Enum | ONCE, HOURLY, DAILY, or WEEKLY |
| subject.id | Long | ID of the associated subject |

The subject must belong to the authenticated user.

**Success Response**

HTTP `201 Created`

```json
{
  "success": true,
  "message": "Reminder created successfully",
  "data": {
    "id": 1,
    "title": "Complete DAA Assignment",
    "description": "Finish the dynamic programming problems",
    "createdAt": "2026-12-25T10:00:00",
    "deadline": "2026-12-28T18:00:00",
    "nextReminderTime": "2026-12-28T18:00:00",
    "repeatType": "ONCE",
    "completed": false,
    "subjectId": 1
  }
}
```

The timestamps above are illustrative.

#### Retrieve All Reminders

**Endpoint**

```http
GET /Reminder
```

**Access:** Authenticated USER

**Success Response**

```json
{
  "success": true,
  "message": "Reminders retrieved successfully",
  "data": [
    {
      "id": 1,
      "title": "Complete DAA Assignment",
      "description": "Finish the dynamic programming problems",
      "createdAt": "2026-12-25T10:00:00",
      "deadline": "2026-12-28T18:00:00",
      "nextReminderTime": "2026-12-28T18:00:00",
      "repeatType": "ONCE",
      "completed": false,
      "subjectId": 1
    }
  ]
}
```

Only the authenticated user's reminders are returned.

#### Retrieve Reminder by ID

**Endpoint**

```http
GET /Reminder/{id}
```

**Example**

```http
GET /Reminder/1
```

**Success Response**

```json
{
  "success": true,
  "message": "Reminder retrieved successfully",
  "data": {
    "id": 1,
    "title": "Complete DAA Assignment",
    "description": "Finish the dynamic programming problems",
    "createdAt": "2026-12-25T10:00:00",
    "deadline": "2026-12-28T18:00:00",
    "nextReminderTime": "2026-12-28T18:00:00",
    "repeatType": "ONCE",
    "completed": false,
    "subjectId": 1
  }
}
```

#### Update Reminder

**Endpoint**

```http
PUT /Reminder/{id}
```

**Example**

```http
PUT /Reminder/1
```

**Request Body**

```json
{
  "title": "Submit DAA Assignment",
  "description": "Review and submit the completed assignment",
  "deadline": "2026-12-29T12:00:00",
  "repeatType": "DAILY",
  "subject": {
    "id": 1
  }
}
```

**Success Response**

```json
{
  "success": true,
  "message": "Reminder updated successfully",
  "data": {
    "id": 1,
    "title": "Submit DAA Assignment",
    "description": "Review and submit the completed assignment",
    "createdAt": "2026-12-25T10:00:00",
    "deadline": "2026-12-29T12:00:00",
    "nextReminderTime": "2026-12-29T12:00:00",
    "repeatType": "DAILY",
    "completed": false,
    "subjectId": 1
  }
}
```

#### Delete Reminder

**Endpoint**

```http
DELETE /Reminder/{id}
```

**Example**

```http
DELETE /Reminder/1
```

**Success Response**

```json
{
  "success": true,
  "message": "Reminder deleted successfully",
  "data": null
}
```

#### Delete All Reminders

**Endpoint**

```http
DELETE /Reminder/all
```

**Success Response**

```json
{
  "success": true,
  "message": "All reminders deleted successfully",
  "data": null
}
```

**Reminder API Notes**

- A reminder must have a deadline.
- Reminders are associated with subjects.
- Users can access only their own reminders.
- Ownership is checked for individual reminder operations.
- Supported repeat types are defined by the `RepeatType` enum.

---

### 6.4 Timetable APIs

The timetable module exposes the following endpoint family.

The exact request and response DTO definitions should be checked against the current timetable controller and entity before relying on a payload example.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/Entry` | Create a timetable entry |
| GET | `/Entry` | Retrieve timetable entries |
| PUT | `/Entry/{id}` | Update a timetable entry |
| DELETE | `/Entry/{id}` | Delete an individual entry |
| DELETE | `/Entry/all` | Delete all timetable entries |

**Access:** Authenticated USER

Timetable operations are part of the user's protected application functionality.

All requests must include the JWT bearer token.

---

### 6.5 Administration APIs

All administrative endpoints require the `ADMIN` role.

#### Retrieve All Users

**Endpoint**

```http
GET /admin/users
```

**Access:** ADMIN

**Success Response**

```json
{
  "success": true,
  "message": "Users retrieved successfully",
  "data": [
    {
      "id": 1,
      "name": "Vidushi",
      "email": "vidushi@example.com",
      "role": "USER",
      "enabled": true
    },
    {
      "id": 2,
      "name": "Administrator",
      "email": "admin@example.com",
      "role": "ADMIN",
      "enabled": true
    }
  ]
}
```

#### Retrieve User by ID

**Endpoint**

```http
GET /admin/users/{id}
```

**Example**

```http
GET /admin/users/1
```

**Success Response**

```json
{
  "success": true,
  "message": "User retrieved successfully",
  "data": {
    "id": 1,
    "name": "Vidushi",
    "email": "vidushi@example.com",
    "role": "USER",
    "enabled": true
  }
}
```

#### Update User Account Status

**Endpoint**

```http
PATCH /admin/users/{id}/status
```

**Query Parameter**

| Parameter | Type | Description |
|---|---|---|
| enabled | Boolean | Determines whether the account is enabled |

**Enable an account**

```http
PATCH /admin/users/1/status?enabled=true
```

**Disable an account**

```http
PATCH /admin/users/1/status?enabled=false
```

**Success Response**

```json
{
  "success": true,
  "message": "User status updated successfully",
  "data": {
    "id": 1,
    "name": "Vidushi",
    "email": "vidushi@example.com",
    "role": "USER",
    "enabled": false
  }
}
```

The currently authenticated administrator's ID is passed to the service so that administrative account-status rules can be enforced.

---

## 7. Standard API Responses

The application uses a generic `ApiResponse<T>` wrapper for successful API operations.

### Success Response Structure

```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {}
}
```

| Field | Type | Description |
|---|---|---|
| success | Boolean | Indicates whether the operation succeeded |
| message | String | Describes the operation result |
| data | Object/Array/Null | Contains the returned data |

The `data` field can contain an object, an array, or `null`, depending on the endpoint.

---

## 8. Validation and Error Handling

The application uses Jakarta Bean Validation and centralized exception handling.

### Validation Examples

Registration validation includes:

- Name cannot be blank.
- Name must contain between 4 and 20 characters.
- Email cannot be blank.
- Email must have a valid format.
- Password cannot be blank.
- Password must contain between 8 and 64 characters.
- Password must contain an uppercase letter, lowercase letter, number, and supported special character.

Login validation includes:

- Email cannot be blank.
- Email must have a valid format.
- Password cannot be blank.

Reminder validation includes:

- Deadline cannot be null.

### Standard Error Response

The error response uses the following structure:

```json
{
  "timestamp": "2026-12-25T12:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid request data",
  "path": "/auth/register",
  "validationErrors": {
    "email": "Please enter a valid email address",
    "password": "Password cannot be blank"
  }
}
```

### HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 409 | Conflict |
| 500 | Internal Server Error |

The exact status code depends on the exception and endpoint operation.

---

## 9. Database Design

The application uses MySQL for persistent storage and Hibernate through Spring Data JPA for ORM operations.

### Main Entities

**User**

Represents an application account.

Important attributes include:

- ID
- Name
- Email
- Password
- Role
- Enabled status

**Subject**

Represents an academic subject.

Important attributes include:

- ID
- Title
- Color
- User relationship

A subject belongs to a user. Subject titles are unique within the same user's records.

**Reminder**

Represents a reminder associated with a subject.

Important attributes include:

- ID
- Title
- Description
- Created time
- Deadline
- Next reminder time
- Repeat type
- Completion status
- Subject relationship

**Timetable Entry**

Represents a timetable record managed through the `/Entry` endpoint family.

### Relationships

```text
User
 |
 +------ One-to-Many ------ Subject
                              |
                              |
                        One-to-Many
                              |
                              v
                           Reminder
```

The timetable module also maintains user-specific timetable records.

---

## 10. Project Structure

The backend uses package separation based on responsibility.

```text
Schedule-Reminder/
|
+-- src/
|   |
|   +-- main/
|   |   |
|   |   +-- java/
|   |   |   |
|   |   |   +-- com/vidushi/schedulereminder/
|   |   |       |
|   |   |       +-- Controller/
|   |   |       +-- Service/
|   |   |       +-- Repository/
|   |   |       +-- Module/
|   |   |       +-- DTO/
|   |   |       +-- Security/
|   |   |       +-- Config/
|   |   |       +-- Exception/
|   |   |
|   |   +-- resources/
|   |
|   +-- test/
|
+-- pom.xml
|
+-- Frontend/
    |
    +-- src/
    |   |
    |   +-- components/
    |   +-- ...
    |
    +-- package.json
```

The frontend directory name should match the actual directory in the repository.

### Package Responsibilities

| Package | Responsibility |
|---|---|
| Controller | REST API endpoints |
| Service | Business logic |
| Repository | Database operations |
| Module | JPA entities and enums |
| DTO | Request and response objects |
| Security | JWT authentication and security handlers |
| Config | Spring Security and CORS configuration |
| Exception | Custom exceptions and global exception handling |

---

## 11. Installation and Setup

### Prerequisites

Install the following:

- Java 17 or later
- Maven
- Node.js
- npm
- MySQL
- Git

### Step 1: Clone the Repository

```bash
git clone https://github.com/Vidushi7272/Schedule-Reminder.git

cd Schedule-Reminder
```

### Step 2: Configure MySQL

Create a MySQL database for the application.

Configure the datasource properties in the backend application configuration.

Example configuration:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/schedulereminder
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD

spring.jpa.hibernate.ddl-auto=update
```

Use your actual database configuration and do not commit credentials.

### Step 3: Configure JWT Secret

Provide the JWT signing secret through the configuration or environment variable expected by the backend.

Do not commit the production JWT secret to GitHub.

### Step 4: Run the Backend

From the backend directory containing `pom.xml`:

```bash
mvn spring-boot:run
```

Backend URL:

```text
http://localhost:8081
```

### Step 5: Run the Frontend

Navigate to the directory containing `package.json`.

Install dependencies:

```bash
npm install
```

Start the frontend:

```bash
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

Make sure the frontend API configuration points to the backend URL.

---

## 12. Testing

The backend includes integration tests for authentication and protected endpoint behaviour.

The test environment uses H2 as an in-memory database, keeping integration tests separate from the development MySQL database.

### Run All Tests

From the backend directory:

```bash
mvn test
```

### Authentication Tests

The authentication integration tests cover:

- Successful user registration.
- Duplicate registration rejection.
- Invalid registration data.
- Successful login.
- Incorrect password rejection.
- Unknown email rejection.

### Protected Endpoint Tests

The protected endpoint integration tests cover:

- Requests without JWT tokens.
- Requests with invalid JWT tokens.
- Access using valid user tokens.
- Admin endpoint access restrictions.
- Admin access using an administrator token.
- Subject ownership restrictions.
- Reminder ownership restrictions.
- User-specific bulk deletion.

---

## 13. Security Considerations

The application implements the following security measures:

1. **Password Hashing:** BCrypt is used to hash passwords before database storage.
2. **JWT Authentication:** Stateless authentication is implemented using signed JSON Web Tokens.
3. **Role-Based Access Control:** Administrative endpoints require the ADMIN role.
4. **Protected Endpoints:** Application resources require authentication.
5. **Resource Ownership:** Users can access and modify only their own subject and reminder records.
6. **Input Validation:** Request validation is performed using Jakarta Bean Validation.
7. **Centralized Exception Handling:** Errors are returned through a consistent response structure.
8. **CORS Configuration:** Cross-origin requests are configured for the frontend.
9. **Secret Management:** Database credentials and JWT signing secrets should be supplied through environment-specific configuration.

---

## 14. Future Improvements

Potential improvements include:

- Deployment of the frontend and backend.
- Docker-based containerization.
- CI/CD integration.
- Expanded automated test coverage.
- Additional notification delivery mechanisms.
- Improved timetable scheduling functionality.
- API documentation using OpenAPI/Swagger.

---

## 15. Author

**Vidushi Mishra**

B.Tech – Computer Science and Engineering

GitHub: [Vidushi7272](https://github.com/Vidushi7272)

Project Repository:

[Schedule Reminder](https://github.com/Vidushi7272/Schedule-Reminder)
