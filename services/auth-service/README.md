# auth-service

Production-ready authentication service for FirstClub AI Commerce.

## Capabilities

- Signup and login APIs
- BCrypt password hashing
- JWT access token generation
- Database-backed refresh tokens
- Role-based access control for `CUSTOMER`, `ADMIN`, and `DELIVERY_AGENT`
- PostgreSQL persistence with Flyway migrations
- Spring Security filter chain
- Validation and global exception handling
- Swagger/OpenAPI documentation

## Local Run

```bash
mvn -pl services/auth-service spring-boot:run
```

Swagger UI is available at:

```text
http://localhost:8081/swagger-ui.html
```

## Tests

```bash
mvn -pl services/auth-service test
mvn -pl services/auth-service verify
```

The integration tests use PostgreSQL through Testcontainers.
