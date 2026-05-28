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
 * Feign client for communicating with Owner Service.
 * Includes circuit breaker pattern for resilience.
 *
 * @author PetClinic Team
 */
@FeignClient(name = "owner-service", url = "${owner-service.url:http://localhost:8081}")
public interface OwnerServiceClient {

	/**
	 * Validates if an owner exists by ID.
	 * 
	 * @param ownerId the owner ID to validate
	 * @return true if owner exists, false otherwise
	 */
	@GetMapping("/owners/{ownerId}/exists")
	@CircuitBreaker(name = "owner-service", fallbackMethod = "ownerExistsFallback")
	boolean ownerExists(@PathVariable("ownerId") Integer ownerId);

	/**
	 * Fallback method for owner existence check.
	 * 
	 * @param ownerId the owner ID
	 * @param ex the exception that triggered the fallback
	 * @return false as a safe default
	 */
	default boolean ownerExistsFallback(Integer ownerId, Exception ex) {
		// Log the error and return false as a safe default
		System.err.println("Owner service unavailable for owner ID: " + ownerId + ". Error: " + ex.getMessage());
		return false;
	}

}