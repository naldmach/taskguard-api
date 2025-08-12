# TaskGuard Management API

A robust RESTful API built with Java Spring Boot for managing tasks and projects with user authentication and role-based access control.

## 🚀 Features

- **JWT Authentication** - Secure token-based authentication
- **Role-Based Access Control** - Admin, Manager, and User roles
- **Project Management** - Create, update, and manage projects
- **Task Management** - Full CRUD operations for tasks
- **User Management** - User registration, authentication, and role assignment
- **API Documentation** - Swagger/OpenAPI documentation
- **Database Auditing** - Automatic timestamp tracking

## 🛠️ Technologies

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database operations
- **MySQL** - Primary database
- **JWT** - JSON Web Tokens for authentication
- **Maven** - Dependency management
- **Swagger/OpenAPI** - API documentation

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Git

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd taskguard-api
```

### 2. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE taskguard;
CREATE USER 'taskguard_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON taskguard.* TO 'taskguard_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Configuration

Update `src/main/resources/application.yml` with your database credentials:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/taskguard?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
    username: taskguard_user
    password: your_password
```

### 4. Build and Run

```bash
mvn clean install
mvn spring-boot:run
```

The API will be available at: `http://localhost:8080/api`

## 📚 API Documentation

Once the application is running, you can access the Swagger UI at:

- **Swagger UI**: `http://localhost:8080/api/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/api/api-docs`

## 🔐 Authentication

### Default Admin User

The application automatically creates a default admin user:

- **Username**: `admin`
- **Password**: `admin123`
- **Role**: `ADMIN`

### Login

```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

### Using JWT Token

Include the JWT token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## 📖 API Endpoints

### Authentication

- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `GET /api/auth/me` - Get current user info

### Users

- `GET /api/users` - Get all users (Admin only)
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Projects

- `GET /api/projects` - Get all accessible projects
- `GET /api/projects/{id}` - Get project by ID
- `POST /api/projects` - Create new project
- `PUT /api/projects/{id}` - Update project
- `DELETE /api/projects/{id}` - Delete project
- `POST /api/projects/{id}/members/{userId}` - Add member to project
- `DELETE /api/projects/{id}/members/{userId}` - Remove member from project

### Tasks

- `GET /api/tasks` - Get all accessible tasks
- `GET /api/tasks/{id}` - Get task by ID
- `POST /api/tasks` - Create new task
- `PUT /api/tasks/{id}` - Update task
- `DELETE /api/tasks/{id}` - Delete task
- `GET /api/tasks/project/{projectId}` - Get tasks by project
- `GET /api/tasks/assigned` - Get assigned tasks
- `GET /api/tasks/overdue` - Get overdue tasks

## 🏗️ Project Structure

```
src/main/java/com/taskguard/
├── TaskGuardApplication.java          # Main application class
├── config/                           # Configuration classes
│   ├── SecurityConfig.java          # Spring Security configuration
│   ├── OpenApiConfig.java           # Swagger configuration
│   └── DataInitializer.java        # Database initialization
├── controller/                       # REST controllers
│   ├── AuthController.java          # Authentication endpoints
│   ├── ProjectController.java       # Project management
│   └── TaskController.java          # Task management
├── dto/                             # Data Transfer Objects
│   ├── AuthRequest.java             # Login request
│   └── AuthResponse.java            # Login response
├── entity/                          # JPA entities
│   ├── User.java                    # User entity
│   ├── Role.java                    # Role entity
│   ├── Project.java                 # Project entity
│   ├── Task.java                    # Task entity
│   ├── ProjectStatus.java           # Project status enum
│   ├── TaskStatus.java              # Task status enum
│   └── TaskPriority.java            # Task priority enum
├── repository/                      # Data access layer
│   ├── UserRepository.java          # User data operations
│   ├── RoleRepository.java          # Role data operations
│   ├── ProjectRepository.java       # Project data operations
│   └── TaskRepository.java          # Task data operations
├── security/                        # Security components
│   ├── JwtTokenProvider.java        # JWT token utilities
│   └── JwtAuthenticationFilter.java # JWT authentication filter
└── service/                         # Business logic layer
    ├── UserService.java             # User business logic
    ├── ProjectService.java          # Project business logic
    ├── TaskService.java             # Task business logic
    └── impl/                        # Service implementations
        ├── UserServiceImpl.java
        ├── ProjectServiceImpl.java
        └── TaskServiceImpl.java
```

## 🔒 Security Features

- **JWT Authentication** - Stateless authentication
- **Role-Based Access Control** - Fine-grained permissions
- **CORS Configuration** - Cross-origin resource sharing
- **Password Encryption** - BCrypt password hashing
- **Input Validation** - Bean validation annotations

## 🧪 Testing

Run the test suite:

```bash
mvn test
```

## 🚀 Deployment

### Production Considerations

1. Change the JWT secret in `application.yml`
2. Use environment variables for sensitive data
3. Configure proper database credentials
4. Set up HTTPS in production
5. Configure proper logging levels

### Docker Deployment

```bash
mvn clean package
docker build -t taskguard-api .
docker run -p 8080:8080 taskguard-api
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:

- Email: donald.develops@gmail.com
- Issues: GitHub Issues
- Documentation: Swagger UI at `/api/swagger-ui.html`

## 🔄 Version History

- **v1.0.0** - Initial release with core functionality
  - User authentication and authorization
  - Project and task management
  - Role-based access control
  - JWT security
  - API documentation
