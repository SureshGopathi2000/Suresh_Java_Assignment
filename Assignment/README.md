# 📂 Project Management API (Spring Boot & JWT)

This project is a RESTful API built with Spring Boot, serving as a backend for managing projects and their associated tasks. It features robust user **Authentication** and **Authorization** using JSON Web Tokens (JWT) to ensure data isolation.

## 🚀 1. Setup and Running the Application

### Prerequisites

* **Java Development Kit (JDK):** Version 17 or newer.
* **Build Tool:** Maven 3.x.
* **Database:** Configured to use an H2 in-memory database by default for easy setup.

### A. Configuration

The primary configuration file is `src/main/resources/application.properties`.

1.  **Database:** By default, the application uses an in-memory **H2 database**.
    * `spring.datasource.url=jdbc:h2:mem:pmdb`
    * `spring.h2.console.enabled=true`
    * To view the database console, run the app and navigate to: `http://localhost:8080/h2-console` (use `pmdb` as the JDBC URL).
2.  **Server Port:** Runs on port 8080.
3.  **JWT Secret:** Update the secret key for production environments.

### B. Running the Application

1.  Clone or download this repository.
2.  Navigate to the project's root directory in your terminal.
3.  Execute the Spring Boot run command:

    ```bash
    mvn spring-boot:run
    ```

The application will start, and the console will show: `Started Application in X seconds (process running for Y)`

---

## 🔐 2. Authentication & Authorization Flow

All API operations require a JWT **Bearer Token** obtained via the `/auth/login` endpoint.

| Method | URL | Description | Required Auth | Request Body Example |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Creates a new user account. | Public | `{"email": "user@example.com", "password": "securePassword123"}` |
| `POST` | `/api/auth/login` | Authenticates user and returns a **JWT**. | Public | `{"email": "user@example.com", "password": "securePassword123"}` |

> **Authorization Header Format:**
> For all secured endpoints, set the HTTP header:
> `Authorization: Bearer <your_jwt_token_here>`

---

## 📝 3. API Endpoints: Project Management (Secured)

These endpoints handle CRUD operations for Project resources. All operations are **scoped** to the authenticated user.

| Method | URL | Description | Request Body Example | Success Status |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/projects` | **Create** a new project. | `{"name": "App Redesign", "description": "Phase 1 UX overhaul."}` | `200 OK` / `201 Created` |
| `GET` | `/api/projects` | **Read** all projects owned by the current user. | *None* | `200 OK` |
| `GET` | `/api/projects/{projectId}` | **Read** a specific project. | *None* | `200 OK` |
| `PUT` | `/api/projects/{projectId}` | **Update** a project's details. | `{"name": "App Redesign (Revised)"}` | `200 OK` |
| `DELETE` | `/api/projects/{projectId}` | **Delete** a project (and all associated tasks). | *None* | `204 No Content` |

---

## ✅ 4. API Endpoints: Task Management (Secured & Nested)

These endpoints handle CRUD operations for Task resources, which are nested under their parent Project.

| Method | URL | Description | Request Body Example | Success Status |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/projects/{projectId}/tasks` | **Create** a new task for the specified project. | `{"title": "Setup database schema", "priority": "HIGH"}` | `200 OK` / `201 Created` |
| `GET` | `/api/projects/{projectId}/tasks` | **Read** all tasks for a specific project. | *None* | `200 OK` |
| `GET` | `/api/projects/{projectId}/tasks/{taskId}` | **Read** a specific task. | *None* | `200 OK` |
| `PUT` | `/api/projects/{projectId}/tasks/{taskId}` | **Update** a specific task (e.g., change status). | `{"status": "IN_PROGRESS"}` | `200 OK` |
| `DELETE` | `/api/projects/{projectId}/tasks/{taskId}` | **Delete** a specific task. | *None* | `204 No Content` |

---

## 🧱 5. Database Schema Design (ERD)

The system uses a simple, hierarchical **One-to-Many** structure to ensure clear ownership and data organization.



| Table | Relationship | Key Fields and Notes |
| :--- | :--- | :--- |
| **USER** | **1:M** to PROJECT | `id (PK)`, `email (Unique)`, `password` |
| **PROJECT** | **M:1** to USER, **1:M** to TASK | `id (PK)`, `name`, `description`, **`user_id (FK)`** |
| **TASK** | **M:1** to PROJECT | `id (PK)`, `title`, `status` (Enum), `priority` (Enum), **`project_id (FK)`** |

### Serialization Note

The bi-directional relationship between `Project` and `Task` is handled using the **`@JsonIgnore`** annotation on the `List<Task>` field within the `Project` entity to prevent infinite JSON recursion errors.