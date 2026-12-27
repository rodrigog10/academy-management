package com.academia.gestao.integration;

import com.academia.gestao.domain.Student;
import com.academia.gestao.repository.StudentRepository;
import com.academia.gestao.requests.StudentPatchRequestDTO;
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

        //findById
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

            //update
        @Test
        @DisplayName("PUT /students/{id} deve retornar 200 OK e atualizar um cadastro quando os dados estiverem corretos")
        void update_ShouldReturnOkAndUpdateAExistentStudent_WhenDataIsValid() {
            Student student = studentSaved();
            Long studentId = student.getId();
            StudentRequestDTO request = createStudentRequest();
            request.setEmail("joserodrigo@gmail.com");

            ResponseEntity<StudentResponseDTO> response = testRestTemplate.exchange("/students/{id}", HttpMethod.PUT, new HttpEntity<>(request),StudentResponseDTO.class, studentId);

            Student studentSavedDb = studentRepository.findById(studentId).orElseThrow();

            assertNotNull(response.getBody());
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals(request.getEmail(), studentSavedDb.getEmail());
            assertEquals(request.getName(), studentSavedDb.getName());
            assertEquals(request.getCpf(), studentSavedDb.getCpf());
            assertEquals(request.getBirthDate(), studentSavedDb.getBirthDate());

            assertEquals(request.getName(), response.getBody().getName());
            assertEquals(request.getEmail(), response.getBody().getEmail());
            assertEquals(request.getCpf(), response.getBody().getCpf());
            assertEquals(request.getBirthDate(), response.getBody().getBirthDate());
            assertEquals(studentId, response.getBody().getId());
            assertNotNull(response.getBody().getCreatedAt());
    }

    @Test
    @DisplayName("PUT /students/{id} deve retornar 400 Bad Request quando CPF já estiverem cadastrados no banco de dados")
    void update_ShouldReturnBadRequest_WhenCpfAlreadyExists (){

        Student student1 = studentSaved();
        Student student2 = new Student();
        student2.setName("Ana Clara");
        student2.setEmail("ana@gmail.com");
        student2.setCpf("00675487099");
        student2.setBirthDate(LocalDate.of(2000, 6, 12));

        studentRepository.save(student2);

        StudentRequestDTO requestToStudent2 = createStudentRequest();
        requestToStudent2.setName("Ana Clara");
        requestToStudent2.setEmail("ana@gmail.com");
        requestToStudent2.setCpf("94159870066");
        requestToStudent2.setBirthDate(LocalDate.of(2000, 6, 12));

        ResponseEntity<StandardError> response = testRestTemplate.exchange("/students/{id}", HttpMethod.PUT, new HttpEntity<>(requestToStudent2), StandardError.class, student2.getId());

        Student student2InDb = studentRepository.findById(student2.getId()).orElseThrow();

        assertNotNull(response.getBody());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Business rule violation.", response.getBody().getError());
        assertEquals("CPF already registered for another student: " + student1.getCpf(), response.getBody().getMessage());
        assertEquals("/students/" + student2.getId(), response.getBody().getPath());
        assertEquals(2, studentRepository.count());

        assertEquals("00675487099", student2InDb.getCpf());
    }

    @Test
    @DisplayName("PATCH /students/{id} deve retornar 200 Ok e atualizar parcialmente um cadastro")
    void partialUpdate_ShouldReturnOk() {
        Student student1 = studentSaved();
        Long studentId = student1.getId();
        StudentPatchRequestDTO request = new StudentPatchRequestDTO();
        request.setEmail("joserodrigo@gmail.com");
        request.setName("José Rodrigo Bispo");

        ResponseEntity<StudentResponseDTO> response = testRestTemplate.exchange(
                "/students/{id}", HttpMethod.PATCH, new HttpEntity<>(request), StudentResponseDTO.class, studentId);

        Student studentSavedDb = studentRepository.findById(studentId).orElseThrow();

        assertNotNull(response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(request.getEmail(), studentSavedDb.getEmail());
        assertEquals(request.getName(), studentSavedDb.getName());

        assertEquals(student1.getCpf(), studentSavedDb.getCpf());
        assertEquals(student1.getBirthDate(), studentSavedDb.getBirthDate());
        assertEquals(request.getName(), response.getBody().getName());
        assertEquals(request.getEmail(), response.getBody().getEmail());
        assertEquals(student1.getCpf(), response.getBody().getCpf());
        assertEquals(student1.getBirthDate(), response.getBody().getBirthDate());

        assertEquals(studentId, response.getBody().getId());
        assertNotNull(response.getBody().getCreatedAt());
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
