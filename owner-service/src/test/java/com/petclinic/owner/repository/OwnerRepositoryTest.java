package com.petclinic.owner.repository;

import com.petclinic.owner.domain.Owner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
class OwnerRepositoryTest {

    @Autowired
    private OwnerRepository ownerRepository;

    @Test
    void shouldFindOwnersByLastNameStartingWith() {
        // Given
        Owner owner1 = createOwner("John", "Smith", "123 Main St", "Springfield", "1234567890");
        Owner owner2 = createOwner("Jane", "Smithson", "456 Oak Ave", "Springfield", "0987654321");
        Owner owner3 = createOwner("Bob", "Johnson", "789 Pine St", "Springfield", "5555555555");
        
        ownerRepository.save(owner1);
        ownerRepository.save(owner2);
        ownerRepository.save(owner3);
        
        // When
        Page<Owner> result = ownerRepository.findByLastNameStartingWith("Smith", PageRequest.of(0, 10));
        
        // Then
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent()).extracting(Owner::getLastName)
            .containsExactlyInAnyOrder("Smith", "Smithson");
    }

    @Test
    void shouldFindOwnerById() {
        // Given
        Owner owner = createOwner("John", "Doe", "123 Main St", "Springfield", "1234567890");
        Owner saved = ownerRepository.save(owner);
        
        // When
        var result = ownerRepository.findById(saved.getId());
        
        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getFirstName()).isEqualTo("John");
        assertThat(result.get().getLastName()).isEqualTo("Doe");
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