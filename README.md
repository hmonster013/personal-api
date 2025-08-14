# Personal API

A modern Spring Boot REST API for personal portfolio management with clean architecture and production-ready features.

## 🏗️ Architecture

This project follows **Clean Architecture** principles with the following structure:

```
src/main/java/com/example/personalapi/
├── controller/          # REST API controllers
├── service/            # Business logic services
│   └── impl/          # Service implementations
├── repository/         # Data access layer
├── entity/            # JPA entities (Blog, Project, Experience, etc.)
├── dto/               # Data Transfer Objects
│   ├── request/       # Request DTOs
│   └── response/      # Response DTOs
├── mapper/            # Entity-DTO mappers
├── config/            # Configuration classes
├── exception/         # Custom exceptions and handlers
├── security/          # Security configurations and JWT utilities
└── utils/             # Utility classes
```

## 🚀 Features

- **Spring Boot 3.5.4** with Java 17
- **Spring Security** with JWT authentication
- **PostgreSQL** database with **Flyway** migrations
- **Redis** for caching and session management
- **Cloudinary** for image/file management
- **Swagger/OpenAPI** documentation
- **Global Exception Handling** with consistent responses
- **Base classes** for entities, services, and repositories (DRY principle)
- **MapStruct** for entity-DTO mapping
- **Comprehensive testing** structure with H2 in-memory database
- **Multiple profiles** (dev, test, prod)
- **Actuator** for monitoring and health checks

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Redis 6+ (optional, for caching)

## 🛠️ Setup

### 1. Clone the repository
```bash
git clone <repository-url>
cd personal-api
```

### 2. Environment Configuration
Create a `.env` file in the root directory (copy from `.env.example`):

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=personaldb
DB_USERNAME=postgres
DB_PASSWORD=your_password

# Cloudinary Configuration (for file uploads)
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret

# JWT Configuration
JWT_SECRET=your_jwt_secret_key_here
JWT_EXPIRATION=86400000

# Redis Configuration (optional)
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=

# CORS Configuration
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:4200
```

### 3. Database Setup
Create PostgreSQL database:
```sql
CREATE DATABASE personaldb;
```

### 4. Run the application
```bash
# Development mode
mvn spring-boot:run

# Or with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The application will start on `http://localhost:8080`

### 5. Database Migration
Flyway will automatically run migrations on startup. You can see the migration status in the logs:
```
Successfully validated 3 migrations (execution time 00:00.039s)
Current version of schema "public": 3
```

## 📚 API Documentation

Once the application is running, you can access:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **Actuator Health**: http://localhost:8080/actuator/health
- **Actuator Metrics**: http://localhost:8080/actuator/metrics

## 🔐 Authentication

The API uses JWT (JSON Web Token) for authentication.

### Authentication Endpoints
- **Login**: `POST /api/v1/auth/login`
- **Register**: `POST /api/v1/auth/register`
- **Refresh Token**: `POST /api/v1/auth/refresh`

### Authentication Flow
1. **Register/Login** with credentials
2. **Receive JWT token** in response
3. **Include token** in subsequent requests: `Authorization: Bearer <token>`
4. **Refresh token** when expired

## 🎯 API Endpoints

### Portfolio Management
- `GET /api/v1/blogs` - Get all blog posts
- `POST /api/v1/blogs` - Create new blog post
- `GET /api/v1/projects` - Get all projects
- `POST /api/v1/projects` - Create new project
- `GET /api/v1/experiences` - Get work experiences
- `GET /api/v1/skills` - Get skills
- `GET /api/v1/contacts` - Get contact information

## 🧪 Testing

### Run all tests
```bash
mvn test
```

### Run specific test categories
```bash
# Unit tests only
mvn test -Dtest="**/*UnitTest"

# Integration tests only
mvn test -Dtest="**/*IntegrationTest"
```

## 📁 Project Structure Details

### Base Classes
- **BaseEntity**: Common entity fields (id, createdAt, updatedAt, version)
- **BaseService**: Common CRUD operations interface
- **BaseServiceImpl**: Common CRUD operations implementation
- **BaseRepository**: Extended JpaRepository with Specification support

### Response Structure
All API responses follow a consistent structure:

```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "errors": null,
  "timestamp": "2024-01-01T12:00:00",
  "path": "/api/v1/endpoint"
}
```

### Exception Handling
Global exception handler provides consistent error responses:
- **Validation errors**: 400 Bad Request
- **Resource not found**: 404 Not Found
- **Authentication errors**: 401 Unauthorized
- **Authorization errors**: 403 Forbidden
- **Server errors**: 500 Internal Server Error

## 🔧 Configuration Profiles

### Development (`dev`) - Default
- PostgreSQL database with auto-update schema
- Debug logging enabled
- Hot reload with DevTools
- H2 console available at `/h2-console`

### Test (`test`)
- H2 in-memory database
- Flyway disabled for faster tests
- Debug logging for troubleshooting

### Production (`prod`)
- PostgreSQL database with validate-only schema
- Optimized logging (WARN level)
- Security hardened
- Flyway clean disabled for safety

## 📊 Database Schema

The application includes Flyway migrations for:
- **V1**: Users table with audit fields and triggers
- **V2**: Roles and Permissions system with associations
- **V3**: Default data (admin user, roles, permissions)

### Entity Structure
- **Blog**: Blog posts with content and metadata
- **Project**: Portfolio projects with technologies
- **Experience**: Work experience entries
- **Skills**: Technical skills with proficiency levels
- **Contact**: Contact information
- **Links**: Social media and external links

## 🚀 Production Deployment

### Using Docker (Recommended)
```bash
# Build application
mvn clean package -DskipTests

# Run with Docker Compose
docker-compose -f docker-compose.prod.yml up -d
```

### Manual Deployment
```bash
# Set production environment
export SPRING_PROFILES_ACTIVE=prod
export DB_HOST=your-prod-db-host
export DB_USERNAME=your-prod-username
export DB_PASSWORD=your-prod-password

# Run application
java -jar target/personal-api.jar
```

## 🧪 Testing Strategy

### Unit Tests
- Service layer testing with mocked dependencies
- Repository testing with `@DataJpaTest`
- Controller testing with `@WebMvcTest`

### Integration Tests
- Full application context testing
- Database integration with test containers
- API endpoint testing

### Test Coverage
```bash
# Run tests with coverage
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.
