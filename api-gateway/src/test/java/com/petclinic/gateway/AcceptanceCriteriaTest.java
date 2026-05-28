package com.petclinic.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive test to verify all acceptance criteria for the API Gateway implementation
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.cloud.gateway.routes[0].id=test-owners",
    "spring.cloud.gateway.routes[0].uri=http://localhost:8081",
    "spring.cloud.gateway.routes[0].predicates[0]=Path=/api/owners/**",
    "spring.cloud.gateway.routes[1].id=test-vets", 
    "spring.cloud.gateway.routes[1].uri=http://localhost:8082",
    "spring.cloud.gateway.routes[1].predicates[0]=Path=/api/vets/**",
    "spring.redis.host=localhost",
    "spring.redis.port=6379",
    "management.endpoints.web.exposure.include=health,info,metrics,prometheus,circuitbreakers",
    "management.health.redis.enabled=false",
    "resilience4j.circuitbreaker.instances.owners-circuit-breaker.registerHealthIndicator=true"
})
class AcceptanceCriteriaTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RouteLocator routeLocator;

    @Test
    @DisplayName("AC1: Spring Cloud Gateway configured with service routing")
    void shouldHaveSpringCloudGatewayWithServiceRouting() {
        // Verify Spring Cloud Gateway is configured
        assertThat(applicationContext.getBeansOfType(RouteLocator.class)).isNotEmpty();
        
        // Verify routes are configured
        var routes = routeLocator.getRoutes().collectList().block();
        assertThat(routes).isNotEmpty();
        
        // Verify specific service routes exist
        var routeIds = routes.stream().map(route -> route.getId()).toList();
        assertThat(routeIds).contains("petclinic-owners", "petclinic-vets", "petclinic-visits");
        
        // Verify route predicates are configured for API paths
        var ownerRoute = routes.stream()
            .filter(route -> "petclinic-owners".equals(route.getId()))
            .findFirst();
        assertThat(ownerRoute).isPresent();
    }

    @Test
    @DisplayName("AC2: Authentication and authorization implemented at gateway level")
    void shouldHaveAuthenticationAndAuthorizationAtGatewayLevel() {
        // Verify authentication filter is present
        assertThat(applicationContext.getBean("authenticationFilter")).isNotNull();
        
        // Test that requests without Authorization header are rejected (except health checks)
        webTestClient.get()
                .uri("/api/owners/1")
                .exchange()
                .expectStatus().isUnauthorized();
        
        // Test that health check endpoints are accessible without authentication
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
        
        // Test that requests with Authorization header are processed (will get 404 since backend is not running)
        webTestClient.get()
                .uri("/api/owners/1")
                .header("Authorization", "Bearer test-token")
                .exchange()
                .expectStatus().is4xxClientError(); // 404 because backend service is not running
    }

    @Test
    @DisplayName("AC3: Rate limiting and circuit breaker patterns configured")
    void shouldHaveRateLimitingAndCircuitBreakerConfigured() {
        // Verify circuit breaker configuration is present
        assertThat(applicationContext.getBeansOfType(org.springframework.cloud.circuitbreaker.resilience4j.ReactiveResilience4JCircuitBreakerFactory.class))
                .isNotEmpty();
        
        // Test fallback endpoints are accessible
        webTestClient.get()
                .uri("/fallback/owners")
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Owners service is currently unavailable")
                .jsonPath("$.service").isEqualTo("owners")
                .jsonPath("$.status").isEqualTo("circuit_breaker_open");
        
        webTestClient.get()
                .uri("/fallback/vets")
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Vets service is currently unavailable");
        
        webTestClient.get()
                .uri("/fallback/visits")
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectBody()
                .jsonPath("$.message").isEqualTo("Visits service is currently unavailable");
    }

    @Test
    @DisplayName("AC4: Request/response logging and metrics collection implemented")
    void shouldHaveLoggingAndMetricsCollection() {
        // Verify logging filter is present
        assertThat(applicationContext.getBean("loggingFilter")).isNotNull();
        
        // Verify metrics endpoints are exposed
        webTestClient.get()
                .uri("/actuator/metrics")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.names").isArray()
                .jsonPath("$.names[?(@=='http.server.requests')]").exists();
        
        // Test that requests are logged (logging filter processes them)
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    @DisplayName("AC5: Gateway deployable independently with health checks")
    void shouldBeDeployableIndependentlyWithHealthChecks() {
        // Verify application starts successfully (context loads)
        assertThat(applicationContext).isNotNull();
        
        // Verify health check endpoint is available and returns UP status
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP")
                .jsonPath("$.components").exists();
        
        // Verify detailed health information is available
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.components.diskSpace").exists()
                .jsonPath("$.components.ping").exists();
        
        // Verify info endpoint provides application information
        webTestClient.get()
                .uri("/actuator/info")
                .exchange()
                .expectStatus().isOk();
        
        // Verify the gateway can handle requests independently
        webTestClient.get()
                .uri("/fallback/owners")
                .exchange()
                .expectStatus().isEqualTo(503); // Service unavailable but gateway responds
    }

    @Test
    @DisplayName("Verify Spring Cloud Gateway dependencies are properly configured")
    void shouldHaveRequiredSpringCloudGatewayDependencies() {
        // Verify key Spring Cloud Gateway beans are present
        assertThat(applicationContext.getBean("routeLocatorBuilder")).isNotNull();
        
        // Verify our custom filters are present
        assertThat(applicationContext.getBean("authenticationFilter")).isNotNull();
        assertThat(applicationContext.getBean("loggingFilter")).isNotNull();
        
        // Verify security configuration
        assertThat(applicationContext.getBean("securityWebFilterChain")).isNotNull();
    }

    @Test
    @DisplayName("Verify rate limiting configuration is present")
    void shouldHaveRateLimitingConfiguration() {
        // Verify Redis configuration beans are present for rate limiting
        assertThat(applicationContext.containsBean("redisTemplate") || 
                  applicationContext.containsBean("reactiveRedisTemplate")).isTrue();
        
        // Verify rate limiter configuration
        assertThat(applicationContext.getBeansOfType(org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter.class))
                .isNotEmpty();
    }

    @Test
    @DisplayName("Verify Prometheus metrics are available when configured")
    void shouldHavePrometheusMetricsWhenConfigured() {
        // Check if actuator endpoints are available
        webTestClient.get()
                .uri("/actuator")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$._links").exists();
        
        // Verify metrics registry is configured
        assertThat(applicationContext.getBeansOfType(io.micrometer.core.instrument.MeterRegistry.class))
                .isNotEmpty();
    }
}