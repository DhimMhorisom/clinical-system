package com.clinicalsystem.api.specialty;

import com.clinicalsystem.api.exception.NotFoundException;
import com.clinicalsystem.api.specialty.dto.SpecialtyRequestDTO;
import com.clinicalsystem.api.specialty.dto.SpecialtyResponseDTO;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@WebMvcTest(SpecialtyController.class)
public class SpecialtyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SpecialtyService specialtyService;


    @Test
    void shouldReturnPageOfSpecialties() throws Exception {

        // Arrange
        SpecialtyResponseDTO cardiology = new SpecialtyResponseDTO(
                1L, "Cardiology", "Heart and blood vessel care");
        SpecialtyResponseDTO neurology = new SpecialtyResponseDTO(
                2L, "Neurology", "Nervous system care");

        Page<SpecialtyResponseDTO> page = new PageImpl<>(List.of(cardiology, neurology));

        when(specialtyService.findAll(any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/specialties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Cardiology"))
                .andExpect(jsonPath("$.content[1].name").value("Neurology"))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void shouldReturnSpecialtyWhenIdExists() throws Exception {

        Long id = 1L;

        // Arrange
        SpecialtyResponseDTO response = new SpecialtyResponseDTO(
                id, "Cardiology", "Heart and blood vessel care");

        when(specialtyService.findById(id))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(get("/api/specialties/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Cardiology"));
    }

    @Test
    void shouldReturn404WhenSpecialtyNotFound() throws Exception {

        // Arrange
        Long id = 99L;

        when(specialtyService.findById(id))
                .thenThrow(new NotFoundException("Specialty not found."));

        // Act + Assert
        mockMvc.perform(get("/api/specialties/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialty not found."));

    }


    @Test
    void shouldReturn400WhenNameIsBlank() throws Exception {

        // Arrange
        String json = """
                {
                    "name":"",
                    "description": "Heart and blood vessel care"
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/specialties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("name"))
                .andExpect(jsonPath("$[0].message").value("Name is required."));

        verifyNoInteractions(specialtyService);
    }

    @Test
    void shouldReturn201WhenSpecialtyIsCreated() throws Exception {

        Long id = 1L;

        // Arrange
        String json = """
                {
                    "name":"Cardiology",
                    "description": "Heart and blood vessel care"
                }
                """;

        SpecialtyResponseDTO response = new SpecialtyResponseDTO(
                id, "Cardiology", "Heart and blood vessel care");

        when(specialtyService.create(any()))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/specialties")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Cardiology"))
                .andExpect(jsonPath("$.description").value("Heart and blood vessel care"));

        ArgumentCaptor<SpecialtyRequestDTO> captor =
                ArgumentCaptor.forClass(SpecialtyRequestDTO.class);

        verify(specialtyService).create(captor.capture());

        assertEquals("Cardiology", captor.getValue().getName());
        assertEquals("Heart and blood vessel care", captor.getValue().getDescription());
    }

    @Test
    void shouldReturn200WhenSpecialtyIsUpdated() throws Exception {

        Long id = 1L;

        // Arrange
        String json = """
                {
                    "name":"Neurology",
                    "description": "Nervous system care"
                }
                """;

        SpecialtyResponseDTO response = new SpecialtyResponseDTO(
                id, "Neurology", "Nervous system care");

        when(specialtyService.update(any(), eq(id)))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/specialties/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Neurology"))
                .andExpect(jsonPath("$.description").value("Nervous system care"));

        ArgumentCaptor<SpecialtyRequestDTO> captor =
                ArgumentCaptor.forClass(SpecialtyRequestDTO.class);

        verify(specialtyService).update(captor.capture(), eq(id));

        assertEquals("Neurology", captor.getValue().getName());
        assertEquals("Nervous system care", captor.getValue().getDescription());
    }

    @Test
    void shouldReturn400WhenUpdateNameIsBlank() throws Exception {

        Long id = 1L;

        // Arrange
        String json = """
                {
                    "name":"",
                    "description": "Nervous system care"
                }
                """;

        // Act + Assert
        mockMvc.perform(put("/api/specialties/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("name"))
                .andExpect(jsonPath("$[0].message").value("Name is required."));

        verifyNoInteractions(specialtyService);

    }

    @Test
    void shouldReturn404WhenUpdatingNonexistentSpecialty() throws Exception {

        Long id = 99L;

        // Arrange
        String json = """
                {
                    "name":"Pediatrician",
                    "description": "A doctor specializing in the medical care of infants, children, and adolescents"
                }
                """;

        when(specialtyService.update(any(), eq(id)))
                .thenThrow(new NotFoundException("Specialty not found."));

        // Act + Assert
        mockMvc.perform(put("/api/specialties/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialty not found."));
    }

    @Test
    void shouldReturn204WhenSpecialtyIsDeleted() throws Exception {

        Long id = 1L;

        // Arrange
        doNothing().when(specialtyService).delete(id);

        // Act + Assert
        mockMvc.perform(delete("/api/specialties/{id}", id))
                .andExpect(status().isNoContent());

        verify(specialtyService).delete(id);
    }

    @Test
    void shouldReturn404WhenDeletingNonexistentSpecialty() throws Exception {

        Long id = 99L;

        // Arrange
        doThrow(new NotFoundException("Specialty not found."))
                .when(specialtyService).delete(id);

        // Act + Assert
        mockMvc.perform(delete("/api/specialties/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialty not found."));
    }
}
