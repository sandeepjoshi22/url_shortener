# URL Shortener Service

A scalable URL shortener service built with Spring Boot and PostgreSQL.

## Features

- Create short URLs with unique 6-character codes
- Redirect short URLs to original URLs (HTTP 302)
- Track click counts for each URL
- Horizontally scalable with load balancing

## Tech Stack

- Java 17
- Spring Boot 3.x
- Spring Data JPA
- PostgreSQL
- Docker & Docker Compose
- Nginx (load balancer)

## Architecture Stages

### Stage 1: Single Server
- Single Spring Boot instance
- PostgreSQL database

### Stage 2: Stateless Service
- Multiple Spring Boot instances
- Nginx load balancer
- Shared PostgreSQL database

## Quick Start

```bash
# Start with 3 app instances
docker-compose up -d --build --scale app=3
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/shorten | Create short URL |
| GET | /{shortCode} | Redirect to original URL |
| GET | /api/{shortCode}/stats | Get click count |

## Usage Examples

```bash
# Create short URL
curl -X POST http://localhost/api/shorten \
  -H "Content-Type: application/json" \
  -d '{"url":"https://google.com"}'

# Response
{"shortUrl":"http://localhost:8080/abc123"}

# Redirect
curl -I http://localhost/abc123
# HTTP/1.1 302
# Location: https://google.com

# Get click count
curl http://localhost/api/abc123/stats
# 1
```

## Scaling

```bash
# Scale to 5 instances
docker-compose up -d --scale app=5

# Stop services
docker-compose down
```

## Project Structure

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
│   ├── ShortenRequest.java
│   └── ShortenResponse.java
```