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
package org.springframework.samples.petclinic.owner;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST controller for managing owners.
 *
 * @author Wick Dynex
 */
@RestController
@RequestMapping("/api/v1/owners")
@Tag(name = "Owner", description = "Owner management APIs")
public class OwnerRestController {

	private final OwnerRepository ownerRepository;

	public OwnerRestController(OwnerRepository ownerRepository) {
		this.ownerRepository = ownerRepository;
	}

	@GetMapping
	@Operation(summary = "Get all owners", description = "Retrieve a paginated list of all owners")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Successfully retrieved owners") })
	public ResponseEntity<Page<Owner>> getAllOwners(Pageable pageable) {
		Page<Owner> owners = ownerRepository.findAll(pageable);
		return ResponseEntity.ok(owners);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get owner by ID", description = "Retrieve a specific owner by their ID")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Successfully retrieved owner"),
			@ApiResponse(responseCode = "404", description = "Owner not found") })
	public ResponseEntity<Owner> getOwnerById(
			@Parameter(description = "ID of the owner to retrieve") @PathVariable Integer id) {
		Optional<Owner> owner = ownerRepository.findById(id);
		return owner.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	@Operation(summary = "Create a new owner", description = "Create a new owner with the provided information")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Owner created successfully"),
			@ApiResponse(responseCode = "400", description = "Invalid input") })
	public ResponseEntity<Owner> createOwner(@Valid @RequestBody Owner owner) {
		Owner savedOwner = ownerRepository.save(owner);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedOwner);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update an owner", description = "Update an existing owner with the provided information")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Owner updated successfully"),
			@ApiResponse(responseCode = "404", description = "Owner not found"),
			@ApiResponse(responseCode = "400", description = "Invalid input") })
	public ResponseEntity<Owner> updateOwner(
			@Parameter(description = "ID of the owner to update") @PathVariable Integer id,
			@Valid @RequestBody Owner owner) {
		Optional<Owner> existingOwner = ownerRepository.findById(id);
		if (existingOwner.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		owner.setId(id);
		Owner updatedOwner = ownerRepository.save(owner);
		return ResponseEntity.ok(updatedOwner);
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete an owner", description = "Delete an owner by their ID")
	@ApiResponses(value = { @ApiResponse(responseCode = "204", description = "Owner deleted successfully"),
			@ApiResponse(responseCode = "404", description = "Owner not found") })
	public ResponseEntity<Void> deleteOwner(
			@Parameter(description = "ID of the owner to delete") @PathVariable Integer id) {
		ownerRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/search")
	@Operation(summary = "Search owners by last name",
			description = "Search for owners whose last name starts with the provided string")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Successfully retrieved owners") })
	public ResponseEntity<Page<Owner>> searchOwnersByLastName(
			@Parameter(description = "Last name to search for") @RequestParam String lastName, Pageable pageable) {
		Page<Owner> owners = ownerRepository.findByLastNameStartingWith(lastName, pageable);
		return ResponseEntity.ok(owners);
	}

}