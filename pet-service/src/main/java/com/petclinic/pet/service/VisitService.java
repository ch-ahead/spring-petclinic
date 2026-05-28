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

import com.petclinic.pet.client.VetServiceClient;
import com.petclinic.pet.domain.Visit;
import com.petclinic.pet.repository.VisitRepository;

/**
 * Service for managing visits with cross-service validation.
 *
 * @author PetClinic Team
 */
@Service
public class VisitService {

	private final VisitRepository visitRepository;

	private final VetServiceClient vetServiceClient;

	@Autowired
	public VisitService(VisitRepository visitRepository, VetServiceClient vetServiceClient) {
		this.visitRepository = visitRepository;
		this.vetServiceClient = vetServiceClient;
	}

	/**
	 * Save a visit with vet validation.
	 * 
	 * @param visit the visit to save
	 * @return the saved visit
	 * @throws IllegalArgumentException if vet doesn't exist
	 */
	public Visit save(Visit visit) {
		if (visit.getVetId() != null && !vetServiceClient.vetExists(visit.getVetId())) {
			throw new IllegalArgumentException("Vet with ID " + visit.getVetId() + " does not exist");
		}
		return visitRepository.save(visit);
	}

	/**
	 * Find visit by ID.
	 * 
	 * @param id the visit ID
	 * @return optional visit
	 */
	public Optional<Visit> findById(Integer id) {
		return visitRepository.findById(id);
	}

	/**
	 * Find all visits by vet ID.
	 * 
	 * @param vetId the vet ID
	 * @return list of visits
	 */
	public List<Visit> findByVetId(Integer vetId) {
		return visitRepository.findByVetId(vetId);
	}

	/**
	 * Find all visits.
	 * 
	 * @return list of all visits
	 */
	public List<Visit> findAll() {
		return visitRepository.findAll();
	}

	/**
	 * Delete visit by ID.
	 * 
	 * @param id the visit ID
	 */
	public void deleteById(Integer id) {
		visitRepository.deleteById(id);
	}

}