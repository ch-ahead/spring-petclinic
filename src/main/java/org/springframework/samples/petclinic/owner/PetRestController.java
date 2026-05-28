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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing pets and visits.
 *
 * @author Wick Dynex
 */
@RestController
@RequestMapping("/api/v1/owners/{ownerId}/pets")
@Tag(name = "Pet", description = "Pet and visit management APIs")
public class PetRestController {

	private final OwnerRepository ownerRepository;

	public PetRestController(OwnerRepository ownerRepository) {
		this.ownerRepository = ownerRepository;
	}

	@GetMapping
	@Operation(summary = "Get all pets for an owner", description = "Retrieve all pets belonging to a specific owner")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Successfully retrieved pets"),
			@ApiResponse(responseCode = "404", description = "Owner not found") })
	public ResponseEntity<List<Pet>> getOwnerPets(
			@Parameter(description = "ID of the owner") @PathVariable Integer ownerId) {
		Optional<Owner> owner = ownerRepository.findById(ownerId);
		if (owner.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(owner.get().getPets());
	}

	@GetMapping("/{petId}")
	@Operation(summary = "Get a specific pet", description = "Retrieve a specific pet by owner ID and pet ID")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Successfully retrieved pet"),
			@ApiResponse(responseCode = "404", description = "Owner or pet not found") })
	public ResponseEntity<Pet> getOwnerPetById(
			@Parameter(description = "ID of the owner") @PathVariable Integer ownerId,
			@Parameter(description = "ID of the pet") @PathVariable Integer petId) {
		Optional<Owner> owner = ownerRepository.findById(ownerId);
		if (owner.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Pet pet = owner.get().getPet(petId);
		if (pet == null) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok(pet);
	}

	@PostMapping
	@Operation(summary = "Add a new pet to an owner", description = "Create a new pet for a specific owner")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Pet created successfully"),
			@ApiResponse(responseCode = "404", description = "Owner not found"),
			@ApiResponse(responseCode = "400", description = "Invalid input") })
	public ResponseEntity<Pet> addPetToOwner(@Parameter(description = "ID of the owner") @PathVariable Integer ownerId,
			@Valid @RequestBody Pet pet) {
		Optional<Owner> owner = ownerRepository.findById(ownerId);
		if (owner.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		owner.get().addPet(pet);
		Owner savedOwner = ownerRepository.save(owner.get());

		// Find the newly added pet
		Pet savedPet = savedOwner.getPet(pet.getName());
		return ResponseEntity.status(HttpStatus.CREATED).body(savedPet);
	}

	@PutMapping("/{petId}")
	@Operation(summary = "Update a pet", description = "Update an existing pet")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Pet updated successfully"),
			@ApiResponse(responseCode = "404", description = "Owner or pet not found"),
			@ApiResponse(responseCode = "400", description = "Invalid input") })
	public ResponseEntity<Pet> updatePet(@Parameter(description = "ID of the owner") @PathVariable Integer ownerId,
			@Parameter(description = "ID of the pet") @PathVariable Integer petId, @Valid @RequestBody Pet pet) {
		Optional<Owner> owner = ownerRepository.findById(ownerId);
		if (owner.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Pet existingPet = owner.get().getPet(petId);
		if (existingPet == null) {
			return ResponseEntity.notFound().build();
		}

		existingPet.setName(pet.getName());
		existingPet.setBirthDate(pet.getBirthDate());
		existingPet.setType(pet.getType());

		Owner savedOwner = ownerRepository.save(owner.get());
		Pet updatedPet = savedOwner.getPet(petId);
		return ResponseEntity.ok(updatedPet);
	}

	@GetMapping("/{petId}/visits")
	@Operation(summary = "Get all visits for a pet", description = "Retrieve all visits for a specific pet")
	@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Successfully retrieved visits"),
			@ApiResponse(responseCode = "404", description = "Owner or pet not found") })
	public ResponseEntity<Collection<Visit>> getPetVisits(
			@Parameter(description = "ID of the owner") @PathVariable Integer ownerId,
			@Parameter(description = "ID of the pet") @PathVariable Integer petId) {
		Optional<Owner> owner = ownerRepository.findById(ownerId);
		if (owner.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Pet pet = owner.get().getPet(petId);
		if (pet == null) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok(pet.getVisits());
	}

	@PostMapping("/{petId}/visits")
	@Operation(summary = "Add a visit to a pet", description = "Create a new visit for a specific pet")
	@ApiResponses(value = { @ApiResponse(responseCode = "201", description = "Visit created successfully"),
			@ApiResponse(responseCode = "404", description = "Owner or pet not found"),
			@ApiResponse(responseCode = "400", description = "Invalid input") })
	public ResponseEntity<Visit> addVisitToPet(
			@Parameter(description = "ID of the owner") @PathVariable Integer ownerId,
			@Parameter(description = "ID of the pet") @PathVariable Integer petId, @Valid @RequestBody Visit visit) {
		Optional<Owner> owner = ownerRepository.findById(ownerId);
		if (owner.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		Pet pet = owner.get().getPet(petId);
		if (pet == null) {
			return ResponseEntity.notFound().build();
		}

		pet.addVisit(visit);
		ownerRepository.save(owner.get());

		return ResponseEntity.status(HttpStatus.CREATED).body(visit);
	}

}