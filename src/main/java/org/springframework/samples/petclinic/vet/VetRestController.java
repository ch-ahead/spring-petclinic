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
package org.springframework.samples.petclinic.vet;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for managing veterinarians.
 *
 * @author Wick Dynex
 */
@RestController
@RequestMapping("/api/v1/vets")
@Tag(name = "Veterinarian", description = "Veterinarian management APIs")
public class VetRestController {

	private final VetRepository vetRepository;

	public VetRestController(VetRepository vetRepository) {
		this.vetRepository = vetRepository;
	}

	@GetMapping(produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
	@Operation(summary = "Get all veterinarians",
			description = "Retrieve a paginated list of all veterinarians with their specialties")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Successfully retrieved veterinarians") })
	public ResponseEntity<Page<Vet>> getAllVets(Pageable pageable) {
		Page<Vet> vets = vetRepository.findAll(pageable);
		return ResponseEntity.ok(vets);
	}

}