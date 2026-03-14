# Stage 1: Single Server Architecture Plan

## Context
Build the foundation of a TinyURL-like URL shortener system. This is a greenfield project - no existing code. Stage 1 establishes the basic Spring Boot application with PostgreSQL, implementing core URL shortening functionality.

## Architecture
```
Client → Spring Boot App → PostgreSQL
```

## Features to Implement

### 1. Create Short URL
- **Endpoint**: `POST /api/shorten`
- **Request Body**: `{ "url": "https://google.com" }`
- **Response**: `{ "shortUrl": "short.ly/abc123" }`
- Generate unique short code (6 alphanumeric characters)
- Store mapping in PostgreSQL

### 2. Redirect Short URL
- **Endpoint**: `GET /{shortCode}`
- Lookup original URL from database
- Increment click count
- Redirect to original URL (HTTP 302)

### 3. Track Click Count
- Store click_count in database
- Increment on each redirect

## Database Schema

```sql
CREATE TABLE url_mapping (
    id BIGSERIAL PRIMARY KEY,
    short_code VARCHAR(10) UNIQUE NOT NULL,
    original_url TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    click_count BIGINT DEFAULT 0
);

CREATE INDEX idx_short_code ON url_mapping(short_code);
```

## Implementation Steps

### 1. Create Spring Boot Project Structure
- Use Maven or Gradle
- Add dependencies: Spring Web, Spring Data JPA, PostgreSQL Driver, Lombok

### 2. Create Entity
- `UrlMapping.java` - JPA entity mapped to url_mapping table

### 3. Create Repository
- `UrlMappingRepository.java` - Spring Data JPA repository

### 4. Create Service
- `UrlService.java` - Business logic for:
  - Generating unique short codes
  - Saving URL mappings
  - Retrieving by short code and incrementing click count

### 5. Create Controller
- `UrlController.java` - REST endpoints:
  - POST /api/shorten
  - GET /{shortCode}

### 6. Configuration
- application.yml with PostgreSQL connection settings

### 7. Docker Compose
- docker-compose.yml with:
  - PostgreSQL service
  - Spring Boot application service

## Key Files to Create

```
src/main/java/com/urlshortener/
├── UrlShortenerApplication.java
├── controller/
│   └── UrlController.java
├── service/
│   └── UrlService.java
├── repository/
│   └── UrlMappingRepository.java
├── entity/
│   └── UrlMapping.java
├── dto/
│   └── ShortenRequest.java
│   └── ShortenResponse.java

src/main/resources/
└── application.yml

docker-compose.yml
pom.xml (or build.gradle)
```

## Short Code Generation
- Use alphanumeric characters (a-z, A-Z, 0-9)
- Generate 6-character codes
- Check for collisions in database

## Verification

1. Start services: `docker-compose up`
2. Create short URL:
   ```bash
   curl -X POST http://localhost:8080/api/shorten \
     -H "Content-Type: application/json" \
     -d '{"url":"https://google.com"}'
   ```
3. Test redirect:
   ```bash
   curl -I http://localhost:8080/{shortCode}
   ```
4. Verify click count incremented in database

## Tech Stack
- Java 17+
- Spring Boot 3.x
- Spring Data JPA
- PostgreSQL
- Docker & Docker Compose

---

# Stage 2: Stateless Service (Load Balancing)

## Problem

If you deploy **multiple instances**, session state must not exist in memory. All instances must share the same database to maintain consistency.

## Architecture

```
           ┌──────────────┐
Client ───►│ Load Balancer│
           └──────┬───────┘
                  │
       ┌──────────┼──────────┐
       ▼          ▼          ▼
   App 1      App 2      App 3
       │          │          │
       └──────► Postgres ◄───┘
```

## Implementation

### 1. Update docker-compose.yml
- Changed app service to use `expose` instead of `ports` (internal port only)
- Added Nginx service for load balancing
- Supports scaling with `--scale app=N`

### 2. Create nginx.conf
- Configured Nginx as reverse proxy/load balancer
- Uses `least_conn` algorithm for distribution
- Forwards headers: Host, X-Real-IP, X-Forwarded-For, X-Forwarded-Proto

### Key Configuration

```nginx
upstream app_servers {
    least_conn;
    server app:8080;
}

server {
    listen 80;
    location / {
        proxy_pass http://app_servers;
    }
}
```

## Files Modified/Created

- `docker-compose.yml` - Added Nginx service, updated app service
- `nginx.conf` - Nginx load balancer configuration

## Verification

```bash
# Start with 3 app instances
docker-compose up -d --build --scale app=3

# Test via load balancer (port 80)
curl -X POST http://localhost/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://google.com"}'

# Test redirect
curl -I http://localhost/{shortCode}

# Scale up/down
docker-compose up -d --scale app=5
```

## Key Benefits
- **Horizontal Scalability**: Add more instances as needed
- **High Availability**: If one instance fails, others handle requests
- **Stateless**: All instances share the same PostgreSQL database
- **Load Distribution**: Nginx distributes traffic using least_conn algorithm