/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.petclinic.pet.client;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import com.petclinic.pet.PetServiceApplication;

/**
 * Test class for Circuit Breaker functionality.
 *
 * @author PetClinic Team
 */
@SpringBootTest(classes = PetServiceApplication.class)
@TestPropertySource(properties = {
    "owner-service.url=http://localhost:9999",
    "vet-service.url=http://localhost:9998"
})
class CircuitBreakerTest {

    @Test
    void testOwnerServiceClientFallback() {
        // Given
        OwnerServiceClient client = new OwnerServiceClient() {
            @Override
            public boolean ownerExists(Integer ownerId) {
                // This won't be called in the test, we're testing the fallback directly
                return false;
            }
        };
        
        // When - simulate service failure
        boolean result = client.ownerExistsFallback(1, new RuntimeException("Service unavailable"));
        
        // Then
        assertThat(result).isFalse();
    }

    @Test
    void testVetServiceClientFallback() {
        // Given
        VetServiceClient client = new VetServiceClient() {
            @Override
            public boolean vetExists(Integer vetId) {
                // This won't be called in the test, we're testing the fallback directly
                return false;
            }
        };
        
        // When - simulate service failure
        boolean result = client.vetExistsFallback(1, new RuntimeException("Service unavailable"));
        
        // Then
        assertThat(result).isFalse();
    }
}