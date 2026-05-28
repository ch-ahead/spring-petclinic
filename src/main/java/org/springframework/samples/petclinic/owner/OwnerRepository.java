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

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository class for <code>Owner</code> domain objects. All method names are compliant
 * with Spring Data naming conventions so this interface can easily be extended for Spring
 * Data. See:
 * https://docs.spring.io/spring-data/jpa/docs/current/reference/html/#repositories.query-methods.query-creation
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Wick Dynex
 */
public interface OwnerRepository extends JpaRepository<Owner, Integer> {

	/**
	 * Retrieve {@link Owner}s from the data store by last name, returning all owners
	 * whose last name <i>starts</i> with the given name.
	 * @param lastName Value to search for
	 * @return a Collection of matching {@link Owner}s (or an empty Collection if none
	 * found)
	 */
	Page<Owner> findByLastNameStartingWith(String lastName, Pageable pageable);

	/**
	 * Retrieve {@link Owner}s from the data store by last name with pets eagerly loaded,
	 * returning all owners whose last name <i>starts</i> with the given name. This method
	 * uses explicit JOIN FETCH to avoid N+1 query problems when pets are needed.
	 * @param lastName Value to search for
	 * @param pageable pagination information
	 * @return a Page of matching {@link Owner}s with pets loaded (or an empty Page if
	 * none found)
	 */
	@Query(value = "SELECT DISTINCT o FROM Owner o LEFT JOIN FETCH o.pets WHERE o.lastName LIKE :lastName%",
			countQuery = "SELECT COUNT(o) FROM Owner o WHERE o.lastName LIKE :lastName%")
	Page<Owner> findByLastNameStartingWithAndFetchPets(@Param("lastName") String lastName, Pageable pageable);

	/**
	 * Retrieve an {@link Owner} from the data store by id.
	 * <p>
	 * This method returns an {@link Optional} containing the {@link Owner} if found. If
	 * no {@link Owner} is found with the provided id, it will return an empty
	 * {@link Optional}.
	 * </p>
	 * @param id the id to search for
	 * @return an {@link Optional} containing the {@link Owner} if found, or an empty
	 * {@link Optional} if not found.
	 * @throws IllegalArgumentException if the id is null (assuming null is not a valid
	 * input for id)
	 */
	Optional<Owner> findById(Integer id);

	/**
	 * Retrieve an {@link Owner} from the data store by id with pets eagerly loaded. This
	 * method uses explicit JOIN FETCH to avoid N+1 query problems when pets are needed.
	 * @param id the id to search for
	 * @return an {@link Optional} containing the {@link Owner} with pets loaded, or an
	 * empty {@link Optional} if not found.
	 */
	@Query("SELECT o FROM Owner o LEFT JOIN FETCH o.pets WHERE o.id = :id")
	Optional<Owner> findByIdWithPets(@Param("id") Integer id);

	/**
	 * Retrieve an {@link Owner} from the data store by id with pets and their visits
	 * eagerly loaded. This method uses explicit JOIN FETCH to avoid N+1 query problems
	 * when pets and visits are needed.
	 * @param id the id to search for
	 * @return an {@link Optional} containing the {@link Owner} with pets and visits
	 * loaded, or an empty {@link Optional} if not found.
	 */
	@Query("SELECT DISTINCT o FROM Owner o LEFT JOIN FETCH o.pets p LEFT JOIN FETCH p.visits WHERE o.id = :id")
	Optional<Owner> findByIdWithPetsAndVisits(@Param("id") Integer id);

}