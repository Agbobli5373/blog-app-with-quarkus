# Design Document

## Overview

The modern blog application will be built as a RESTful API using the Quarkus framework, following REST architectural principles and API-first design. The application provides comprehensive blog management capabilities through well-defined HTTP endpoints, with JWT-based authentication, comprehensive Swagger documentation, and built-in monitoring and observability features. The design leverages Quarkus's reactive capabilities and integrates with Hibernate ORM with Panache for data persistence.

## Architecture

### High-Level Architecture

```mermaid
graph TB
    Client[API Clients] --> Gateway[API Gateway/Load Balancer]
    Gateway --> RestLayer[REST API Layer - JAX-RS Resources]
    RestLayer --> ServiceLayer[Service Layer - Business Logic]
    ServiceLayer --> DataLayer[Data Layer - Panache Entities]
    DataLayer --> Database[(H2/PostgreSQL Database)]

    RestLayer --> Security[Security Layer - JWT Authentication]
    RestLayer --> Docs[Swagger/OpenAPI Documentation]
    RestLayer --> Monitoring[Monitoring & Observability]

    subgraph "REST Resources"
        AuthResource[Authentication Resource]
        BlogResource[Blog Resource]
        UserResource[User Resource]
        CommentResource[Comment Resource]
    end

    subgraph "Services"
        UserService[User Service]
        BlogService[Blog Service]
        CommentService[Comment Service]
        LikeService[Like Service]
    end

    subgraph "Entities"
        User[User Entity]
        BlogPost[BlogPost Entity]
        Comment[Comment Entity]
        Like[Like Entity]
    end

    subgraph "Cross-Cutting Concerns"
        Metrics[Metrics Collection]
        HealthChecks[Health Checks]
        Logging[Structured Logging]
    end
```

### Technology Stack

- **Framework**: Quarkus 3.x with JAX-RS for REST API
- **Authentication**: JWT tokens with SmallRye JWT
- **Database**: H2 (development) / PostgreSQL (production)
- **ORM**: Hibernate ORM with Panache
- **API Documentation**: SmallRye OpenAPI with Swagger UI
- **Monitoring**: MicroProfile Metrics and Health
- **Validation**: Bean Validation (JSR-303)
- **Logging**: Quarkus Logging with structured output
- **Testing**: REST Assured for API testing

## Components and Interfaces

### REST API Layer

**Authentication Resource (/api/auth)**

- POST /register - User registration
- POST /login - User authentication
- POST /refresh - Token refresh
- POST /logout - User logout
- JWT token generation and validation
- Password hashing using BCrypt

**Blog Resource (/api/posts)**

- GET /posts - List posts with pagination and filtering
- GET /posts/{id} - Get single post
- POST /posts - Create new post
- PUT /posts/{id} - Update post
- DELETE /posts/{id} - Delete post
- POST /posts/{id}/like - Toggle like
- GET /posts/{id}/likes - Get like information

**User Resource (/api/users)**

- GET /users/me - Get current user profile
- PUT /users/me - Update current user profile
- PUT /users/me/password - Change password
- GET /users/{id} - Get public user profile
- GET /users/{id}/posts - Get user's posts
- DELETE /users/me - Deactivate account

**Comment Resource (/api/comments)**

- GET /posts/{id}/comments - Get post comments
- POST /posts/{id}/comments - Create comment
- PUT /comments/{id} - Update comment
- DELETE /comments/{id} - Delete comment

### Service Layer

**User Service**

- User registration and validation
- Password management and hashing
- User profile management
- Account deactivation

**Blog Service**

- Post CRUD operations with authorization
- Search and filtering functionality
- Tag management
- Content validation and sanitization

**Comment Service**

- Comment CRUD operations
- Comment moderation
- Authorization checks

**Like Service**

- Like/unlike toggle functionality
- Like count aggregation
- User-specific like status

### API Documentation

**OpenAPI Specification**

- Comprehensive endpoint documentation
- Request/response schemas
- Authentication requirements
- Example requests and responses
- Error response documentation

**Swagger UI Integration**

- Interactive API documentation
- Try-it-out functionality
- Schema visualization
- Authentication testing

## Data Models

### User Entity

```java
@Entity
public class User extends PanacheEntity {
    @Column(unique = true)
    public String username;

    @Column(unique = true)
    public String email;

    public String passwordHash;

    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL)
    public List<BlogPost> posts;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    public List<Comment> comments;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    public List<Like> likes;
}
```

