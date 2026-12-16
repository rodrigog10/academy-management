package com.academia.gestao.controllers;

import com.academia.gestao.exceptions.BusinessRuleException;
import com.academia.gestao.exceptions.ResourceNotFoundException;
import com.academia.gestao.requests.StudentRequestDTO;
import com.academia.gestao.responses.StudentResponseDTO;
import com.academia.gestao.services.StudentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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

        StudentResponseDTO studentResponseDTO = new StudentResponseDTO();
        studentResponseDTO.setId(existingId);
        studentResponseDTO.setName("José Rodrigo");
        studentResponseDTO.setEmail("jose@gmail.com");
        studentResponseDTO.setCpf("94159870066");
        studentResponseDTO.setBirthDate(LocalDate.of(2000, 5, 15));
        studentResponseDTO.setCreatedAt(LocalDateTime.of(2026, 12, 10, 10, 0));

        when(studentService.findById(existingId)).thenReturn(studentResponseDTO);

        mockMvc.perform(get("/students/{id}", existingId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(existingId))
                .andExpect(jsonPath("$.name").value("José Rodrigo"))
                .andExpect(jsonPath("$.email").value("jose@gmail.com"))
                .andExpect(jsonPath("$.cpf").value("38932843031"))
                .andExpect(jsonPath("$.birthDate").value("2000-05-15"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-10T10:00:00"));

        verify(studentService).findById(existingId);
    }

    @Test
    @DisplayName("GET /students/{id} deve retornar 404 Not Found quando o ID não existir")
    void findById_ShouldReturnNotFound_WhenIdDoesNotExist() throws Exception {

        Long nonExistentId = 99L;

        when(studentService.findById(nonExistentId)).thenThrow(new ResourceNotFoundException("Student not found with Id " + nonExistentId + "."));

        mockMvc.perform(get("/students/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/students/99"))
                .andExpect(jsonPath("$.timestamp").exists());

        verify(studentService).findById(nonExistentId);
    }


    @Test
    @DisplayName("GET /students deve retornar 200 OK e uma página de alunos")
    void findAll_ShouldReturnOkAndPageOfStudents() throws Exception {

        Long existingId = 1L;

        StudentResponseDTO studentResponseDTO = new StudentResponseDTO();
        studentResponseDTO.setId(existingId);
        studentResponseDTO.setName("José Rodrigo");
        studentResponseDTO.setEmail("jose@gmail.com");
        studentResponseDTO.setCpf("94159870066");
        studentResponseDTO.setBirthDate(LocalDate.of(2000, 5, 15));
        studentResponseDTO.setCreatedAt(LocalDateTime.of(2026, 12, 10, 10, 0));

        Page<StudentResponseDTO> studentPage = new PageImpl<>(List.of(studentResponseDTO));

        when(studentService.findAll(any(Pageable.class))).thenReturn(studentPage);

        mockMvc.perform(get("/students")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(existingId))
                .andExpect(jsonPath("$.content[0].name").value("José Rodrigo"))
                .andExpect(jsonPath("$.content[0].email").value("jose@gmail.com"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(studentService).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("POST /students deve retornar 201 Created e o JSON do aluno quando os dados forem válidos")
    void create_ShouldReturnCreatedAndStudentJson_WhenDataIsValid() throws Exception {

        StudentRequestDTO studentRequestDTO = new StudentRequestDTO();
        studentRequestDTO.setName("José Rodrigo");
        studentRequestDTO.setEmail("jose@gmail.com");
        studentRequestDTO.setCpf("94159870066");
        studentRequestDTO.setBirthDate(LocalDate.of(2000, 5, 15));

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);

        StudentResponseDTO studentResponseDTO = new StudentResponseDTO();
        studentResponseDTO.setId(1L);
        studentResponseDTO.setName("José Rodrigo");
        studentResponseDTO.setEmail("jose@gmail.com");
        studentResponseDTO.setCpf("94159870066");
        studentResponseDTO.setBirthDate(LocalDate.of(2000, 5, 15));
        studentResponseDTO.setCreatedAt(LocalDateTime.of(2026, 12, 10, 10, 0));

        when(studentService.create(studentRequestDTO)).thenReturn(studentResponseDTO);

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
        studentRequestDTO.setBirthDate(LocalDate.of(2000, 5, 15));

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/students"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

        verifyNoInteractions(studentService);
    }

    @Test
    @DisplayName("POST /students deve retornar 400 Bad Request quando uma regra de negócio for violada")
    void create_ShouldReturnBadRequest_WhenBusinessRuleIsViolated() throws Exception {
        StudentRequestDTO studentRequestDTO = new StudentRequestDTO();
        studentRequestDTO.setName("José Rodrigo");
        studentRequestDTO.setEmail("jose@gmail.com");
        studentRequestDTO.setCpf("94159870066");
        studentRequestDTO.setBirthDate(LocalDate.of(2000, 5, 15));

        String jsonRequest = objectMapper.writeValueAsString(studentRequestDTO);
        String errorMessage = "Student already registered with CPF: " + studentRequestDTO.getCpf();

        when(studentService.create(studentRequestDTO)).thenThrow(new BusinessRuleException(errorMessage));

        mockMvc.perform(post("/students").contentType(MediaType.APPLICATION_JSON).content(jsonRequest))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(errorMessage))
                .andExpect(jsonPath("$.path").value("/students"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());

            verify(studentService).create(studentRequestDTO);
    }

}