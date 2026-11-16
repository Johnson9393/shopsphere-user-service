# User service

Spring Boot service for shopper registration and profiles. Registration and login call the environment Cognito user pool. The profile row is stored in Aurora through RDS Proxy. Flyway creates the profile table. The pod identity role `user-service` is allowed to call `SignUp` and `InitiateAuth`. External Secrets mounts the pool id, client id, and issuer. No application JWT secret is used.

Local tests set `shopsphere.cognito.enabled=false` and keep the account in memory so the suite does not call AWS. The deployed chart sets `COGNITO_ENABLED=true`.

## API

The gateway exposes `/api/users` and rewrites it to these paths.

- `POST /api/v1/users/register`
- `POST /api/v1/users/login`
- `GET /api/v1/users/profile` requires `X-User-Id`, which the gateway sets from the Cognito subject
- `PUT /api/v1/users/profile`

## Run

```bash
mvn test
mvn spring-boot:run
```
