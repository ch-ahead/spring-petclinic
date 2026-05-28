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
package com.petclinic.pet.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.annotation.Annotation;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;

import com.petclinic.pet.PetServiceApplication;
import com.petclinic.pet.client.OwnerServiceClient;
import com.petclinic.pet.client.VetServiceClient;
import com.petclinic.pet.domain.Pet;
import com.petclinic.pet.domain.Visit;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Test class to verify microservice structure and annotations.
 *
 * @author PetClinic Team
 */
@SpringBootTest(classes = PetServiceApplication.class)
class MicroserviceStructureTest {

    @Test
    void testPetServiceApplicationHasFeignClientsEnabled() {
        // Verify that the main application class has @EnableFeignClients annotation
        Annotation[] annotations = PetServiceApplication.class.getAnnotations();
        boolean hasFeignClientsEnabled = false;
        
        for (Annotation annotation : annotations) {
            if (annotation instanceof EnableFeignClients) {
                hasFeignClientsEnabled = true;
                break;
            }
        }
        
        assertThat(hasFeignClientsEnabled).isTrue();
    }

    @Test
    void testOwnerServiceClientHasFeignClientAnnotation() {
        // Verify that OwnerServiceClient has @FeignClient annotation
        FeignClient annotation = OwnerServiceClient.class.getAnnotation(FeignClient.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.name()).isEqualTo("owner-service");
    }

    @Test
    void testVetServiceClientHasFeignClientAnnotation() {
        // Verify that VetServiceClient has @FeignClient annotation
        FeignClient annotation = VetServiceClient.class.getAnnotation(FeignClient.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.name()).isEqualTo("vet-service");
    }

    @Test
    void testOwnerServiceClientHasCircuitBreakerAnnotation() throws NoSuchMethodException {
        // Verify that ownerExists method has @CircuitBreaker annotation
        CircuitBreaker annotation = OwnerServiceClient.class
            .getMethod("ownerExists", Integer.class)
            .getAnnotation(CircuitBreaker.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.name()).isEqualTo("owner-service");
        assertThat(annotation.fallbackMethod()).isEqualTo("ownerExistsFallback");
    }

    @Test
    void testVetServiceClientHasCircuitBreakerAnnotation() throws NoSuchMethodException {
        // Verify that vetExists method has @CircuitBreaker annotation
        CircuitBreaker annotation = VetServiceClient.class
            .getMethod("vetExists", Integer.class)
            .getAnnotation(CircuitBreaker.class);
        assertThat(annotation).isNotNull();
        assertThat(annotation.name()).isEqualTo("vet-service");
        assertThat(annotation.fallbackMethod()).isEqualTo("vetExistsFallback");
    }

    @Test
    void testPetEntityHasJPAAnnotations() {
        // Verify that Pet entity has proper JPA annotations
        Entity entityAnnotation = Pet.class.getAnnotation(Entity.class);
        Table tableAnnotation = Pet.class.getAnnotation(Table.class);
        
        assertThat(entityAnnotation).isNotNull();
        assertThat(tableAnnotation).isNotNull();
        assertThat(tableAnnotation.name()).isEqualTo("pets");
    }

    @Test
    void testVisitEntityHasJPAAnnotations() {
        // Verify that Visit entity has proper JPA annotations
        Entity entityAnnotation = Visit.class.getAnnotation(Entity.class);
        Table tableAnnotation = Visit.class.getAnnotation(Table.class);
        
        assertThat(entityAnnotation).isNotNull();
        assertThat(tableAnnotation).isNotNull();
        assertThat(tableAnnotation.name()).isEqualTo("visits");
    }
}