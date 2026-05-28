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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service class for Owner business logic. Provides transaction boundaries and domain
 * logic for Owner operations.
 *
 * @author Spring PetClinic Team
 */
@Service
@Transactional
public class OwnerService {

	private final OwnerRepository ownerRepository;

	public OwnerService(OwnerRepository ownerRepository) {
		this.ownerRepository = ownerRepository;
	}

	/**
	 * Creates a new owner.
	 * @param owner the owner to create
	 * @return the saved owner
	 */
	public Owner createOwner(Owner owner) {
		return ownerRepository.save(owner);
	}

	/**
	 * Updates an existing owner.
	 * @param owner the owner to update
	 * @return the updated owner
	 */
	public Owner updateOwner(Owner owner) {
		return ownerRepository.save(owner);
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
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId
					+ ". Please ensure the ID is correct " + "and the owner exists in the database."));
	}

	/**
	 * Finds owners by last name with pagination.
	 * @param lastName the last name to search for (empty string for all owners)
	 * @param page the page number (1-based)
	 * @return a page of owners
	 */
	@Transactional(readOnly = true)
	public Page<Owner> findOwnersByLastName(String lastName, int page) {
		int pageSize = 5;
		Pageable pageable = PageRequest.of(page - 1, pageSize);
		String searchLastName = lastName == null ? "" : lastName;
		return ownerRepository.findByLastNameStartingWith(searchLastName, pageable);
	}

}