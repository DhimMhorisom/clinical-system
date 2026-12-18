package com.clinicalsystem.api.patient;

import com.clinicalsystem.api.exception.AlreadyExistingException;
import com.clinicalsystem.api.exception.NotFoundException;
import com.clinicalsystem.api.patient.dto.PatientRequestDTO;
import com.clinicalsystem.api.patient.dto.PatientResponseDTO;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;


@WebMvcTest(PatientController.class)
public class PatientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PatientService patientService;

    @Test
    void shouldReturnPageOfPatients() throws Exception {

        // Arrange
        PatientResponseDTO onePatient = new PatientResponseDTO(
                1L, "Walter Withe", "52998224725"
        );
        PatientResponseDTO twoPatient = new PatientResponseDTO(
                2L, "Jesse Pinkman", "28587268686"
        );

        Page<PatientResponseDTO> page = new PageImpl<>(List.of(onePatient, twoPatient));

        when(patientService.findAll(any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Walter Withe"))
                .andExpect(jsonPath("$.content[1].name").value("Jesse Pinkman"))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void shouldReturnPatientWhenIdExists() throws Exception {

        // Arrange
        Long id = 1L;

        PatientResponseDTO patient = new PatientResponseDTO(
                id, "Walter Withe", "52998224725"
        );

        when(patientService.findById(id))
                .thenReturn(patient);

        // Act + Assert
        mockMvc.perform(get("/api/patients/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Walter Withe"));
    }

    @Test
    void shouldReturn404WhenPatientNotFound() throws Exception {

        // Arrange
        Long id = 99L;

        when(patientService.findById(id))
                .thenThrow(new NotFoundException("Patient not found."));

        // Act + Assert
        mockMvc.perform(get("/api/patients/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Patient not found."));
    }

    @Test
    void shouldReturn201WhenPatientIsCreated() throws Exception {

        // Arrange
        Long id = 1L;

        String json = """
                {
                    "name":"Walter Withe",
                    "cpf": "52998224725"
                }
                """;

        PatientResponseDTO response = new PatientResponseDTO(
                id, "Walter Withe", "52998224725"
        );

        when(patientService.create(any()))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Walter Withe"))
                .andExpect(jsonPath("$.cpf").value("52998224725"));

        ArgumentCaptor<PatientRequestDTO> captor =
                ArgumentCaptor.forClass(PatientRequestDTO.class);

        verify(patientService).create(captor.capture());

        assertEquals("Walter Withe", captor.getValue().getName());
        assertEquals("52998224725", captor.getValue().getCpf());
    }

    @Test
    void shouldReturn400WhenNameIsBlank() throws Exception {

        // Arrange

        String json = """
                {
                    "name":"",
                    "cpf": "52998224725"
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("name"))
                .andExpect(jsonPath("$[0].message").value("Name is required."));

        verifyNoInteractions(patientService);
    }

    @Test
    void shouldReturn400WhenCpfIsInvalid() throws Exception {

        // Arrange
        String json = """
                {
                    "name":"Walter Withe",
                    "cpf": "2581As"
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("cpf"))
                .andExpect(jsonPath("$[0].message").value("Invalid CPF."));

        verifyNoInteractions(patientService);
    }

    @Test
    void shouldReturn409WhenCpfAlreadyExists() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "Walter Withe",
                    "cpf": "52998224725"
                }
                """;

        when(patientService.create(any()))
                .thenThrow(new AlreadyExistingException("Patient with this CPF already exists."));

        // Act + Assert
        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Patient with this CPF already exists."));
    }

    @Test
    void shouldReturn200WhenPatientIsUpdated() throws Exception {

        // Arrange
        Long id = 1L;

        String json = """
                {
                    "name": "Walter Withe",
                    "cpf": "52998224725"
                }
                """;

        PatientResponseDTO response = new PatientResponseDTO(
                id, "Walter Withe", "52998224725"
        );

        when(patientService.update(any(), eq(id)))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/patients/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Walter Withe"))
                .andExpect(jsonPath("$.cpf").value("52998224725"));

        ArgumentCaptor<PatientRequestDTO> captor =
                ArgumentCaptor.forClass(PatientRequestDTO.class);

        verify(patientService).update(captor.capture(), eq(id));

        assertEquals("Walter Withe", captor.getValue().getName());
        assertEquals("52998224725", captor.getValue().getCpf());
    }

    @Test
    void shouldReturn409WhenUpdatingToExistingCpf() throws Exception {

        // Arrange
        Long id = 1L;

        String json = """
                {
                    "name": "Walter Withe",
                    "cpf": "52998224725"
                }
                """;

        when(patientService.update(any(), eq(id)))
                .thenThrow(new AlreadyExistingException("Patient with this CPF already exists."));

        // Act + Assert
        mockMvc.perform(put("/api/patients/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Patient with this CPF already exists."));
    }

    @Test
    void shouldReturn404WhenUpdatingNonexistentPatient() throws Exception{

        // Arrange
        Long id = 1L;

        String json = """
                {
                    "name": "Walter Withe",
                    "cpf": "52998224725"
                }
                """;

        when(patientService.update(any(), eq(id)))
                .thenThrow(new NotFoundException("Patient not found."));

        // Act + Assert
        mockMvc.perform(put("/api/patients/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Patient not found."));
    }

    @Test
    void shouldReturn204WhenPatientIsDeleted() throws Exception {

        // Arrange
        Long id = 1L;

        doNothing().when(patientService).delete(id);

        // Act + Assert
        mockMvc.perform(delete("/api/patients/{id}", id))
                .andExpect(status().isNoContent());

        verify(patientService).delete(id);
    }

    @Test
    void shouldReturn404WhenDeletingNonexistentPatient() throws Exception {

        // Arrange
        Long id = 99L;

        doThrow(new NotFoundException("Patient not found."))
                .when(patientService).delete(id);

        // Act + Assert
        mockMvc.perform(delete("/api/patients/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Patient not found."));
    }

    @Test
    void shouldReturn400WhenUpdatingWithInvalidCpf() throws Exception {

        Long id = 1L;

        // Arrange
        String json = """
                {
                    "name":"Walter Withe",
                    "cpf": "2581As"
                }
                """;

        // Act + Assert
        mockMvc.perform(put("/api/patients/{id}" , id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("cpf"))
                .andExpect(jsonPath("$[0].message").value("Invalid CPF."));

        verifyNoInteractions(patientService);
    }
}
