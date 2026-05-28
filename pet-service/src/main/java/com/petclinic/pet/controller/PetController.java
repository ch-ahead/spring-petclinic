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
package com.petclinic.pet.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.petclinic.pet.domain.Pet;
import com.petclinic.pet.service.PetService;

import jakarta.validation.Valid;

/**
 * REST controller for Pet operations.
 *
 * @author PetClinic Team
 */
@RestController
@RequestMapping("/pets")
public class PetController {

	private final PetService petService;

	@Autowired
	public PetController(PetService petService) {
		this.petService = petService;
	}

	@GetMapping
	public ResponseEntity<List<Pet>> getAllPets(@RequestParam(required = false) Integer ownerId) {
		List<Pet> pets;
		if (ownerId != null) {
			pets = petService.findByOwnerId(ownerId);
		}
		else {
			pets = petService.findAll();
		}
		return ResponseEntity.ok(pets);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Pet> getPetById(@PathVariable Integer id) {
		return petService.findById(id).map(pet -> ResponseEntity.ok(pet))
			.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Pet> createPet(@Valid @RequestBody Pet pet) {
		try {
			Pet savedPet = petService.save(pet);
			return ResponseEntity.status(HttpStatus.CREATED).body(savedPet);
		}
		catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().build();
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<Pet> updatePet(@PathVariable Integer id, @Valid @RequestBody Pet pet) {
		if (!petService.findById(id).isPresent()) {
			return ResponseEntity.notFound().build();
		}
		pet.setId(id);
		try {
			Pet savedPet = petService.save(pet);
			return ResponseEntity.ok(savedPet);
		}
		catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().build();
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deletePet(@PathVariable Integer id) {
		if (!petService.findById(id).isPresent()) {
			return ResponseEntity.notFound().build();
		}
		petService.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}