### BlogPost Entity

```java
@Entity
public class BlogPost extends PanacheEntity {
    @NotBlank
    public String title;

    @NotBlank
    @Column(columnDefinition = "TEXT")
    public String content;

    public String tags; // Comma-separated tags

    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    @ManyToOne
    public User author;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    public List<Comment> comments;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL)
    public List<Like> likes;
}
```

### Comment Entity

```java
@Entity
public class Comment extends PanacheEntity {
    @NotBlank
    @Column(columnDefinition = "TEXT")
    public String content;

    public LocalDateTime createdAt;

    public LocalDateTime updatedAt;

    @ManyToOne
    public User user;

    @ManyToOne
    public BlogPost post;
}
```

### Like Entity

```java
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "post_id"}))
public class Like extends PanacheEntity {
    @ManyToOne
    public User user;

    @ManyToOne
    public BlogPost post;

    public LocalDateTime createdAt;
}
```

## Error Handling

### Exception Hierarchy

- `BlogAppException` (base exception)
- `AuthenticationException` (authentication failures)
- `AuthorizationException` (authorization failures)
- `ValidationException` (input validation errors)
- `ResourceNotFoundException` (entity not found)

### Error Response Strategy

**Standardized Error Response Format**

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Invalid input data",
    "details": [
      {
        "field": "email",
        "message": "Email format is invalid"
      }
    ],
    "timestamp": "2024-01-15T10:30:00Z",
    "path": "/api/auth/register"
  }
}
```

**HTTP Status Code Mapping**

- 400 Bad Request - Validation errors
- 401 Unauthorized - Authentication required
- 403 Forbidden - Authorization denied
- 404 Not Found - Resource not found
- 409 Conflict - Resource conflict
- 500 Internal Server Error - System errors

### Validation Strategy

- Bean Validation annotations on DTOs and entities
- Custom validators for business rules
- Comprehensive validation error responses
- Input sanitization for security

## Testing Strategy

### Unit Testing

- Service layer business logic testing
- Entity validation testing
- Utility function testing
- Mock external dependencies

### Integration Testing

- REST endpoint testing with REST Assured
- Database integration testing
- Authentication flow testing
- JWT token validation testing

### API Testing

- Contract testing with OpenAPI specification
- Response schema validation
- Error response testing
- Performance testing for API endpoints

### Test Data Management

- Test fixtures for consistent test data
- Database cleanup between tests
- Separate test database configuration
- Mock user scenarios and API responses

## Monitoring and Observability

### Health Checks

**Liveness Probe** (`/health/live`)

- Application startup status
- Critical component availability

**Readiness Probe** (`/health/ready`)

- Database connectivity
- External service dependencies
- Resource availability

### Metrics Collection

**Application Metrics** (`/metrics`)

- Request count and response times
- Error rates by endpoint
- Database connection pool metrics
- JVM memory and garbage collection

**Custom Business Metrics**

- User registration rate
- Post creation frequency
- Comment and like activity
- API usage patterns

### Logging Strategy

**Structured Logging**

- JSON formatted log entries
- Correlation IDs for request tracing
- Log levels: ERROR, WARN, INFO, DEBUG
- Security event logging

**Log Categories**

- Authentication events
- Authorization failures
- API request/response logging
- Database operation logging
- Performance metrics

## Security Considerations

### API Security

- JWT token expiration and refresh mechanism
- Secure password hashing with BCrypt
- Rate limiting for API endpoints
- CORS configuration for cross-origin requests

### Authorization Security

- Resource-based access control
- Owner-based authorization for posts and comments
- Role-based permissions (user, admin)
- API key validation for external integrations

### Data Security

- Input sanitization and validation
- SQL injection prevention through Panache
- Secure handling of sensitive data
- Audit logging for security events
- HTTPS enforcement in production

## Performance Considerations

### API Performance

- Response caching for read-heavy endpoints
- Database query optimization
- Pagination for large result sets
- Asynchronous processing for heavy operations

### Database Optimization

- Proper indexing on frequently queried fields
- Connection pooling configuration
- Query optimization and monitoring
- Database migration strategies

### Scalability Considerations

- Stateless API design for horizontal scaling
- Load balancing support
- Database read replicas for scaling reads
- Microservice-ready architecture
- Container deployment support
