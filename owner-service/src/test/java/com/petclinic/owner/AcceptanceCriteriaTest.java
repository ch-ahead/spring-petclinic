package com.petclinic.owner;

import com.petclinic.owner.domain.Owner;
import com.petclinic.owner.repository.OwnerRepository;
import com.petclinic.owner.service.OwnerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests to verify acceptance criteria for Owner microservice extraction
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
public class AcceptanceCriteriaTest {

    @LocalServerPort
    private int port;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private OwnerService ownerService;

    @Test
    public void testOwnerMicroserviceProjectStructureCreated() {
        // Verify the application starts successfully
        assertThat(port).isGreaterThan(0);
        
        // Verify main application class exists and is properly configured
        assertThat(OwnerServiceApplication.class).isNotNull();
        assertThat(OwnerServiceApplication.class.getAnnotation(org.springframework.boot.autoconfigure.SpringBootApplication.class))
            .isNotNull();
        
        // Verify service layer exists
        assertThat(ownerService).isNotNull();
    }

    @Test
    public void testOwnerDomainEntitiesAndRepositoriesExtracted() {
        // Verify Owner entity exists and is properly configured
        Owner owner = new Owner();
        owner.setFirstName("John");
        owner.setLastName("Doe");
        owner.setAddress("123 Main St");
        owner.setCity("Springfield");
        owner.setTelephone("1234567890");

        // Verify repository can save and retrieve owners
        Owner savedOwner = ownerRepository.save(owner);
        assertThat(savedOwner.getId()).isNotNull();
        assertThat(savedOwner.getFirstName()).isEqualTo("John");
        assertThat(savedOwner.getLastName()).isEqualTo("Doe");

        // Verify repository search functionality
        var foundOwners = ownerRepository.findByLastNameStartingWith("Doe", 
            org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(foundOwners.getContent()).hasSize(1);
        assertThat(foundOwners.getContent().get(0).getLastName()).isEqualTo("Doe");
    }

    @Test
    public void testDedicatedOwnerDatabaseSchemaImplemented() {
        // Verify database connection and schema creation
        long ownerCount = ownerRepository.count();
        assertThat(ownerCount).isGreaterThanOrEqualTo(0);

        // Test database operations work correctly
        Owner testOwner = new Owner();
        testOwner.setFirstName("Test");
        testOwner.setLastName("Owner");
        testOwner.setAddress("Test Address");
        testOwner.setCity("Test City");
        testOwner.setTelephone("9876543210");

        Owner saved = ownerRepository.save(testOwner);
        assertThat(saved.getId()).isNotNull();

        // Verify the owner can be retrieved
        var retrieved = ownerRepository.findById(saved.getId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getFirstName()).isEqualTo("Test");
    }

    @Test
    public void testOwnerServiceDeployableIndependently() throws IOException, InterruptedException {
        // Verify the service responds to HTTP requests using Java HTTP client
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + "/api/owners/search?lastName=Test"))
            .GET()
            .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isNotNull();
        assertThat(response.body()).contains("content");
    }

    @Test
    public void testHealthChecksAndMetricsImplemented() throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        
        // Test health endpoint
        HttpRequest healthRequest = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + "/actuator/health"))
            .GET()
            .build();
        
        HttpResponse<String> healthResponse = client.send(healthRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(healthResponse.statusCode()).isEqualTo(200);
        assertThat(healthResponse.body()).contains("UP");

        // Test metrics endpoint
        HttpRequest metricsRequest = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + "/actuator/metrics"))
            .GET()
            .build();
        
        HttpResponse<String> metricsResponse = client.send(metricsRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(metricsResponse.statusCode()).isEqualTo(200);
        assertThat(metricsResponse.body()).contains("names");

        // Test info endpoint
        HttpRequest infoRequest = HttpRequest.newBuilder()
            .uri(URI.create("http://localhost:" + port + "/actuator/info"))
            .GET()
            .build();
        
        HttpResponse<String> infoResponse = client.send(infoRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(infoResponse.statusCode()).isEqualTo(200);
    }
}