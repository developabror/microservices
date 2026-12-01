# Microservices demo: Spring Cloud Gateway, Eureka and JWT auth

A small marketplace-style backend split into services. I built it to practise the core Spring Cloud building blocks: service discovery, an API gateway, token-based authentication shared between services, and caching.

This is a learning project, not production code.

## Architecture

```
client
  |
  v
gateway-app (:8080) ---- looks up services in ----> service-registery (Eureka, :8761)
  |
  |-- /auth/**   --> auth-app   (:8081) --> PostgreSQL
  `-- /seller/** --> seller-app (:8082) --> PostgreSQL, Redis
```

`auth-app` and `seller-app` register themselves in Eureka. The gateway resolves them by service name (`lb://auth-app`, `lb://seller-app`), so it never needs their host or port.

## Modules

| Module | Port | What it does |
|---|---|---|
| `service-registery` | 8761 | Eureka server. The other services register here. |
| `gateway-app` | 8080 | Spring Cloud Gateway. Routes `/auth/**` to `auth-app` and `/seller/**` to `seller-app` through the client-side load balancer. |
| `auth-app` | 8081 | Sign-up and sign-in. Passwords are hashed with BCrypt, users are stored in PostgreSQL, and a signed JWT (HS256) is returned on sign-in. |
| `seller-app` | 8082 | Product API. A servlet filter reads the `Authorization: Bearer` token, loads the user and fills the Spring Security context. Uses Spring Cache with Redis. |
| `demo` | 8085 | Standalone sandbox for Spring Cache (`@Cacheable`) with JPA. Not routed through the gateway. |

## Tech stack

- Java 17, Maven
- Spring Boot 3.4 (the gateway runs on 3.3)
- Spring Cloud: Gateway, Netflix Eureka
- Spring Security, JJWT 0.11.5
- Spring Data JPA, PostgreSQL
- Spring Cache with Redis
- springdoc-openapi (Swagger UI)

## API

All routes below are reachable through the gateway on port 8080.

**auth-app**

| Method | Path | Description |
|---|---|---|
| `GET` | `/auth` | Simple availability check |
| `POST` | `/auth/signUp` | Create a user. Body: `fullName`, `username`, `password`, `role` (`USER`, `ADMIN` or `SELLER`). Returns `409` if the username is taken. |
| `POST` | `/auth/signIn` | Check the credentials and return a JWT in the `payload` field |

**seller-app**

| Method | Path | Description |
|---|---|---|
| `GET` | `/seller/product` | List products |
| `GET` | `/seller/product/{id}` | Get one product |
| `POST` | `/seller/product` | Create a product. Body: `name`, `description`, `price`. |
| `PUT` | `/seller/product/{id}` | Update a product and evict it from the cache |

Swagger UI is served by each service directly: `http://localhost:8081/auth/swagger` and `http://localhost:8082/seller/swagger`.

## Running locally

You need JDK 17 or newer, a PostgreSQL database and a Redis server (default `localhost:6379`).

### 1. Configuration

`auth-app` and `seller-app` read their settings from `src/main/resources/application.yaml`. Point them at your own database and use your own JWT secret, either by editing the file or with environment variables:

| Setting | Environment variable |
|---|---|
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` |
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` |
| `jwt.signatureAlgorithm` | `JWT_SIGNATUREALGORITHM` |

Both services must use the same database and the same JWT secret, because `seller-app` verifies the tokens that `auth-app` issues and looks up the user that `auth-app` created. The secret must be Base64-encoded and at least 256 bits long. Tables are created automatically on startup (`ddl-auto: update`).

### 2. Start the services

Start them in this order, each in its own terminal from the repository root:

```bash
cd service-registery && ./mvnw spring-boot:run
cd auth-app          && ./mvnw spring-boot:run
cd seller-app        && ./mvnw spring-boot:run
cd gateway-app       && ./mvnw spring-boot:run
```

On Windows use `mvnw.cmd` instead of `./mvnw`. The Eureka dashboard at `http://localhost:8761` shows which services have registered.

### 3. Try it

```bash
# create a user
curl -X POST http://localhost:8080/auth/signUp \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Test User","username":"test","password":"secret123","role":"SELLER"}'

# sign in; the token is in the "payload" field of the response
curl -X POST http://localhost:8080/auth/signIn \
  -H "Content-Type: application/json" \
  -d '{"username":"test","password":"secret123"}'

# call the product API with the token
curl http://localhost:8080/seller/product \
  -H "Authorization: Bearer <token>"
```

## Related

[epam-wca-25-microservices-example](https://github.com/developabror/epam-wca-25-microservices-example) is a stripped-down version of the same idea: only the registry, the gateway and two stub services.

---

Built by [Abror Abduganiev](https://www.linkedin.com/in/abror-abduganiev).
