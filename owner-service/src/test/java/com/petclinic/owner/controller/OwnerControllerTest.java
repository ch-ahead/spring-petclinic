package com.petclinic.owner.controller;

import com.petclinic.owner.domain.Owner;
import com.petclinic.owner.service.OwnerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OwnerControllerTest {

    @Autowired
    private OwnerController ownerController;

    @Autowired
    private OwnerService ownerService;

    @Test
    void shouldGetOwnerById() {
        // Given
        Owner owner = createOwner("John", "Doe", "123 Main St", "Springfield", "1234567890");
        Owner saved = ownerService.save(owner);

        // When
        ResponseEntity<Owner> response = ownerController.getOwner(saved.getId());

        // Then
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getFirstName()).isEqualTo("John");
        assertThat(response.getBody().getLastName()).isEqualTo("Doe");
    }

    @Test
    void shouldReturnNotFoundWhenOwnerDoesNotExist() {
        // When
        ResponseEntity<Owner> response = ownerController.getOwner(999);

        // Then
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
    }

    private Owner createOwner(String firstName, String lastName, String address, String city, String telephone) {
        Owner owner = new Owner();
        owner.setFirstName(firstName);
        owner.setLastName(lastName);
        owner.setAddress(address);
        owner.setCity(city);
        owner.setTelephone(telephone);
        return owner;
    }
}