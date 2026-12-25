# Schedule Reminder

A full-stack web application for managing academic schedules, subjects, timetable entries, and reminders. Built using Java Spring Boot and React, the application provides secure authentication, role-based access control, and a dedicated administration dashboard.

## Features

### Authentication and Security
- User registration and login.
- Password hashing using BCrypt.
- JWT-based stateless authentication.
- Role-based access control with `USER` and `ADMIN` roles.
- Protected API endpoints.
- Request validation and centralized exception handling.

### User Dashboard
- Create, view, update, and delete subjects.
- Manage timetable entries.
- Create and manage reminders.
- Associate timetable entries and reminders with subjects.
- Access personal application features through an authenticated dashboard.

### Admin Dashboard
- View registered users.
- View individual user details.
- Enable or disable user accounts.
- Restricted administrative operations using role-based authorization.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, JavaScript, Vite |
| Backend | Java 17, Spring Boot |
| Web Layer | Spring MVC |
| Security | Spring Security, JWT |
| Password Hashing | BCrypt |
| Database | MySQL |
| ORM | Spring Data JPA, Hibernate |
| Validation | Jakarta Bean Validation |
| Build Tool | Maven |
| API Testing | Postman |
| Version Control | Git, GitHub |

## Application Architecture

The application follows a layered backend architecture.

```text
React Frontend
      |
      | HTTP Requests (REST API)
      |
Spring Boot Backend
      |
      +-- Controller Layer
      |      Handles incoming API requests
      |
      +-- Service Layer
      |      Contains business logic
      |
      +-- Repository Layer
      |      Handles database operations
      |
      +-- Security Layer
      |      JWT authentication and authorization
      |
      +-- DTO Layer
      |      Request and response data transfer
      |
      +-- Exception Layer
             Centralized error handling
      |
   MySQL Database
