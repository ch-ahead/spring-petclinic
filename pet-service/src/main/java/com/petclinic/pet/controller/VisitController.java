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

import com.petclinic.pet.domain.Visit;
import com.petclinic.pet.service.VisitService;

import jakarta.validation.Valid;

/**
 * REST controller for Visit operations.
 *
 * @author PetClinic Team
 */
@RestController
@RequestMapping("/visits")
public class VisitController {

	private final VisitService visitService;

	@Autowired
	public VisitController(VisitService visitService) {
		this.visitService = visitService;
	}

	@GetMapping
	public ResponseEntity<List<Visit>> getAllVisits(@RequestParam(required = false) Integer vetId) {
		List<Visit> visits;
		if (vetId != null) {
			visits = visitService.findByVetId(vetId);
		}
		else {
			visits = visitService.findAll();
		}
		return ResponseEntity.ok(visits);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Visit> getVisitById(@PathVariable Integer id) {
		return visitService.findById(id).map(visit -> ResponseEntity.ok(visit))
			.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Visit> createVisit(@Valid @RequestBody Visit visit) {
		try {
			Visit savedVisit = visitService.save(visit);
			return ResponseEntity.status(HttpStatus.CREATED).body(savedVisit);
		}
		catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().build();
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<Visit> updateVisit(@PathVariable Integer id, @Valid @RequestBody Visit visit) {
		if (!visitService.findById(id).isPresent()) {
			return ResponseEntity.notFound().build();
		}
		visit.setId(id);
		try {
			Visit savedVisit = visitService.save(visit);
			return ResponseEntity.ok(savedVisit);
		}
		catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().build();
		}
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteVisit(@PathVariable Integer id) {
		if (!visitService.findById(id).isPresent()) {
			return ResponseEntity.notFound().build();
		}
		visitService.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}