# API Gateway for Pet Clinic Microservices

This API Gateway provides a centralized entry point for Pet Clinic microservices, handling routing, authentication, rate limiting, and cross-cutting concerns.

## Features

- **Service Routing**: Routes requests to appropriate microservices (owners, vets, visits)
- **Authentication & Authorization**: Global authentication filter with JWT support
- **Rate Limiting**: Redis-based rate limiting to prevent abuse
- **Circuit Breaker**: Resilience4j circuit breaker pattern for fault tolerance
- **Request/Response Logging**: Comprehensive logging of all requests and responses
- **Health Checks**: Actuator endpoints for monitoring and health checks
- **Metrics Collection**: Prometheus metrics for monitoring and alerting

## Architecture

The gateway is built using:
- **Spring Cloud Gateway**: Reactive gateway for routing and filtering
- **Spring Security**: Authentication and authorization
- **Resilience4j**: Circuit breaker and retry patterns
- **Redis**: Rate limiting and caching
- **Micrometer**: Metrics collection and monitoring

## Configuration

### Routes

The gateway is configured to route requests to the following services:

- `/api/owners/**` → Owners Service (port 8081)
- `/api/vets/**` → Vets Service (port 8082)
- `/api/visits/**` → Visits Service (port 8083)

### Circuit Breaker

Each route is protected by a circuit breaker with the following configuration:
- Sliding window size: 10 requests
- Failure rate threshold: 50%
- Wait duration in open state: 5 seconds
- Minimum number of calls: 5

### Rate Limiting

Rate limiting is configured per route:
- Replenish rate: 10 requests per second
- Burst capacity: 20 requests
- Requested tokens: 1 per request

## Running the Gateway

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- Redis server (for rate limiting)

### Local Development

1. Start Redis server:
   ```bash
   docker run -d -p 6379:6379 redis:alpine
   ```

2. Run the gateway:
   ```bash
   ./mvnw spring-boot:run
   ```

3. The gateway will be available at `http://localhost:8080`

### Docker

Build and run using Docker:

```bash
docker build -t petclinic/api-gateway .
docker run -p 8080:8080 petclinic/api-gateway
```

### Kubernetes

Deploy to Kubernetes:

```bash
kubectl apply -f k8s/api-gateway.yml
```

## Endpoints

### Health Checks

- `GET /actuator/health` - Overall health status
- `GET /actuator/health/liveness` - Liveness probe
- `GET /actuator/health/readiness` - Readiness probe

### Monitoring

- `GET /actuator/info` - Application information
- `GET /actuator/metrics` - Available metrics
- `GET /actuator/prometheus` - Prometheus metrics

### Fallback Endpoints

When services are unavailable, the gateway provides fallback responses:

- `GET /fallback/owners` - Owners service fallback
- `GET /fallback/vets` - Vets service fallback
- `GET /fallback/visits` - Visits service fallback

## Authentication

The gateway requires authentication for all requests except:
- Actuator endpoints (`/actuator/**`)
- Fallback endpoints (`/fallback/**`)

Include the `Authorization` header with a Bearer token:

```
Authorization: Bearer <your-jwt-token>
```

## Configuration Properties

Key configuration properties:

```yaml
server:
  port: 8080

spring:
  application:
    name: api-gateway
  redis:
    host: localhost
    port: 6379

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,circuitbreakers

resilience4j:
  circuitbreaker:
    instances:
      owners-circuit-breaker:
        slidingWindowSize: 10
        failureRateThreshold: 50
```

## Testing

Run the test suite:

```bash
./mvnw test
```

The test suite includes:
- Unit tests for filters and configuration
- Integration tests for endpoints
- Health check validation

## Monitoring and Observability

The gateway provides comprehensive monitoring capabilities:

1. **Health Checks**: Monitor service health and dependencies
2. **Metrics**: Prometheus metrics for request rates, response times, and errors
3. **Circuit Breaker Status**: Monitor circuit breaker states
4. **Request Logging**: Detailed logging of all requests and responses

## Security Considerations

- All routes require authentication by default
- CSRF protection is disabled for API usage
- Security headers are automatically added to responses
- Rate limiting prevents abuse and DoS attacks

## Troubleshooting

### Common Issues

1. **Redis Connection Failed**: Ensure Redis is running and accessible
2. **Circuit Breaker Open**: Check downstream service health
3. **Rate Limit Exceeded**: Reduce request rate or increase limits
4. **Authentication Failed**: Verify JWT token validity

### Logs

Enable debug logging for troubleshooting:

```yaml
logging:
  level:
    org.springframework.cloud.gateway: DEBUG
    com.petclinic.gateway: DEBUG
```