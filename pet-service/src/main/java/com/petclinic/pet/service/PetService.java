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
package com.petclinic.pet.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.petclinic.pet.client.OwnerServiceClient;
import com.petclinic.pet.domain.Pet;
import com.petclinic.pet.repository.PetRepository;

/**
 * Service for managing pets with cross-service validation.
 *
 * @author PetClinic Team
 */
@Service
public class PetService {

	private final PetRepository petRepository;

	private final OwnerServiceClient ownerServiceClient;

	@Autowired
	public PetService(PetRepository petRepository, OwnerServiceClient ownerServiceClient) {
		this.petRepository = petRepository;
		this.ownerServiceClient = ownerServiceClient;
	}

	/**
	 * Save a pet with owner validation.
	 * 
	 * @param pet the pet to save
	 * @return the saved pet
	 * @throws IllegalArgumentException if owner doesn't exist
	 */
	public Pet save(Pet pet) {
		if (pet.getOwnerId() != null && !ownerServiceClient.ownerExists(pet.getOwnerId())) {
			throw new IllegalArgumentException("Owner with ID " + pet.getOwnerId() + " does not exist");
		}
		return petRepository.save(pet);
	}

	/**
	 * Find pet by ID.
	 * 
	 * @param id the pet ID
	 * @return optional pet
	 */
	public Optional<Pet> findById(Integer id) {
		return petRepository.findById(id);
	}

	/**
	 * Find all pets by owner ID.
	 * 
	 * @param ownerId the owner ID
	 * @return list of pets
	 */
	public List<Pet> findByOwnerId(Integer ownerId) {
		return petRepository.findByOwnerId(ownerId);
	}

	/**
	 * Find all pets.
	 * 
	 * @return list of all pets
	 */
	public List<Pet> findAll() {
		return petRepository.findAll();
	}

	/**
	 * Delete pet by ID.
	 * 
	 * @param id the pet ID
	 */
	public void deleteById(Integer id) {
		petRepository.deleteById(id);
	}

}