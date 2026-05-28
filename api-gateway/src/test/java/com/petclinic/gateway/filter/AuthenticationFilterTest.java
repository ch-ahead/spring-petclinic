package com.petclinic.gateway.filter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.cloud.gateway.routes[0].id=test",
    "spring.cloud.gateway.routes[0].uri=http://localhost:8081",
    "spring.cloud.gateway.routes[0].predicates[0]=Path=/test/**",
    "spring.redis.host=localhost",
    "spring.redis.port=6379"
})
class AuthenticationFilterTest {

    @Autowired
    private AuthenticationFilter authenticationFilter;

    @Test
    void shouldHaveAuthenticationFilter() {
        assertThat(authenticationFilter).isNotNull();
    }
}