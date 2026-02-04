# Currency Exchange Rates Provider Service

A comprehensive Spring Boot application providing real-time currency exchange rates with JWT authentication, Redis caching, and Docker deployment.

## Features

- **JWT Authentication**: Secure API access with role-based authorization (USER, PREMIUM_USER, ADMIN)
- **Multiple Exchange Rate Providers**: Integrates with external APIs (fixer.io, exchangeratesapi.io) and custom mock providers
- **Redis Caching**: Fast access to frequently requested exchange rates with 2-hour TTL
- **Scheduled Updates**: Automatic hourly refresh of exchange rates from all providers
- **Trend Analysis**: Calculate percentage changes in exchange rates over custom periods (12H, 10D, 3M, 1Y)
- **Docker Deployment**: Complete Docker Compose setup with PostgreSQL, Redis, and Flask mock providers
- **API Documentation**: Interactive Swagger UI for API exploration
- **Code Quality**: Integrated Checkstyle, PMD, JaCoCo, and PITest for code analysis

## Prerequisites

- Java 21
- Maven 3.9+
- Docker and Docker Compose
- (Optional) DBeaver or another database tool

## Quick Start

### 1. Clone and Build

```bash
cd godel_task
mvn clean package -DskipTests
```

### 2. Start Services with Docker Compose

```bash
docker-compose up --build
```

This will start:
- PostgreSQL database (port 5432)
- Redis cache (port 6379)
- Mock Provider 1 (port 8081)
- Mock Provider 2 (port 8082)
- Currency Exchange Application (port 8080)

### 3. Access the Application

- **API Base URL**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

## API Documentation

### Authentication

#### Register a New User
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "email": "newuser@example.com",
  "password": "password123",
  "roles": ["ROLE_USER"]
}
```

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin"
}
```

Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "id": 1,
  "username": "admin",
  "email": "admin@currencyexchange.com",
  "roles": ["ROLE_ADMIN"]
}
```

### Currency Operations

#### Get All Currencies (Public)
```http
GET /api/v1/currencies
```

#### Add New Currency (ADMIN only)
```http
POST /api/v1/currencies?currency=CAD
Authorization: Bearer <token>
```

#### Get Exchange Rate (Public)
```http
GET /api/v1/currencies/exchange-rates?amount=15&from=USD&to=EUR
```

Response:
```json
{
  "from": "USD",
  "to": "EUR",
  "rate": 0.912000,
  "amount": 15,
  "convertedAmount": 13.68,
  "timestamp": "2026-02-04T10:00:00"
}
```

#### Refresh Exchange Rates (ADMIN only)
```http
POST /api/v1/currencies/refresh
Authorization: Bearer <token>
```

#### Get Currency Trend (ADMIN & PREMIUM_USER only)
```http
GET /api/v1/currencies/trends?from=USD&to=EUR&period=12H
Authorization: Bearer <token>
```

Response:
```json
{
  "from": "USD",
  "to": "EUR",
  "period": "12H",
  "previousRate": 0.920000,
  "currentRate": 0.912000,
  "changePercentage": -0.87,
  "previousTimestamp": "2026-02-03T22:00:00",
  "currentTimestamp": "2026-02-04T10:00:00"
}
```

## Test Users

The application comes with three pre-configured test users:

| Username | Password | Role | Permissions |
|----------|----------|------|-------------|
| admin | admin | ROLE_ADMIN | Full access to all endpoints |
| user | user | ROLE_USER | Read-only access |
| premium | premium | ROLE_PREMIUM_USER | Read access + trend analysis |

## Development

### Running Locally (without Docker)

1. **Start PostgreSQL**:
```bash
docker run -d --name postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=currency_exchange -p 5432:5432 postgres:16
```

2. **Start Redis**:
```bash
docker run -d --name redis -p 6379:6379 redis:7
```

3. **Start Mock Providers**:
```bash
cd docker/mock-provider-1
python app.py &
cd ../mock-provider-2
python app.py &
```

4. **Run Application**:
```bash
mvn spring-boot:run
```

### Running Tests

```bash
# Unit tests
mvn test

# Integration tests
mvn verify

# With code coverage
mvn clean test jacoco:report

# Mutation testing
mvn test pitest:mutationCoverage
```

### Code Quality Checks

```bash
# Checkstyle
mvn checkstyle:check

# PMD
mvn pmd:check

# All quality checks
mvn clean verify
```

## Architecture

### Technology Stack

- **Framework**: Spring Boot 3.2.5
- **Java Version**: 21
- **Security**: Spring Security + JWT (jjwt 0.12.3)
- **Database**: PostgreSQL 16 + Liquibase
- **Caching**: Redis 7
- **HTTP Client**: OpenFeign
- **API Documentation**: SpringDoc OpenAPI 3
- **Testing**: JUnit 5, Testcontainers, WireMock
- **Code Quality**: Checkstyle, PMD, JaCoCo, PITest

### Project Structure

```
src/
├── main/
│   ├── java/com/gravityguild/currencyexchange/
│   │   ├── client/              # Feign clients for external APIs
│   │   ├── config/              # Spring configurations
│   │   ├── controller/          # REST controllers
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── entity/              # JPA entities
│   │   ├── exception/           # Custom exceptions
│   │   ├── provider/            # Exchange rate providers
│   │   ├── repository/          # Spring Data repositories
│   │   ├── scheduler/           # Scheduled tasks
│   │   ├── security/            # Security components
│   │   ├── service/             # Business logic
│   │   └── util/                # Utility classes
│   └── resources/
│       ├── application.yml      # Application configuration
│       └── db/changelog/        # Liquibase migrations
└── test/                        # Test classes
```

## Configuration

Key configuration properties in `application.yml`:

```yaml
# JWT Configuration
jwt:
  secret: ${JWT_SECRET}
  expiration: 86400000  # 24 hours

# External API Configuration
exchange-rate-providers:
  fixer:
    api-key: ${FIXER_API_KEY}
    enabled: true
  exchangerates:
    api-key: ${EXCHANGERATES_API_KEY}
    enabled: true

# Cache Configuration
cache:
  rates:
    ttl: 7200  # 2 hours

# Scheduler Configuration
scheduler:
  exchange-rates:
    cron: "0 0 * * * *"  # Every hour
```

## Troubleshooting

### Application won't start
- Ensure PostgreSQL and Redis are running
- Check database connection settings in `application.yml`
- Verify JWT secret is properly configured

### Exchange rates not updating
- Check mock providers are running: `curl http://localhost:8081/health`
- Check application logs for scheduler execution
- Verify at least one currency is added to the system

### Authentication issues
- Ensure JWT token is included in Authorization header: `Bearer <token>`
- Check token hasn't expired (24 hour expiration)
- Verify user has appropriate role for the endpoint

## License

This project is created for educational purposes as part of the Gravity Guild AI task.

## Contact

For questions or support, please contact: support@gravityguild.com
