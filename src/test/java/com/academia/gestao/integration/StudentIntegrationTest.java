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
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import com.fasterxml.jackson.databind.JsonNode;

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
     void findById_ShouldReturnStudent_WhenIdExist(){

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
     void findById_ShouldReturnNotFound_WhenIdDoesNotExist(){

        Long nonExistentId = 99L;

        ResponseEntity< StandardError> response = testRestTemplate.getForEntity("/students/{id}", StandardError.class, nonExistentId);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Resource not found.", response.getBody().getError());
        assertEquals("Student not found with Id " + nonExistentId + ".", response.getBody().getMessage());
        assertEquals("/students/" + nonExistentId, response.getBody().getPath());

    }

    //findAll
    @Test
    @DisplayName("GET /students deve retonar 200 OK e uma página de cadastros")
     void findAll_ShouldReturnOkAndPageOfStudents() {

        Student student1 = studentSaved();

        Student student2 = new Student();
        student2.setName("Ana Clara");
        student2.setEmail("ana@gmail.com");
        student2.setCpf("00675487099");
        student2.setBirthDate(LocalDate.of(2000, 6, 12));
        studentRepository.save(student2);

        ResponseEntity<JsonNode> response = testRestTemplate.getForEntity("/students", JsonNode.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        JsonNode body = response.getBody();
        assertNotNull(body);

        assertEquals(2, body.get("totalElements").asInt());
        assertEquals(10, body.get("size").asInt());
        assertEquals(2, body.get("content").size());

        assertEquals(student2.getName(), body.get("content").get(0).get("name").asText());
        assertEquals(student1.getName(), body.get("content").get(1).get("name").asText());
    }

        // create
    @Test
    @DisplayName("POST /students deve retornar 201 Created e persistir o aluno no banco quando os dados forem válidos")
     void create_ShouldReturnCreated_WhenDataIsValid() {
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

    @Test
    @DisplayName("DELETE /students/{id} deve retornar 204 No Content e deletar o cadastro quando o id existir no banco de dados")
    void delete_ShouldReturnNoContentAndDeleteStudent_WhenIdExists() {
        Student student1 = studentSaved();
        Long studentId = student1.getId();

        ResponseEntity<Void> response = testRestTemplate.exchange("/students/{id}", HttpMethod.DELETE, HttpEntity.EMPTY, Void.class, studentId);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertTrue(studentRepository.findById(studentId).isEmpty());
        assertEquals(0, studentRepository.count());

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
