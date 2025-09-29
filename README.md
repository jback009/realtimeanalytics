# Real-Time Analytics Platform

A production-ready real-time analytics platform built with microservices architecture, processing events through Kafka Streams with live dashboard visualization.

## Features

- Real-time Event Processing: Kafka Streams with 1-minute window aggregations
- Microservices Architecture: 3 independent Spring Boot services
- Production Resilience: Dead Letter Queues, retry mechanisms, rate limiting
- Comprehensive Validation: Input sanitization, field validation, business logic checks
- Live Dashboard: Real-time visualizations with Chart.js
- Containerized: Full Docker deployment with health checks

## Architecture Overview

The platform consists of four main services:

- Event Producer (Port 8080): REST API for event ingestion with validation & rate limiting
- Event Processor (Port 8081): Kafka Streams for real-time aggregations & database storage
- Dashboard API (Port 8082): REST API for metrics and aggregated data
- Frontend (Port 3000): Real-time dashboard with Chart.js visualizations

Data Flow: HTTP Events -> Kafka -> Stream Processing -> PostgreSQL -> Dashboard

## Technology Stack

- Backend: Java 17, Spring Boot 3.5.6, Spring Kafka, Spring Data JPA
- Stream Processing: Kafka Streams, Real-time aggregations
- Database: PostgreSQL with JPA/Hibernate
- Frontend: HTML5/CSS3/JavaScript, Chart.js, Nginx
- Infrastructure: Docker, Docker Compose, Apache Kafka
- Testing: JUnit 5, Mockito, Spring Boot Test

## Quick Start

Prerequisites: Docker & Docker Compose

Running the Application:

git clone <your-repo-url>
cd real-time-analytics
docker-compose up --build


Access Services:
- Dashboard: http://localhost:3000
- Event Producer API: http://localhost:8080
- Dashboard API: http://localhost:8082

Testing the Pipeline:
# Send test event
curl -X POST http://localhost:8080/api/event \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "test-user",
    "pageUrl": "/home",
    "eventType": "page_view",
    "timestamp": "2024-01-15T10:30:00"
  }'

# Check rate limiting
for i in {1..110}; do
  curl -X POST http://localhost:8080/api/event \
    -H "Content-Type: application/json" \
    -d "{\"userId\":\"test-user\",\"pageUrl\":\"/test-$i\",\"eventType\":\"page_view\",\"timestamp\":\"2024-01-15T10:30:00\"}"
done


## API Endpoints

Event Producer (:8080):
- POST /api/event - Submit analytics event
  - Rate limited: 100 requests/minute per user
  - Validation: userId, pageUrl, eventType, timestamp

Dashboard API (:8082):
- GET /api/metrics/page-views - Get page view aggregations
- GET /api/metrics/recent-events - Get recent raw events

## Testing

# Run unit tests
cd event-producer && ./gradlew test

# Test coverage includes:
# - Input validation edge cases
# - API success/failure scenarios
# - Business logic validation

## Development

# Start specific service
docker-compose up --build event-producer

# View logs
docker-compose logs -f event-processor

# Run specific tests
cd event-producer && ./gradlew test --tests "*EventControllerTest*"

## Production Features

- Rate Limiting: Prevents API abuse with user-based limits
- Input Validation: Comprehensive field validation pre-processing
- Error Resilience: DLQ + exponential backoff retry mechanisms
- Health Monitoring: Spring Boot Actuator endpoints
- Container Health Checks: Docker-level service monitoring
