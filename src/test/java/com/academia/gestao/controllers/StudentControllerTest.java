package com.academia.gestao.controllers;

import com.academia.gestao.exceptions.ResourceNotFoundException;
import com.academia.gestao.responses.StudentResponseDTO;
import com.academia.gestao.services.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)

class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @Test
    @DisplayName("GET /students/{id} deve retornar 200 OK e o JSON do aluno quando o ID existir")
    void findById_ShouldReturnOkAndStudentJson_WhenIdExists() throws Exception {

        Long existingId = 1L;

        StudentResponseDTO responseDTO = new StudentResponseDTO();
        responseDTO.setId(existingId);
        responseDTO.setName("José Rodrigo");
        responseDTO.setEmail("jose@gmail.com");
        responseDTO.setCpf("38932843031");
        responseDTO.setBirthDate(LocalDate.of(2000, 5, 15));
        responseDTO.setCreatedAt(LocalDateTime.of(2026, 12, 10, 10, 0));

        when(studentService.findById(existingId)).thenReturn(responseDTO);

        mockMvc.perform(get("/students/{id}", existingId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(existingId))
                .andExpect(jsonPath("$.name").value("José Rodrigo"))
                .andExpect(jsonPath("$.email").value("jose@gmail.com"))
                .andExpect(jsonPath("$.cpf").value("38932843031"))
                .andExpect(jsonPath("$.birthDate").value("2000-05-15")).andExpect(jsonPath("$.createdAt").value("2026-12-10T10:00:00"));
        verify(studentService).findById(existingId);
    }

    @Test
    @DisplayName("GET /students/{id} deve retornar 404 Not Found quando o ID não existir")
    void findById_ShouldReturnNotFound_WhenIdDoesNotExist() throws Exception {

        Long nonExistentId = 99L;

        when(studentService.findById(nonExistentId)).thenThrow(new ResourceNotFoundException("Student not found with Id " + nonExistentId + "."));

        mockMvc.perform(get("/students/{id}", nonExistentId))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/students/99")).andExpect(jsonPath("$.timestamp").exists());

        verify(studentService).findById(nonExistentId);
    }
}