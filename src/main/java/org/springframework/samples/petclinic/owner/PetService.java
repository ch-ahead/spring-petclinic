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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;

/**
 * Service class for Pet business logic. Provides transaction boundaries and domain logic
 * for Pet operations.
 *
 * @author Spring PetClinic Team
 */
@Service
@Transactional
public class PetService {

	private final OwnerRepository ownerRepository;

	private final PetTypeRepository petTypeRepository;

	public PetService(OwnerRepository ownerRepository, PetTypeRepository petTypeRepository) {
		this.ownerRepository = ownerRepository;
		this.petTypeRepository = petTypeRepository;
	}

	/**
	 * Finds an owner by ID.
	 * @param ownerId the ID of the owner to find
	 * @return the owner
	 * @throws IllegalArgumentException if owner not found
	 */
	@Transactional(readOnly = true)
	public Owner findOwnerById(Integer ownerId) {
		return ownerRepository.findById(ownerId)
			.orElseThrow(() -> new IllegalArgumentException(
					"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
	}

	/**
	 * Finds all pet types.
	 * @return collection of all pet types
	 */
	@Transactional(readOnly = true)
	public Collection<PetType> findAllPetTypes() {
		return petTypeRepository.findPetTypes();
	}

	/**
	 * Creates a new pet instance.
	 * @return a new pet
	 */
	public Pet createNewPet() {
		return new Pet();
	}

	/**
	 * Finds a pet by owner ID and pet ID.
	 * @param ownerId the owner ID
	 * @param petId the pet ID (can be null for new pet)
	 * @return the pet or a new pet if petId is null
	 */
	@Transactional(readOnly = true)
	public Pet findPetByOwnerAndPetId(Integer ownerId, Integer petId) {
		if (petId == null) {
			return new Pet();
		}

		Owner owner = findOwnerById(ownerId);
		return owner.getPet(petId);
	}

	/**
	 * Validates a pet for creation.
	 * @param owner the owner of the pet
	 * @param pet the pet to validate
	 * @param result the binding result to add errors to
	 * @return true if valid, false otherwise
	 */
	public boolean validatePetForCreation(Owner owner, Pet pet, BindingResult result) {
		if (StringUtils.hasText(pet.getName()) && pet.isNew() && owner.getPet(pet.getName(), true) != null) {
			result.rejectValue("name", "duplicate", "already exists");
		}

		LocalDate currentDate = LocalDate.now();
		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
			result.rejectValue("birthDate", "typeMismatch.birthDate");
		}

		return !result.hasErrors();
	}

	/**
	 * Creates a new pet for the given owner.
	 * @param owner the owner
	 * @param pet the pet to create
	 */
	public void createPet(Owner owner, Pet pet) {
		owner.addPet(pet);
		ownerRepository.save(owner);
	}

	/**
	 * Validates a pet for update.
	 * @param owner the owner of the pet
	 * @param pet the pet to validate
	 * @param result the binding result to add errors to
	 * @return true if valid, false otherwise
	 */
	public boolean validatePetForUpdate(Owner owner, Pet pet, BindingResult result) {
		String petName = pet.getName();

		// checking if the pet name already exists for the owner
		if (StringUtils.hasText(petName)) {
			Pet existingPet = owner.getPet(petName, false);
			if (existingPet != null && !Objects.equals(existingPet.getId(), pet.getId())) {
				result.rejectValue("name", "duplicate", "already exists");
			}
		}

		LocalDate currentDate = LocalDate.now();
		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
			result.rejectValue("birthDate", "typeMismatch.birthDate");
		}

		return !result.hasErrors();
	}

	/**
	 * Updates the pet details if it exists or adds a new pet to the owner.
	 * @param owner The owner of the pet
	 * @param pet The pet with updated details
	 */
	public void updatePet(Owner owner, Pet pet) {
		Integer id = pet.getId();
		Assert.state(id != null, "'pet.getId()' must not be null");
		Pet existingPet = owner.getPet(id);
		if (existingPet != null) {
			// Update existing pet's properties
			existingPet.setName(pet.getName());
			existingPet.setBirthDate(pet.getBirthDate());
			existingPet.setType(pet.getType());
		}
		else {
			owner.addPet(pet);
		}
		ownerRepository.save(owner);
	}

}