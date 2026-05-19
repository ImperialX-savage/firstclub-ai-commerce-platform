# Auth Service API

Base path:

```text
/api/v1/auth
```

Swagger UI:

```text
/swagger-ui.html
```

OpenAPI JSON:

```text
/v3/api-docs
```

## Signup

```http
POST /api/v1/auth/signup
Content-Type: application/json
```

```json
{
  "email": "ada@firstclub.test",
  "password": "Str0ng!Passw0rd",
  "firstName": "Ada",
  "lastName": "Lovelace",
  "phoneNumber": "+919876543210"
}
```

Creates a `CUSTOMER` account, hashes the password with BCrypt, and returns an access token plus refresh token.

## Login

```http
POST /api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email": "ada@firstclub.test",
  "password": "Str0ng!Passw0rd"
}
```

Returns a JWT access token and database-backed refresh token.

## Refresh

```http
POST /api/v1/auth/refresh
Content-Type: application/json
```

```json
{
  "refreshToken": "refresh-token-value"
}
```

Refresh tokens are hashed before storage and rotated on every use.

## Current User

```http
GET /api/v1/auth/me
Authorization: Bearer <access-token>
```

Requires one of:

- `CUSTOMER`
- `ADMIN`
- `DELIVERY_AGENT`
