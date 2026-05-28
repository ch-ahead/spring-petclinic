package com.petclinic.owner.domain;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class OwnerTest {

    @Test
    void shouldCreateOwnerWithBasicProperties() {
        // Given
        Owner owner = new Owner();
        
        // When
        owner.setFirstName("John");
        owner.setLastName("Doe");
        owner.setAddress("123 Main St");
        owner.setCity("Springfield");
        owner.setTelephone("1234567890");
        
        // Then
        assertThat(owner.getFirstName()).isEqualTo("John");
        assertThat(owner.getLastName()).isEqualTo("Doe");
        assertThat(owner.getAddress()).isEqualTo("123 Main St");
        assertThat(owner.getCity()).isEqualTo("Springfield");
        assertThat(owner.getTelephone()).isEqualTo("1234567890");
        assertThat(owner.isNew()).isTrue();
    }

    @Test
    void shouldManagePets() {
        // Given
        Owner owner = new Owner();
        Pet pet = new Pet();
        pet.setName("Fluffy");
        
        // When
        owner.addPet(pet);
        
        // Then
        assertThat(owner.getPets()).hasSize(1);
        assertThat(owner.getPet("Fluffy")).isEqualTo(pet);
    }
}