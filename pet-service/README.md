# Pet Service

Pet and Visit microservice for PetClinic application with cross-service communication capabilities.

## Features

- **Pet Management**: CRUD operations for pets with owner validation
- **Visit Management**: CRUD operations for visits with vet validation  
- **Cross-Service Communication**: Validates owner and vet existence via Feign clients
- **Circuit Breaker Pattern**: Resilience4j for fault tolerance
- **Database Schema**: Dedicated pet database with foreign key references
- **REST API**: RESTful endpoints for pet and visit operations

## Architecture

### Domain Entities
- `Pet`: Pet entity with owner reference for cross-service validation
- `Visit`: Visit entity with vet reference for cross-service validation
- `PetType`: Pet type lookup entity

### Service Communication
- `OwnerServiceClient`: Feign client for owner validation with circuit breaker
- `VetServiceClient`: Feign client for vet validation with circuit breaker

### Database Schema
- Dedicated pet database with foreign key references
- Indexes for performance optimization
- Support for H2, MySQL, and PostgreSQL

## API Endpoints

### Pets
- `GET /pets` - Get all pets (optional ownerId filter)
- `GET /pets/{id}` - Get pet by ID
- `POST /pets` - Create new pet (validates owner exists)
- `PUT /pets/{id}` - Update pet (validates owner exists)
- `DELETE /pets/{id}` - Delete pet

### Visits
- `GET /visits` - Get all visits (optional vetId filter)
- `GET /visits/{id}` - Get visit by ID
- `POST /visits` - Create new visit (validates vet exists)
- `PUT /visits/{id}` - Update visit (validates vet exists)
- `DELETE /visits/{id}` - Delete visit

## Configuration

### Service URLs
```yaml
owner-service:
  url: http://localhost:8081

vet-service:
  url: http://localhost:8082
```

### Circuit Breaker
```yaml
resilience4j:
  circuitbreaker:
    instances:
      owner-service:
        sliding-window-size: 10
        failure-rate-threshold: 50
      vet-service:
        sliding-window-size: 10
        failure-rate-threshold: 50
```

## Running the Service

### Local Development
```bash
mvn spring-boot:run
```

### Docker
```bash
docker build -t pet-service .
docker run -p 8083:8083 pet-service
```

### Kubernetes
```bash
kubectl apply -f k8s/pet-service.yml
```

## Testing

Run all tests:
```bash
mvn test
```

Run specific test:
```bash
mvn test -Dtest=PetServiceTest
```

## Health Checks

- Health endpoint: `GET /actuator/health`
- Circuit breaker status: `GET /actuator/circuitbreakers`

## Dependencies

- Spring Boot 3.3.6
- Spring Cloud 2023.0.3
- Spring Data JPA
- Resilience4j Circuit Breaker
- OpenFeign for service communication
- H2/MySQL/PostgreSQL database support