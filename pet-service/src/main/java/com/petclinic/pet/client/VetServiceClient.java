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

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

/**
 * Feign client for communicating with Vet Service.
 * Includes circuit breaker pattern for resilience.
 *
 * @author PetClinic Team
 */
@FeignClient(name = "vet-service", url = "${vet-service.url:http://localhost:8082}")
public interface VetServiceClient {

	/**
	 * Validates if a vet exists by ID.
	 * 
	 * @param vetId the vet ID to validate
	 * @return true if vet exists, false otherwise
	 */
	@GetMapping("/vets/{vetId}/exists")
	@CircuitBreaker(name = "vet-service", fallbackMethod = "vetExistsFallback")
	boolean vetExists(@PathVariable("vetId") Integer vetId);

	/**
	 * Fallback method for vet existence check.
	 * 
	 * @param vetId the vet ID
	 * @param ex the exception that triggered the fallback
	 * @return false as a safe default
	 */
	default boolean vetExistsFallback(Integer vetId, Exception ex) {
		// Log the error and return false as a safe default
		System.err.println("Vet service unavailable for vet ID: " + vetId + ". Error: " + ex.getMessage());
		return false;
	}

}