package com.academia.gestao.controllers;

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
        //arrange
        Long existingId = 1L;

        StudentResponseDTO responseDTO = new StudentResponseDTO();
        responseDTO.setId(existingId);
        responseDTO.setName("José Rodrigo");
        responseDTO.setEmail("jose@email.com");
        responseDTO.setCpf("12345678901");
        responseDTO.setBirthDate(LocalDate.of(2000, 5, 15));
        responseDTO.setCreatedAt(LocalDateTime.of(2026, 12, 10, 10, 0));

        when(studentService.findById(existingId)).thenReturn(responseDTO);

        // act & assert
        mockMvc.perform(get("/students/{id}", existingId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(existingId))
                .andExpect(jsonPath("$.name").value("José Rodrigo"))
                .andExpect(jsonPath("$.email").value("jose@email.com"))
                .andExpect(jsonPath("$.cpf").value("12345678901"))
                .andExpect(jsonPath("$.birthDate").value("2000-05-15"));

        verify(studentService).findById(existingId);
    }
}