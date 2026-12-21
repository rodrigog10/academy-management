package com.academia.gestao.integration;

import com.academia.gestao.repository.StudentRepository;
import com.academia.gestao.requests.StudentRequestDTO;
import com.academia.gestao.responses.StudentResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers



public class StudentIntegrationTest {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private StudentRepository studentRepository;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    @Test
    @DisplayName("POST /students deve retornar 201 Created e persistir o aluno no banco quando os dados forem válidos")
    public void create_ShouldReturnCreated_WhenDataIsValid() {
        StudentRequestDTO studentRequestDTO = createStudentRequest();

        ResponseEntity<StudentResponseDTO> response = testRestTemplate.postForEntity("/students", studentRequestDTO, StudentResponseDTO.class);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertNotNull(response.getBody().getCreatedAt());
        assertEquals(studentRequestDTO.getName(), response.getBody().getName());
        assertEquals(studentRequestDTO.getEmail(), response.getBody().getEmail());
        assertEquals(studentRequestDTO.getCpf(), response.getBody().getCpf());

        assertEquals(1, studentRepository.count());
        assertTrue(studentRepository.findById(response.getBody().getId()).isPresent());
    }

    // private helpers

    private StudentRequestDTO createStudentRequest () {
        StudentRequestDTO studentRequestDTO = new StudentRequestDTO();
        studentRequestDTO.setName("José Rodrigo");
        studentRequestDTO.setEmail("jose@gmail.com");
        studentRequestDTO.setCpf("94159870066");
        studentRequestDTO.setBirthDate(LocalDate.of(2000, 5, 15));

        return studentRequestDTO;

    }

}
