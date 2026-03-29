# Senior Java Spring Boot Developer – Take-Home Assessment by SAMOFOHA CHINWEUBA EMMANUEL

<!--Modules-->

### 1. `core-security-starter`
Reusable Spring Boot starter containing cross-cutting security concerns:
- JWT generation and validation
- JWT filter
- 401 and 403 handlers
- common error response format
- authenticated user request logging
- configuration properties
- Spring Boot auto-configuration

### 2. `sample-application`
Sample application consuming the starter and exposing required endpoints:
- `GET /api/public/health`
- `POST /api/auth/login`
- `GET /api/user/me`
- `GET /api/admin/users`

## Tech Choices

- Java 17+
- Spring Boot 3.5.13
- Spring Security 6.x as managed by Spring Boot 3.5.13
- JJWT 0.13.0
- H2 in-memory database
- MockMvc integration tests
- Maven multi-module build

## Why this sample solution covers

- user persistence
- login endpoint
- demo endpoints
- jwt token generation and Authentication
- Access Authorization


## How to Build

From the repository root:

```bash
mvn clean install
```

## Run the sample application

```bash or termninal and run the code below
cd sample-application
mvn spring-boot:run
```

The application starts on the default Spring Boot port: 8080 - http://localhost:8080

## Default demo credentials

- `admin / admin123`
- `user / user123`

Passwords are stored using BCrypt.

## Configuration

`sample-application/src/main/resources/application.yml`

```yaml
app:
  security:
    secret: my-super-secret-signing-key-for-jwt-demo-please-change-in-production-123456
    token-expiry-minutes: 60
    issuer: sample-application
```

## Example API usage
## Postman Testing

Test for the app health and status
GET http://localhost:8080/api/public/health

Expected Result (Json)
{"status":"UP"}

### Login

POST http://localhost:8080/api/auth/login 
  -Header: "Content-Type: application/json" \
  -Body(Raw) '{"username":"admin","password":"admin123"}'

Expected response:

```json
{
  "token": "<jwt>",
  "expiresIn": 3600
}
```

### Authenticated endpoint

```Postman
POST http://localhost:8080/api/user/me \
  -Header: "Authorization: Bearer <jwt>"
```

### Admin endpoint

```Postman
POST http://localhost:8080/api/admin/users \
  -Header: "Authorization: Bearer <jwt>"
```

Test with Bash

### Health

```bash
curl http://localhost:8080/api/public/health
```

Expected response:

```json
{"status":"UP"}
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

Expected response:

```json
{
  "token": "<jwt>",
  "expiresIn": 3600
}
```

### Authenticated endpoint

```bash
curl http://localhost:8080/api/user/me \
  -H "Authorization: Bearer <jwt>"
```

### Admin endpoint

```bash
curl http://localhost:8080/api/admin/users \
  -H "Authorization: Bearer <jwt>"
```

## Integration tests

The sample application includes MockMvc tests for:
- public endpoint access without authentication
- authentication success
- protected endpoint rejection without token
- authenticated user access
- admin-only endpoint forbidden for non-admin
- admin-only endpoint allowed for admin

Run tests with:

```bash
mvn test
```

## Notes

- The JWT contains `userId`, `username`, `roles`, and expiry.
- JWT validation is performed in the starter filter.
- 401 and 403 responses are centralized in the starter.
- Request logging includes authenticated user, roles, method, path, and response status.
- Auto-configuration is registered using:

```text
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```
