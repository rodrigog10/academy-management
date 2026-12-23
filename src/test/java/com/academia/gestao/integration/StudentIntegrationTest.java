package com.academia.gestao.integration;

import com.academia.gestao.domain.Student;
import com.academia.gestao.repository.StudentRepository;
import com.academia.gestao.requests.StudentRequestDTO;
import com.academia.gestao.responses.StandardError;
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

    // findById
    @Test
    @DisplayName("Deve retornar 200 OK e o cadastro quando o ID existir")
    public void findById_ShouldReturnStudent_WhenIdExist(){

        Student savedStudent = studentSaved();
        Long studentId = savedStudent.getId();

        ResponseEntity<StudentResponseDTO> response = testRestTemplate.getForEntity("/students/{id}", StudentResponseDTO.class, studentId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().getId());
        assertNotNull(response.getBody().getCreatedAt());
        assertEquals(studentId, response.getBody().getId());
        assertEquals(savedStudent.getEmail(), response.getBody().getEmail());
        assertEquals(savedStudent.getCpf(), response.getBody().getCpf());
        assertEquals(savedStudent.getName(), response.getBody().getName());
        assertEquals(savedStudent.getBirthDate(), response.getBody().getBirthDate());

    }


    @Test
    @DisplayName("Deve retornar 404 ResourceNotFoundException quando o ID não existir")
    public void findById_ShouldReturnNotFound_WhenIdDoesNotExist(){

        Long nonExistentId = 99L;

        ResponseEntity< StandardError> response = testRestTemplate.getForEntity("/students/{id}", StandardError.class, nonExistentId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Resource not found.", response.getBody().getError());
        assertEquals("Student not found with Id " + nonExistentId + ".", response.getBody().getMessage());
        assertEquals("/students/" + nonExistentId, response.getBody().getPath());

    }

    // create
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

    @Test
    @DisplayName("POST /students deve retornar 400 Bad Request quando o CPF já estiver cadastrado no banco de dados")
    void create_ShouldReturnBadRequest_WhenCpfAlreadyExists() {
        studentSaved();

        StudentRequestDTO duplicateRequest = createStudentRequest();
        duplicateRequest.setEmail("outro@gmail.com");

        ResponseEntity<StandardError> response =
                testRestTemplate.postForEntity("/students", duplicateRequest, StandardError.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Business rule violation.", response.getBody().getError());
        assertEquals("Student already registered with CPF: " + duplicateRequest.getCpf(), response.getBody().getMessage());
        assertEquals("/students", response.getBody().getPath());
        assertEquals(1, studentRepository.count());
    }


    // private helpers
    private Student studentSaved() {
     Student student = new Student();
        student.setName("José Rodrigo");
        student.setEmail("jose@gmail.com");
        student.setCpf("94159870066");
        student.setBirthDate(LocalDate.of(2000, 5, 15));

        return studentRepository.save(student);
    }
    private StudentRequestDTO createStudentRequest() {
        StudentRequestDTO studentRequestDTO = new StudentRequestDTO();
        studentRequestDTO.setName("José Rodrigo");
        studentRequestDTO.setEmail("jose@gmail.com");
        studentRequestDTO.setCpf("94159870066");
        studentRequestDTO.setBirthDate(LocalDate.of(2000, 5, 15));

        return studentRequestDTO;

    }

}
