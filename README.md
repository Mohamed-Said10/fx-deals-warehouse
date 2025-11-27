# FX Deals Data Warehouse

A Spring Boot application for importing and persisting Foreign Exchange (FX) deal details into a PostgreSQL database for Bloomberg's data warehouse analysis.

## Table of Contents
- [Overview](#overview)
- [Features](#features)
- [Quick Start](#quick-start)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [API Documentation](#api-documentation)
- [Database](#database)
- [Validation Rules](#validation-rules)
- [Testing](#testing)
- [Deployment](#deployment)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)
- [Project Structure](#project-structure)
- [Contributing](#contributing)

## Overview

The FX Deals Data Warehouse is a robust Spring Boot application designed to handle the import and storage of Foreign Exchange deal information. It provides a RESTful API for importing deals with comprehensive validation, duplicate prevention, and individual transaction processing to ensure data integrity.

### Key Highlights
- Independent deal processing with no batch rollback
- Comprehensive field validation including ISO 4217 currency codes
- Duplicate prevention using unique deal identifiers
- Full Docker containerization for easy deployment
- High test coverage (>80%)
- Production-ready with proper error handling and logging

## Features

✅ **Deal Import**: Accept and persist FX deal details via REST API
✅ **Smart HTTP Status Codes**:
  - 201 Created - All deals imported successfully
  - 400 Bad Request - All deals failed or validation errors
  - 207 Multi-Status - Partial success (some deals succeeded, some failed)
✅ **Robust Validation**: Comprehensive field validation (missing fields, type format, ISO currency codes)
✅ **Duplicate Prevention**: Prevents importing the same deal twice using unique deal ID
✅ **No Rollback**: Individual row processing - successfully imported rows are saved even if others fail
✅ **PostgreSQL Database**: Production-ready relational database with optimized indexing
✅ **Docker Support**: Complete containerization with Docker Compose
✅ **Comprehensive Logging**: Structured logging with SLF4J/Logback
✅ **Exception Handling**: Proper error handling with meaningful, structured responses
✅ **Unit Testing**: High test coverage with JUnit 5 and Mockito
✅ **Clean Architecture**: Layered architecture with clear separation of concerns

## Quick Start

### Using Docker (Recommended - No Java/Maven Installation Required)

> **Windows Note**: The Makefile commands below require `make` which is not available by default on Windows. You have two options:
> 1. **Use direct docker-compose commands** (shown in parentheses below) - Works immediately on Windows
> 2. **Install make**: Use Git Bash, install via Chocolatey (`choco install make`), or use WSL

```bash
# 1. Navigate to project directory
cd fx-deals-warehouse

# 2. Start PostgreSQL and Application
docker-compose up -d

# 3. Wait for services to be healthy (about 30 seconds)
docker-compose ps

# 4. Verify application is running
curl http://localhost:8080/actuator/health

# 5. Import sample data
curl -X POST http://localhost:8080/api/deals/import \
  -H "Content-Type: application/json" \
  -d '[{
    "dealUniqueId": "DEAL001",
    "fromCurrencyIsoCode": "USD",
    "toCurrencyIsoCode": "EUR",
    "dealTimestamp": "2024-01-15T10:30:00Z",
    "dealAmount": 1000000.50
  }]'

# 6. View all deals
curl http://localhost:8080/api/deals
```

Your application is now running at **http://localhost:8080**!

### Stop the Application
```bash
docker-compose down
```

## Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming Language |
| Spring Boot | 3.2.0 | Application Framework |
| Spring Data JPA | 3.2.0 | Data Access Layer |
| PostgreSQL | 15.3 | Relational Database |
| Maven | 3.9 | Build Tool |
| Docker | 20.10+ | Containerization |
| JUnit 5 | 5.10.0 | Testing Framework |
| Mockito | 5.3.1 | Mocking Framework |
| Lombok | 1.18.30 | Reduce Boilerplate |
| Jakarta Validation | 3.0.2 | Bean Validation |
| Logback | 1.4.11 | Logging |

## Prerequisites

### For Docker Deployment (Recommended)
- Docker 20.10+ and Docker Compose 2.0+
- That's it! No Java or Maven required on your machine

### For Local Development
- Java 17+
- Maven 3.6+
- PostgreSQL 15+ (or use Docker for database only)

## Installation & Setup

### Option 1: Docker Deployment (No Local Java/Maven Required)

1. **Clone the repository**
```bash
git clone https://github.com/yourusername/fx-deals-warehouse.git
cd fx-deals-warehouse
```

2. **Start all services**
```bash
docker-compose up -d
```

3. **Check status**
```bash
docker-compose ps
```

4. **View logs**
```bash
docker-compose logs -f fx-deals-app
```

### Option 2: Local Development with Java & Maven

1. **Start PostgreSQL Database**
```bash
# Using Docker for PostgreSQL only
docker-compose up -d postgres

# Or use local PostgreSQL and create database
psql -U postgres -c "CREATE DATABASE fxdeals;"
psql -U postgres -d fxdeals -f docker/init.sql
```

2. **Configure application (if needed)**
Edit `src/main/resources/application.yml` to match your PostgreSQL configuration.

3. **Build and run**
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

4. **Verify**
```bash
curl http://localhost:8080/actuator/health
```

## API Documentation

### Base URL
```
http://localhost:8080
```

### 1. Import FX Deals

**Endpoint:** `POST /api/deals/import`

**Description:** Import a batch of FX deals. Each deal is processed independently with proper HTTP status codes based on results.

**HTTP Status Codes:**
- `201 Created` - All deals imported successfully
- `207 Multi-Status` - Partial success (some succeeded, some failed)
- `400 Bad Request` - All deals failed or validation errors

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
[
  {
    "dealUniqueId": "DEAL001",
    "fromCurrencyIsoCode": "USD",
    "toCurrencyIsoCode": "EUR",
    "dealTimestamp": "2024-01-15T10:30:00Z",
    "dealAmount": 1000000.50
  },
  {
    "dealUniqueId": "DEAL002",
    "fromCurrencyIsoCode": "GBP",
    "toCurrencyIsoCode": "JPY",
    "dealTimestamp": "2024-01-15T11:00:00Z",
    "dealAmount": 500000.00
  }
]
```

**Success Response (201 Created):**
```json
{
  "successCount": 2,
  "failureCount": 0,
  "results": [
    {
      "dealId": "DEAL001",
      "status": "SUCCESS",
      "message": "Deal imported successfully"
    },
    {
      "dealId": "DEAL002",
      "status": "SUCCESS",
      "message": "Deal imported successfully"
    }
  ]
}
```

**Partial Success Response (207 Multi-Status):**
```json
{
  "successCount": 1,
  "failureCount": 1,
  "results": [
    {
      "dealId": "DEAL001",
      "status": "SUCCESS",
      "message": "Deal imported successfully"
    },
    {
      "dealId": "DEAL002",
      "status": "FAILURE",
      "message": "Deal with ID DEAL002 already exists"
    }
  ]
}
```

**All Failed Response (400 Bad Request):**
```json
{
  "successCount": 0,
  "failureCount": 1,
  "results": [
    {
      "dealId": "DEAL001",
      "status": "FAILURE",
      "message": "Deal with ID DEAL001 already exists"
    }
  ]
}
```

**Validation Error Response (400 Bad Request):**
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    "From Currency ISO Code must be a valid ISO 4217 currency code",
    "Deal Amount must be greater than zero"
  ],
  "path": "/api/deals/import"
}
```

### 2. Get All Deals

**Endpoint:** `GET /api/deals`

**Description:** Retrieve all FX deals from the database.

**Example Request:**
```bash
curl http://localhost:8080/api/deals
```

**Success Response (200 OK):**
```json
[
  {
    "id": 1,
    "dealUniqueId": "DEAL001",
    "fromCurrencyIsoCode": "USD",
    "toCurrencyIsoCode": "EUR",
    "dealTimestamp": "2024-01-15T10:30:00",
    "dealAmount": 1000000.50,
    "createdAt": "2024-01-15T10:35:00"
  }
]
```

### 3. Get Deal by ID

**Endpoint:** `GET /api/deals/{dealId}`

**Description:** Retrieve a specific deal by its unique identifier.

**Example Request:**
```bash
curl http://localhost:8080/api/deals/DEAL001
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "dealUniqueId": "DEAL001",
  "fromCurrencyIsoCode": "USD",
  "toCurrencyIsoCode": "EUR",
  "dealTimestamp": "2024-01-15T10:30:00",
  "dealAmount": 1000000.50,
  "createdAt": "2024-01-15T10:35:00"
}
```

**Not Found (404):**
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Deal with ID NONEXISTENT not found",
  "path": "/api/deals/NONEXISTENT"
}
```

### 4. Health Check Endpoints

**Simple Health Check:**
```bash
curl http://localhost:8080/api/deals/health
# Response: "FX Deals Service is running"
```

**Detailed Health Check (Actuator):**
```bash
curl http://localhost:8080/actuator/health
```
```json
{
  "status": "UP"
}
```

## Database

### Schema

```sql
CREATE TABLE fx_deals (
    id BIGSERIAL PRIMARY KEY,
    deal_unique_id VARCHAR(255) NOT NULL UNIQUE,
    from_currency_iso_code VARCHAR(3) NOT NULL,
    to_currency_iso_code VARCHAR(3) NOT NULL,
    deal_timestamp TIMESTAMP NOT NULL,
    deal_amount DECIMAL(19, 4) NOT NULL CHECK (deal_amount > 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_diff_currencies CHECK (from_currency_iso_code != to_currency_iso_code)
);

-- Indexes for performance
CREATE INDEX idx_deal_unique_id ON fx_deals(deal_unique_id);
CREATE INDEX idx_deal_timestamp ON fx_deals(deal_timestamp);
CREATE INDEX idx_currencies ON fx_deals(from_currency_iso_code, to_currency_iso_code);
CREATE INDEX idx_created_at ON fx_deals(created_at);
```

### Database Access

When running with Docker:
```bash
# Access PostgreSQL
docker exec -it fx-deals-postgres psql -U postgres -d fxdeals

# View all deals
SELECT * FROM fx_deals;

# Count deals
SELECT COUNT(*) FROM fx_deals;
```

### Connection Details

| Parameter | Value |
|-----------|-------|
| Host | localhost (or `postgres` within Docker network) |
| Port | 5432 |
| Database | fxdeals |
| Username | postgres |
| Password | postgres |

## Validation Rules

### Field Validations

| Field | Validation Rules |
|-------|------------------|
| `dealUniqueId` | • Must not be blank<br>• Maximum 255 characters<br>• Must be unique in database |
| `fromCurrencyIsoCode` | • Must not be blank<br>• Exactly 3 characters<br>• Valid ISO 4217 currency code<br>• Cannot equal `toCurrencyIsoCode` |
| `toCurrencyIsoCode` | • Must not be blank<br>• Exactly 3 characters<br>• Valid ISO 4217 currency code<br>• Cannot equal `fromCurrencyIsoCode` |
| `dealTimestamp` | • Must not be null<br>• ISO 8601 format (YYYY-MM-DDTHH:mm:ssZ)<br>• Cannot be in the future |
| `dealAmount` | • Must not be null<br>• Must be positive (> 0)<br>• Maximum 15 integer digits + 4 decimal places |

### Supported Currency Codes

The application validates against 180+ official ISO 4217 currency codes including:
- Major currencies: USD, EUR, GBP, JPY, CHF, CAD, AUD, CNY, INR, BRL
- All other valid ISO 4217 codes

**Note:** Codes like ZZZ, ABC, QQQ are **not** valid and will be rejected.

### Business Rules

1. **Duplicate Prevention**: Each `dealUniqueId` must be unique
2. **Currency Validation**: Both currencies must be different
3. **Independent Processing**: Each deal in a batch is processed independently
4. **No Rollback**: Successfully imported deals are saved even if others fail

## Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html

# Run specific test class
mvn test -Dtest=FxDealControllerTest

# Run specific test method
mvn test -Dtest=FxDealServiceTest#importDeals_WithValidDeals_ShouldSucceed
```

### Test Coverage

The project maintains high test coverage:
- **Overall Coverage:** >80%
- **Service Layer:** >90%
- **Controller Layer:** >85%
- **Validation Layer:** >90%

### Test Structure

```
src/test/java/
├── controller/
│   └── FxDealControllerTest.java       # REST API tests
├── service/
│   └── FxDealServiceTest.java          # Business logic tests
├── repository/
│   └── FxDealRepositoryTest.java       # Data access tests
└── validation/
    └── CurrencyValidatorTest.java      # Validation tests
```

### Testing with Postman

1. Import sample deals (all succeed):
```json
[
  {
    "dealUniqueId": "TEST001",
    "fromCurrencyIsoCode": "USD",
    "toCurrencyIsoCode": "EUR",
    "dealTimestamp": "2024-01-15T10:30:00Z",
    "dealAmount": 1000.00
  }
]
```
Expected: `201 Created`

2. Try importing duplicate (all fail):
```json
[
  {
    "dealUniqueId": "TEST001",
    "fromCurrencyIsoCode": "USD",
    "toCurrencyIsoCode": "EUR",
    "dealTimestamp": "2024-01-15T10:30:00Z",
    "dealAmount": 1000.00
  }
]
```
Expected: `400 Bad Request`

3. Test validation errors:
```json
[
  {
    "dealUniqueId": "TEST002",
    "fromCurrencyIsoCode": "ZZZ",
    "toCurrencyIsoCode": "EUR",
    "dealTimestamp": "2024-01-15T10:30:00Z",
    "dealAmount": 1000.00
  }
]
```
Expected: `400 Bad Request` with validation details

## Deployment

### Docker Deployment (Production)

1. **Build and start services:**
```bash
docker-compose up --build -d
```

2. **Check health:**
```bash
curl http://localhost:8080/actuator/health
```

3. **View logs:**
```bash
docker-compose logs -f fx-deals-app
```

4. **Scale application (if needed):**
```bash
docker-compose up -d --scale fx-deals-app=3
```

### Common Docker Commands (Windows Compatible)

All commands below work directly on Windows without requiring `make`:

```bash
# Start all services (PostgreSQL + Application)
docker-compose up -d

# Build and start with fresh images
docker-compose up --build -d

# Stop all services
docker-compose down

# Stop and remove volumes (clean database)
docker-compose down -v

# View application logs
docker-compose logs -f fx-deals-app

# View all logs
docker-compose logs -f

# View PostgreSQL logs
docker-compose logs -f postgres

# Check running containers
docker-compose ps

# Open shell in application container
docker-compose exec fx-deals-app sh

# Open PostgreSQL shell
docker-compose exec postgres psql -U postgres -d fxdeals

# Start only PostgreSQL (for local development)
docker-compose up -d postgres

# Restart services
docker-compose restart

# View resource usage
docker stats
```

### Environment Variables

| Variable | Description | Default | Example |
|----------|-------------|---------|---------|
| `DB_HOST` | Database host | postgres | rds-endpoint.amazonaws.com |
| `DB_PORT` | Database port | 5432 | 5432 |
| `DB_NAME` | Database name | fxdeals | fxdeals |
| `DB_USER` | Database username | postgres | admin |
| `DB_PASSWORD` | Database password | postgres | secure_password |
| `SPRING_PROFILES_ACTIVE` | Active profile | prod | prod, dev, test |
| `SERVER_PORT` | Application port | 8080 | 8080 |

### Production Checklist

- [ ] Use HTTPS/TLS for all connections
- [ ] Enable database SSL connections
- [ ] Use secrets management (AWS Secrets Manager, Vault)
- [ ] Implement API authentication (OAuth 2.0, JWT)
- [ ] Enable rate limiting
- [ ] Use non-root users in containers
- [ ] Scan images for vulnerabilities
- [ ] Enable audit logging
- [ ] Set up monitoring and alerting
- [ ] Configure backup and disaster recovery

### Makefile Commands (Optional - Requires Make Installation)

The project includes a Makefile with convenient shortcuts. **Note**: This requires `make` to be installed on your system.

**Common Commands:**
```bash
make help              # Show all available commands
make run               # Build and start application (docker-compose up --build -d)
make stop              # Stop application (docker-compose down)
make restart           # Restart application
make logs              # View application logs
make clean             # Stop and remove volumes
make test              # Run Maven tests locally
make import-sample     # Import sample deals data
make view-deals        # View all deals via API
make health            # Check application health
make ps                # Show running containers
```

**Installing Make on Windows:**
- **Git Bash**: If you have Git for Windows, make commands work in Git Bash
- **Chocolatey**: `choco install make`
- **WSL**: Install Windows Subsystem for Linux and run make commands there

If you don't want to install make, simply use the docker-compose commands shown in the "Common Docker Commands" section above.

## Configuration

### Application Properties

Key configurations in `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: fx-deals-warehouse
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:fxdeals}
    username: ${DB_USER:postgres}
    password: ${DB_PASSWORD:postgres}
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect

logging:
  level:
    com.bloomberg.fxdeals: INFO
    org.hibernate.SQL: DEBUG
```

### Docker Compose Configuration

The `docker-compose.yml` includes:
- PostgreSQL database with health checks
- Application with automatic database initialization
- Volume persistence for database data
- Network configuration for service communication
- Health check configuration

## Troubleshooting

### Common Issues

**1. Port 8080 already in use**
```bash
# Find process using port 8080
netstat -tuln | grep 8080

# Change port in docker-compose.yml
ports:
  - "8081:8080"
```

**2. Database connection failed**
```bash
# Check if PostgreSQL is running
docker-compose ps postgres

# Check PostgreSQL logs
docker-compose logs postgres

# Test database connection
docker exec -it fx-deals-postgres psql -U postgres -d fxdeals
```

**3. Application won't start**
```bash
# Check application logs
docker-compose logs fx-deals-app

# Rebuild and restart
docker-compose down
docker-compose up --build -d
```

**4. Tests failing**
```bash
# Clean and rebuild
mvn clean install

# Run tests with verbose output
mvn test -X
```

**5. Out of memory**
```bash
# Increase heap size in docker-compose.yml
environment:
  - JAVA_OPTS=-Xmx2g -Xms512m
```

### Debug Mode

```bash
# Enable debug logging
docker-compose -f docker-compose.yml up -d

# Or edit application.yml
logging:
  level:
    com.bloomberg.fxdeals: DEBUG
    org.springframework: DEBUG
```

### Viewing Logs

```bash
# Application logs
docker-compose logs -f fx-deals-app

# Database logs
docker-compose logs -f postgres

# Last 100 lines
docker-compose logs --tail=100 fx-deals-app
```

## Project Structure

```
fx-deals-warehouse/
├── src/
│   ├── main/
│   │   ├── java/com/bloomberg/fxdeals/
│   │   │   ├── FxDealsApplication.java
│   │   │   ├── controller/
│   │   │   │   └── FxDealController.java          # REST endpoints
│   │   │   ├── service/
│   │   │   │   └── FxDealService.java             # Business logic
│   │   │   ├── repository/
│   │   │   │   └── FxDealRepository.java          # Data access
│   │   │   ├── model/
│   │   │   │   ├── FxDeal.java                    # Entity
│   │   │   │   ├── FxDealRequest.java             # DTO
│   │   │   │   └── ImportResponse.java            # Response DTO
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.java    # Error handling
│   │   │   └── validation/
│   │   │       ├── CurrencyValidator.java         # Custom validator
│   │   │       └── ValidCurrency.java             # Annotation
│   │   └── resources/
│   │       ├── application.yml                     # Configuration
│   │       └── logback-spring.xml                  # Logging config
│   └── test/
│       └── java/com/bloomberg/fxdeals/
│           ├── controller/
│           │   └── FxDealControllerTest.java
│           ├── service/
│           │   └── FxDealServiceTest.java
│           ├── repository/
│           │   └── FxDealRepositoryTest.java
│           └── validation/
│               └── CurrencyValidatorTest.java
├── docker/
│   └── init.sql                                    # Database initialization
├── sample-data/
│   └── sample-deals.json                           # Sample test data
├── .vscode/
│   ├── launch.json                                 # VSCode debug config
│   └── settings.json                               # VSCode settings
├── docker-compose.yml                              # Docker Compose config
├── Dockerfile                                      # Application container
├── pom.xml                                         # Maven configuration
└── README.md                                       # This file
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Write tests for your changes
4. Ensure all tests pass (`mvn test`)
5. Commit your changes (`git commit -m 'Add amazing feature'`)
6. Push to the branch (`git push origin feature/amazing-feature`)
7. Open a Pull Request

### Code Standards

- Follow Java naming conventions
- Write unit tests for all new functionality
- Maintain test coverage above 80%
- Use meaningful commit messages
- Update documentation for API changes

## Architecture

```
┌─────────────┐
│   Client    │
│  (Postman,  │
│   Browser)  │
└──────┬──────┘
       │ HTTP POST/GET
       ▼
┌──────────────────────────────────┐
│     FxDealController             │
│  (REST API Layer)                │
│  - Endpoint mapping              │
│  - HTTP status code handling     │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│     FxDealService                │
│  (Business Logic)                │
│  - Validation                    │
│  - Duplicate check               │
│  - Transaction management        │
│  - Error handling                │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│     FxDealRepository             │
│  (Data Access Layer)             │
│  - JPA operations                │
│  - Query methods                 │
└──────┬───────────────────────────┘
       │
       ▼
┌──────────────────────────────────┐
│     PostgreSQL Database          │
│  - Deal storage                  │
│  - Indexes for performance       │
│  - Constraints for data integrity│
└──────────────────────────────────┘
```

## License

This project is licensed under the MIT License. See LICENSE file for details.

## Contact

For questions, issues, or contributions:
- **Issues:** [GitHub Issues](https://github.com/yourusername/fx-deals-warehouse/issues)
- **Pull Requests:** [GitHub Pull Requests](https://github.com/yourusername/fx-deals-warehouse/pulls)

---

**Built with ❤️ for Bloomberg's FX Data Warehouse**

**Version:** 1.0.0
**Last Updated:** 2025-01-27
