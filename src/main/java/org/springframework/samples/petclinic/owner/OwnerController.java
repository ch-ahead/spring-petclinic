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

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import jakarta.validation.Valid;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Wick Dynex
 */
@Controller
class OwnerController {

	private static final String VIEWS_OWNER_CREATE_OR_UPDATE_FORM = "owners/createOrUpdateOwnerForm";

	private final OwnerRepository owners;

	private final Tracer tracer;

	public OwnerController(OwnerRepository owners, Tracer tracer) {
		this.owners = owners;
		this.tracer = tracer;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id", "*.id");
	}

	@ModelAttribute("owner")
	public Owner findOwner(@PathVariable(name = "ownerId", required = false) Integer ownerId) {
		if (ownerId == null) {
			return new Owner();
		}

		Span span = tracer.spanBuilder("owner.find").startSpan();
		try {
			span.setAttribute("owner.id", ownerId);
			return this.owners.findById(ownerId)
				.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId
						+ ". Please ensure the ID is correct " + "and the owner exists in the database."));
		}
		finally {
			span.end();
		}
	}

	@GetMapping("/owners/new")
	public String initCreationForm() {
		return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/owners/new")
	public String processCreationForm(@Valid Owner owner, BindingResult result, RedirectAttributes redirectAttributes) {
		Span span = tracer.spanBuilder("owner.create").startSpan();
		try {
			span.setAttribute("owner.firstName", owner.getFirstName());
			span.setAttribute("owner.lastName", owner.getLastName());

			if (result.hasErrors()) {
				span.setAttribute("validation.errors", true);
				redirectAttributes.addFlashAttribute("error", "There was an error in creating the owner.");
				return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
			}

			this.owners.save(owner);
			span.setAttribute("owner.id", owner.getId());
			span.setAttribute("operation.success", true);
			redirectAttributes.addFlashAttribute("message", "New Owner Created");
			return "redirect:/owners/" + owner.getId();
		}
		finally {
			span.end();
		}
	}

	@GetMapping("/owners/find")
	public String initFindForm() {
		return "owners/findOwners";
	}

	@GetMapping("/owners")
	public String processFindForm(@RequestParam(defaultValue = "1") int page, Owner owner, BindingResult result,
			Model model) {
		Span span = tracer.spanBuilder("owner.search").startSpan();
		try {
			// allow parameterless GET request for /owners to return all records
			String lastName = owner.getLastName();
			if (lastName == null) {
				lastName = ""; // empty string signifies broadest possible search
			}

			span.setAttribute("search.lastName", lastName);
			span.setAttribute("search.page", page);

			// find owners by last name
			Page<Owner> ownersResults = findPaginatedForOwnersLastName(page, lastName);
			span.setAttribute("search.results.count", ownersResults.getTotalElements());

			if (ownersResults.isEmpty()) {
				// no owners found
				span.setAttribute("search.results.empty", true);
				result.rejectValue("lastName", "notFound", "not found");
				return "owners/findOwners";
			}

			if (ownersResults.getTotalElements() == 1) {
				// 1 owner found
				span.setAttribute("search.results.single", true);
				owner = ownersResults.iterator().next();
				return "redirect:/owners/" + owner.getId();
			}

			// multiple owners found
			span.setAttribute("search.results.multiple", true);
			return addPaginationModel(page, model, ownersResults);
		}
		finally {
			span.end();
		}
	}

	private String addPaginationModel(int page, Model model, Page<Owner> paginated) {
		List<Owner> listOwners = paginated.getContent();
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", paginated.getTotalPages());
		model.addAttribute("totalItems", paginated.getTotalElements());
		model.addAttribute("listOwners", listOwners);
		return "owners/ownersList";
	}

	private Page<Owner> findPaginatedForOwnersLastName(int page, String lastname) {
		int pageSize = 5;
		Pageable pageable = PageRequest.of(page - 1, pageSize);
		return owners.findByLastNameStartingWith(lastname, pageable);
	}

	@GetMapping("/owners/{ownerId}/edit")
	public String initUpdateOwnerForm() {
		return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
	}

	@PostMapping("/owners/{ownerId}/edit")
	public String processUpdateOwnerForm(@Valid Owner owner, BindingResult result, @PathVariable("ownerId") int ownerId,
			RedirectAttributes redirectAttributes) {
		Span span = tracer.spanBuilder("owner.update").startSpan();
		try {
			span.setAttribute("owner.id", ownerId);
			span.setAttribute("owner.firstName", owner.getFirstName());
			span.setAttribute("owner.lastName", owner.getLastName());

			if (result.hasErrors()) {
				span.setAttribute("validation.errors", true);
				redirectAttributes.addFlashAttribute("error", "There was an error in updating the owner.");
				return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
			}

			if (!Objects.equals(owner.getId(), ownerId)) {
				span.setAttribute("id.mismatch", true);
				result.rejectValue("id", "mismatch", "The owner ID in the form does not match the URL.");
				redirectAttributes.addFlashAttribute("error", "Owner ID mismatch. Please try again.");
				return "redirect:/owners/{ownerId}/edit";
			}

			owner.setId(ownerId);
			this.owners.save(owner);
			span.setAttribute("operation.success", true);
			redirectAttributes.addFlashAttribute("message", "Owner Values Updated");
			return "redirect:/owners/{ownerId}";
		}
		finally {
			span.end();
		}
	}

	/**
	 * Custom handler for displaying an owner.
	 * @param ownerId the ID of the owner to display
	 * @return a ModelMap with the model attributes for the view
	 */
	@GetMapping("/owners/{ownerId}")
	public ModelAndView showOwner(@PathVariable("ownerId") int ownerId) {
		Span span = tracer.spanBuilder("owner.show").startSpan();
		try {
			span.setAttribute("owner.id", ownerId);

			ModelAndView mav = new ModelAndView("owners/ownerDetails");
			Optional<Owner> optionalOwner = this.owners.findById(ownerId);
			Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
					"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));

			span.setAttribute("owner.firstName", owner.getFirstName());
			span.setAttribute("owner.lastName", owner.getLastName());
			span.setAttribute("owner.pets.count", owner.getPets().size());

			mav.addObject(owner);
			return mav;
		}
		finally {
			span.end();
		}
	}

}