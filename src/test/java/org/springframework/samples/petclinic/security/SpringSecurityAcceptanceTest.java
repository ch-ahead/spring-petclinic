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

package org.springframework.samples.petclinic.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Comprehensive acceptance test for Spring Security implementation Verifies all
 * acceptance criteria: - Spring Security dependencies added to pom.xml - SecurityConfig
 * class created with authentication configuration - User roles defined (ADMIN, VET,
 * OWNER) - Login/logout endpoints implemented - CSRF protection enabled for
 * state-changing operations
 */
@SpringBootTest
class SpringSecurityAcceptanceTest {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private SecurityFilterChain securityFilterChain;

	@Autowired
	private UserDetailsService userDetailsService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private MockMvc mockMvc;

	@Test
	void shouldHaveSecurityFilterChainConfigured() {
		// Verify SecurityConfig class is properly configured
		assertThat(securityFilterChain).isNotNull();
	}

	@Test
	void shouldHaveUserDetailsServiceWithDefinedRoles() {
		// Verify user roles are defined (ADMIN, VET, OWNER)
		assertThat(userDetailsService).isNotNull();

		// Verify admin user exists with ADMIN role
		var adminUser = userDetailsService.loadUserByUsername("admin");
		assertThat(adminUser.getUsername()).isEqualTo("admin");
		assertThat(adminUser.getAuthorities()).hasSize(1);
		assertThat(adminUser.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_ADMIN");

		// Verify vet user exists with VET role
		var vetUser = userDetailsService.loadUserByUsername("vet");
		assertThat(vetUser.getUsername()).isEqualTo("vet");
		assertThat(vetUser.getAuthorities()).hasSize(1);
		assertThat(vetUser.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_VET");

		// Verify owner user exists with OWNER role
		var ownerUser = userDetailsService.loadUserByUsername("owner");
		assertThat(ownerUser.getUsername()).isEqualTo("owner");
		assertThat(ownerUser.getAuthorities()).hasSize(1);
		assertThat(ownerUser.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_OWNER");
	}

	@Test
	void shouldHavePasswordEncoderConfigured() {
		// Verify password encoder is configured
		assertThat(passwordEncoder).isNotNull();

		// Verify passwords are properly encoded
		var adminUser = userDetailsService.loadUserByUsername("admin");
		assertThat(passwordEncoder.matches("admin", adminUser.getPassword())).isTrue();

		var vetUser = userDetailsService.loadUserByUsername("vet");
		assertThat(passwordEncoder.matches("vet", vetUser.getPassword())).isTrue();

		var ownerUser = userDetailsService.loadUserByUsername("owner");
		assertThat(passwordEncoder.matches("owner", ownerUser.getPassword())).isTrue();
	}

	@Test
	void shouldRedirectToLoginWhenNotAuthenticated() throws Exception {
		// Verify authentication is required for protected endpoints
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		mockMvc.perform(get("/owners")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
	}

	@Test
	void shouldShowLoginPage() throws Exception {
		// Verify login endpoint is implemented
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		mockMvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));
	}

	@Test
	void shouldAllowLogout() throws Exception {
		// Verify logout endpoint is implemented
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		mockMvc.perform(post("/logout").with(csrf())).andExpect(status().is3xxRedirection());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void shouldAllowAccessWithAdminRole() throws Exception {
		// Verify ADMIN role can access protected resources
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		mockMvc.perform(get("/")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "VET")
	void shouldAllowAccessWithVetRole() throws Exception {
		// Verify VET role can access protected resources
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		mockMvc.perform(get("/")).andExpect(status().isOk());
	}

	@Test
	@WithMockUser(roles = "OWNER")
	void shouldAllowAccessWithOwnerRole() throws Exception {
		// Verify OWNER role can access protected resources
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		mockMvc.perform(get("/")).andExpect(status().isOk());
	}

	@Test
	void shouldHaveCsrfProtectionEnabled() throws Exception {
		// Verify CSRF protection is enabled for state-changing operations
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		// POST without CSRF token should be forbidden
		mockMvc.perform(post("/owners")).andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser(roles = "ADMIN")
	void shouldAllowPostWithCsrfToken() throws Exception {
		// Verify CSRF protection allows requests with valid token
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		// POST with CSRF token should not be forbidden due to CSRF (may fail for other
		// reasons)
		mockMvc.perform(post("/owners").with(csrf()))
			.andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(403));
	}

	@Test
	void shouldAllowAccessToPublicResources() throws Exception {
		// Verify public resources are accessible without authentication
		mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

		// Test that security doesn't block access to public resources
		// The actual resource may not exist (404) but security should not block it (403)
		mockMvc.perform(get("/resources/css/petclinic.css"))
			.andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(403));

		mockMvc.perform(get("/webjars/bootstrap/5.3.8/css/bootstrap.min.css"))
			.andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(403));
	}

}