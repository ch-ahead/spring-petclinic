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
package com.petclinic.vet.controller;

import com.petclinic.vet.domain.Vet;
import com.petclinic.vet.domain.Specialty;
import com.petclinic.vet.repository.VetRepository;
import com.petclinic.vet.repository.SpecialtyRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing veterinarians and specialties.
 *
 * @author PetClinic Team
 */
@RestController
@RequestMapping("/api")
public class VetController {

	private final VetRepository vetRepository;
	private final SpecialtyRepository specialtyRepository;

	public VetController(VetRepository vetRepository, SpecialtyRepository specialtyRepository) {
		this.vetRepository = vetRepository;
		this.specialtyRepository = specialtyRepository;
	}

	/**
	 * Get all veterinarians.
	 * @return list of all vets
	 */
	@GetMapping("/vets")
	public List<Vet> getAllVets() {
		return vetRepository.findAll();
	}

	/**
	 * Get a veterinarian by ID.
	 * @param id the vet ID
	 * @return the vet if found
	 */
	@GetMapping("/vets/{id}")
	public ResponseEntity<Vet> getVetById(@PathVariable Integer id) {
		Optional<Vet> vet = vetRepository.findById(id);
		return vet.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	/**
	 * Get all specialties.
	 * @return list of all specialties
	 */
	@GetMapping("/specialties")
	public List<Specialty> getAllSpecialties() {
		return specialtyRepository.findAll();
	}

	/**
	 * Get a specialty by ID.
	 * @param id the specialty ID
	 * @return the specialty if found
	 */
	@GetMapping("/specialties/{id}")
	public ResponseEntity<Specialty> getSpecialtyById(@PathVariable Integer id) {
		Optional<Specialty> specialty = specialtyRepository.findById(id);
		return specialty.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

}