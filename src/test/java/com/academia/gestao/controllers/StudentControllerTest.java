package com.academia.gestao.controllers;

import com.academia.gestao.exceptions.BusinessRuleException;
import com.academia.gestao.exceptions.ResourceNotFoundException;
import com.academia.gestao.requests.StudentPatchRequestDTO;
import com.academia.gestao.requests.StudentRequestDTO;
import com.academia.gestao.responses.StudentResponseDTO;
import com.academia.gestao.services.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.containsString;


@WebMvcTest(StudentController.class)

class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /students/{id} deve retornar 200 OK e o JSON do aluno quando o ID existir")
    void findById_ShouldReturnOkAndStudentJson_WhenIdExists() throws Exception {

        Long existingId = 1L;

        StudentResponseDTO studentResponseDTO = createStudentResponse();
        studentResponseDTO.setId(existingId);

        when(studentService.findById(existingId))
                .thenReturn(studentResponseDTO);

        mockMvc.perform(get("/students/{id}", existingId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(existingId))
                .andExpect(jsonPath("$.name").value("José Rodrigo"))
                .andExpect(jsonPath("$.email").value("jose@gmail.com"))
                .andExpect(jsonPath("$.cpf").value("94159870066"))
                .andExpect(jsonPath("$.birthDate").value("2000-05-15"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-10T10:00:00"));

        verify(studentService).findById(existingId);
    }

    @Test
    @DisplayName("GET /students/{id} deve retornar 404 Not Found quando o ID não existir")
    void findById_ShouldReturnNotFound_WhenIdDoesNotExist() throws Exception {

        Long nonExistentId = 99L;
        String errorMessage = "Student not found with Id " + nonExistentId + ".";

        when(studentService.findById(nonExistentId))
                .thenThrow(new ResourceNotFoundException(errorMessage));

        mockMvc.perform(get("/students/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Resource not found."))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.path").value("/students/" + nonExistentId))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verify(studentService).findById(nonExistentId);
    }

    @Test
    @DisplayName("GET /students deve retornar 200 OK e uma página de alunos")
    void findAll_ShouldReturnOkAndPageOfStudents() throws Exception {

        Long existingId = 1L;

        StudentResponseDTO studentResponseDTO = createStudentResponse();
        studentResponseDTO.setId(existingId);

        Pageable pageable = PageRequest.of(0, 10,  Sort.by("name"));
        Page<StudentResponseDTO> studentPage =
                new PageImpl<>(List.of(studentResponseDTO), pageable, 1);

        when(studentService.findAll(pageable))
                .thenReturn(studentPage);


        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value(studentResponseDTO.getName()))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.number").value(0))
                .andExpect(jsonPath("$.content[0].birthDate").value("2000-05-15"))
                .andExpect(jsonPath("$.content[0].createdAt").value("2026-12-10T10:00:00"));

        verify(studentService).findAll(pageable);

    }

    @Test
    @DisplayName("POST /students deve retornar 201 Created e o JSON do aluno quando os dados forem válidos")
    void create_ShouldReturnCreatedAndStudentJson_WhenDataIsValid() throws Exception {

        Long existingId = 1L;
        StudentRequestDTO studentRequestDTO = createStudentRequest();

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);

        StudentResponseDTO studentResponseDTO = createStudentResponse();
        studentResponseDTO.setId(existingId);

        when(studentService.create(studentRequestDTO))
                .thenReturn(studentResponseDTO);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("José Rodrigo"))
                .andExpect(jsonPath("$.email").value("jose@gmail.com"))
                .andExpect(jsonPath("$.cpf").value("94159870066"))
                .andExpect(jsonPath("$.birthDate").value("2000-05-15"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-10T10:00:00"));

        verify(studentService).create(studentRequestDTO);
    }


    @Test
    @DisplayName("POST /students deve retornar 422 Unprocessable Entity quando os dados forem inválidos")
    void create_ShouldReturnUnprocessableEntity_WhenDataIsInvalid() throws Exception {

        StudentRequestDTO studentRequestDTO = new StudentRequestDTO();
        studentRequestDTO.setName("José Rodrigo");
        studentRequestDTO.setEmail("josegmail.com");
        studentRequestDTO.setCpf("");
        studentRequestDTO.setBirthDate(null);

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.message").value(containsString("Enter a valid email.")))
                .andExpect(jsonPath("$.message").value(containsString("CPF is required")))
                .andExpect(jsonPath("$.message").value(containsString("Birth date is required")))
                .andExpect(jsonPath("$.error").value("Invalid fields."))
                .andExpect(jsonPath("$.path").value("/students"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verifyNoInteractions(studentService);
    }


    @Test
    @DisplayName("POST /students deve retornar 400 Bad Request quando uma regra de negócio for violada")
    void create_ShouldReturnBadRequest_WhenBusinessRuleIsViolated() throws Exception {

        StudentRequestDTO studentRequestDTO = createStudentRequest();

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);
        String errorMessage = "Student already registered with CPF: " + studentRequestDTO.getCpf();

        when(studentService.create(studentRequestDTO))
                .thenThrow(new BusinessRuleException(errorMessage));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON).content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Business rule violation."))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.path").value("/students"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

            verify(studentService).create(studentRequestDTO);
    }


    @Test
    @DisplayName("DELETE /students/{id} deve retornar 204 No Content")
    void delete_ShouldReturnNoContent_WhenIdExists() throws Exception {

        Long existingId = 1L;
        doNothing().when(studentService).delete(existingId);

        mockMvc.perform(delete("/students/{id}", existingId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));


        verify(studentService).delete(existingId);

    }


    @Test
    @DisplayName("DELETE /students/{id} deve retornar 404 Not Found quando o ID não existir")
    void delete_ShouldReturnNotFound_WhenIdDoesNotExist() throws Exception {

        Long nonExistingId = 99L;

        String errorMessage = "Student not found with Id " + nonExistingId + ".";

        doThrow(new ResourceNotFoundException(errorMessage))
                .when(studentService).delete(nonExistingId);

        mockMvc.perform(delete("/students/{id}", nonExistingId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Resource not found."))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.path").value("/students/" + nonExistingId))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verify(studentService).delete(nonExistingId);
    }


    @Test
    @DisplayName("PUT /students/{id} deve retornar 200 Ok quando os dados estiverem corretos.")
    void update_ShouldReturnOk_WhenDataIsValid() throws Exception {

        Long existingId = 1L;

        StudentRequestDTO studentRequestDTO = createStudentRequest();

        StudentResponseDTO studentResponseDTO = createStudentResponse();
        studentResponseDTO.setId(existingId);

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);

        when(studentService.update(existingId, studentRequestDTO))
                .thenReturn(studentResponseDTO);

        mockMvc.perform(put("/students/{id}", existingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(existingId))
                .andExpect(jsonPath("$.name").value("José Rodrigo"))
                .andExpect(jsonPath("$.cpf").value("94159870066"))
                .andExpect(jsonPath("$.email").value("jose@gmail.com"))
                .andExpect(jsonPath("$.birthDate").value("2000-05-15"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-10T10:00:00"));

        verify(studentService).update(existingId, studentRequestDTO);
    }


    @Test
    @DisplayName("PUT /students/{id} deve retornar 422 Unprocessable Entity quando os dados forem inválidos")
    void update_ShouldReturnUnprocessableEntity_WhenDataIsInvalid() throws Exception {

        Long existingId = 1L;

        StudentRequestDTO studentRequestDTO = new StudentRequestDTO();
        studentRequestDTO.setName("José Rodrigo");
        studentRequestDTO.setEmail("josegmail.com");
        studentRequestDTO.setCpf("");
        studentRequestDTO.setBirthDate(null);

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);

        mockMvc.perform(put("/students/{id}", existingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.error").value("Invalid fields."))
                .andExpect(jsonPath("$.message").value(containsString("Enter a valid email.")))
                .andExpect(jsonPath("$.message").value(containsString("CPF is required")))
                .andExpect(jsonPath("$.message").value(containsString("Birth date is required")))
                .andExpect(jsonPath("$.path").value("/students/" + existingId))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verifyNoInteractions(studentService);
    }


    @Test
    @DisplayName("PUT /students/{id} deve retornar 400 Bad Request quando uma regra de negócio for violada")
    void update_ShouldReturnBadRequest_WhenBusinessRuleIsViolated() throws Exception {

        Long existingId = 1L;

        StudentRequestDTO studentRequestDTO = createStudentRequest();

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);
        String errorMessage = "Student already registered with CPF: " + studentRequestDTO.getCpf();

        when(studentService.update(existingId, studentRequestDTO))
                .thenThrow(new BusinessRuleException(errorMessage));

        mockMvc.perform(put("/students/{id}", existingId)
                        .contentType(MediaType.APPLICATION_JSON).content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Business rule violation."))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/students/" + existingId));

        verify(studentService).update(existingId, studentRequestDTO);
    }


    @Test
    @DisplayName("PUT /students/{id} deve retornar 404 Not Found quando o ID não existir")
    void update_ShouldReturnNotFound_WhenIdDoesNotExist() throws Exception {

        Long existingId = 99L;

        StudentRequestDTO studentRequestDTO = createStudentRequest();

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);
        String errorMessage = "Student not found with Id " + existingId + ".";

        when(studentService.update(existingId, studentRequestDTO))
                .thenThrow(new ResourceNotFoundException(errorMessage));

        mockMvc.perform(put("/students/{id}", existingId).contentType(MediaType.APPLICATION_JSON).content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Resource not found."))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/students/" + existingId));

        verify(studentService).update(existingId, studentRequestDTO);
    }


    @Test
    @DisplayName("PATCH /students/{id} deve retornar 200 Ok quando os dados estiverem corretos.")
    void partialUpdate_ShouldReturnOk_WhenDataIsValid() throws Exception {

         StudentPatchRequestDTO studentPatchRequestDTO = new StudentPatchRequestDTO();
        studentPatchRequestDTO.setEmail("jose@gmail.com");

        Long existingId = 1L;
        StudentResponseDTO studentResponseDTO = new StudentResponseDTO();
        studentResponseDTO.setEmail("jose@gmail.com");
        studentResponseDTO.setId(existingId);

        String jsonRequest = objectMapper.writeValueAsString(studentPatchRequestDTO);

        when(studentService.partialUpdate(existingId, studentPatchRequestDTO))
                .thenReturn(studentResponseDTO);

        mockMvc.perform(patch("/students/{id}", existingId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(existingId))
                .andExpect(jsonPath("$.email").value("jose@gmail.com"));

        verify(studentService).partialUpdate(existingId, studentPatchRequestDTO);
    }

    @Test
    @DisplayName("PATCH /students/{id} deve retornar 422 Unprocessable Entity quando os dados forem inválidos.")
    void partialUpdate_ShouldReturnUnprocessableEntity_WhenDataIsInvalid() throws Exception {

        Long existingId = 1L;
        StudentPatchRequestDTO studentPatchRequestDTO = new StudentPatchRequestDTO();
        studentPatchRequestDTO.setEmail("josegmail.com");
        studentPatchRequestDTO.setCpf("12345678901");

        String jsonRequest = objectMapper.writeValueAsString(studentPatchRequestDTO);

        mockMvc.perform(patch("/students/{id}", existingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.error").value("Invalid fields."))
                .andExpect(jsonPath("$.message").value(containsString("Enter a valid email.")))
                .andExpect(jsonPath("$.message").value(containsString("Enter a valid CPF.")))
                .andExpect(jsonPath("$.path").value("/students/" + existingId))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verifyNoInteractions(studentService);
    }


    @Test
    @DisplayName("PATCH /students/{id} deve retornar 404 Not Found quando o estudante não for encontrado.")
    void partialUpdate_ShouldReturnNotFound_WhenIdDoesNotExist() throws Exception {

        Long existingId = 1L;
        StudentPatchRequestDTO studentPatchRequestDTO = new StudentPatchRequestDTO();
        studentPatchRequestDTO.setEmail("jose@gmail.com");

        String jsonRequest = objectMapper.writeValueAsString(studentPatchRequestDTO);
        String errorMessage = "Student not found with Id " + existingId + ".";

        when(studentService.partialUpdate(existingId, studentPatchRequestDTO))
                .thenThrow(new ResourceNotFoundException(errorMessage));


        mockMvc.perform(patch("/students/{id}", existingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Resource not found."))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.path").value("/students/" + existingId))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verify(studentService).partialUpdate(existingId, studentPatchRequestDTO);
    }

    @Test
    @DisplayName("PATCH /students/{id} deve retornar 400 Bad Request quando uma regra de negócio for violada.")
    void partialUpdate_ShouldReturnBadRequest_WhenBusinessRuleIsViolated() throws Exception {

        Long existingId = 1L;
        StudentPatchRequestDTO studentPatchRequestDTO = new StudentPatchRequestDTO();
        studentPatchRequestDTO.setEmail("jose@gmail.com");
        studentPatchRequestDTO.setCpf("94159870066");

        String jsonRequest = objectMapper.writeValueAsString(studentPatchRequestDTO);
        String errorMessage = "Student already registered with CPF: " + studentPatchRequestDTO.getCpf();

        when(studentService.partialUpdate(existingId, studentPatchRequestDTO))
                .thenThrow(new BusinessRuleException(errorMessage));

        mockMvc.perform(patch("/students/{id}", existingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Business rule violation."))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.path").value("/students/" + existingId))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verify(studentService).partialUpdate(existingId, studentPatchRequestDTO);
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
    private StudentResponseDTO createStudentResponse () {

        StudentResponseDTO studentResponseDTO = new StudentResponseDTO();
        studentResponseDTO.setName("José Rodrigo");
        studentResponseDTO.setEmail("jose@gmail.com");
        studentResponseDTO.setCpf("94159870066");
        studentResponseDTO.setBirthDate(LocalDate.of(2000, 5, 15));
        studentResponseDTO.setCreatedAt(LocalDateTime.of(2026, 12, 10, 10, 0));

        return studentResponseDTO;
    }
}