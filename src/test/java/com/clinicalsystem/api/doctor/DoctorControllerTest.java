package com.clinicalsystem.api.doctor;

import com.clinicalsystem.api.doctor.dto.DoctorRequestDTO;
import com.clinicalsystem.api.doctor.dto.DoctorResponseDTO;
import com.clinicalsystem.api.exception.AlreadyExistingException;
import com.clinicalsystem.api.exception.NotFoundException;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoctorController.class)
public class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DoctorService doctorService;


    @Test
    void shouldReturnPageOfDoctors() throws Exception {

        // Arrange
        DoctorResponseDTO primaryDoctor = new DoctorResponseDTO(
                1L, "Arthur Morgan", "123456", "SP", 1L, "Cardiology"
        );

        DoctorResponseDTO secondaryDoctor = new DoctorResponseDTO(
                2L, "Ramón Valdés", "234567", "MG", 2L, "Dermatology"
        );

        Page<DoctorResponseDTO> page = new PageImpl<>(List.of(primaryDoctor, secondaryDoctor));

        when(doctorService.findAll(isNull(), any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Arthur Morgan"))
                .andExpect(jsonPath("$.content[1].name").value("Ramón Valdés"))
                .andExpect(jsonPath("$.content[0].specialty").value("Cardiology"))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void shouldReturnPageOfDoctorsFilteredBySpecialty() throws Exception {

        // Arrange
        Long specialtyId = 1L;

        DoctorResponseDTO primaryDoctor = new DoctorResponseDTO(
                1L, "Arthur Morgan", "123456", "SP", specialtyId, "Cardiology"
        );

        DoctorResponseDTO secondaryDoctor = new DoctorResponseDTO(
                2L, "Sadie Adler", "345678", "RJ", specialtyId, "Cardiology"
        );

        Page<DoctorResponseDTO> page = new PageImpl<>(List.of(primaryDoctor, secondaryDoctor));

        when(doctorService.findAll(eq(specialtyId), any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/doctors")
                        .param("specialtyId", String.valueOf(specialtyId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].specialtyId").value(specialtyId))
                .andExpect(jsonPath("$.content[1].specialty").value("Cardiology"));

        verify(doctorService).findAll(eq(specialtyId), any(Pageable.class));
    }

    @Test
    void shouldReturn404WhenFilteringBySpecialtyThatDoesNotExist() throws Exception {

        // Arrange
        Long specialtyId = 99L;

        when(doctorService.findAll(eq(specialtyId), any(Pageable.class)))
                .thenThrow(new NotFoundException("Specialty not found."));

        // Act + Assert
        mockMvc.perform(get("/api/doctors")
                        .param("specialtyId", String.valueOf(specialtyId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialty not found."));
    }

    @Test
    void shouldPassPaginationParametersToService() throws Exception {

        // Arrange
        Page<DoctorResponseDTO> page = new PageImpl<>(List.of());

        when(doctorService.findAll(isNull(), any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/doctors")
                        .param("page", "1")
                        .param("size", "5"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

        verify(doctorService).findAll(isNull(), captor.capture());

        assertEquals(1, captor.getValue().getPageNumber());
        assertEquals(5, captor.getValue().getPageSize());
    }

    @Test
    void shouldReturnEmptyPageWhenNoDoctorsExist() throws Exception {

        // Arrange
        Page<DoctorResponseDTO> page = new PageImpl<>(List.of());

        when(doctorService.findAll(isNull(), any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(0));
    }

    @Test
    void shouldReturnDoctorWhenIdExists() throws Exception {

        // Arrange
        Long doctorId = 1L;
        Long specialtyId = 1L;

        DoctorResponseDTO doctor = new DoctorResponseDTO(
                doctorId, "Arthur Morgan", "123456", "SP", specialtyId, "Cardiology"
        );

        when(doctorService.findById(doctorId))
                .thenReturn(doctor);

        // Act + Assert
        mockMvc.perform(get("/api/doctors/{id}", doctorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(doctorId))
                .andExpect(jsonPath("$.name").value("Arthur Morgan"))
                .andExpect(jsonPath("$.crm").value("123456"))
                .andExpect(jsonPath("$.crmUf").value("SP"))
                .andExpect(jsonPath("$.specialtyId").value(specialtyId))
                .andExpect(jsonPath("$.specialty").value("Cardiology"));
    }

    @Test
    void shouldReturn404WhenDoctorNotFound() throws Exception {

        // Arrange
        Long doctorId = 99L;

        when(doctorService.findById(doctorId))
                .thenThrow(new NotFoundException("Doctor not found."));

        // Act + Assert
        mockMvc.perform(get("/api/doctors/{id}", doctorId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Doctor not found."));

    }

    @Test
    void shouldReturn201WhenDoctorIsCreated() throws Exception {

        // Arrange
        Long doctorId = 1L;
        Long specialtyId = 1L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": %d
                }
                """.formatted(specialtyId);

        DoctorResponseDTO response = new DoctorResponseDTO(
                doctorId, "Arthur Morgan", "123456", "SP", specialtyId, "Cardiology"

        );

        when(doctorService.create(any()))
                .thenReturn(response);

        //Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(doctorId))
                .andExpect(jsonPath("$.name").value("Arthur Morgan"))
                .andExpect(jsonPath("$.crm").value("123456"))
                .andExpect(jsonPath("$.crmUf").value("SP"))
                .andExpect(jsonPath("$.specialtyId").value(specialtyId))
                .andExpect(jsonPath("$.specialty").value("Cardiology"));

        ArgumentCaptor<DoctorRequestDTO> captor =
                ArgumentCaptor.forClass(DoctorRequestDTO.class);

        verify(doctorService).create(captor.capture());

        assertEquals("Arthur Morgan", captor.getValue().getName());
        assertEquals("123456", captor.getValue().getCrm());
        assertEquals("SP", captor.getValue().getCrmUf());
        assertEquals(specialtyId, captor.getValue().getSpecialtyId());
    }

    @Test
    void shouldReturn400WhenNameIsBlank() throws Exception {

        // Arrange
        String json = """
                {
                    "name": " ",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("name"))
                .andExpect(jsonPath("$[0].message").value("Name is required."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn400WhenCrmUfIsInvalid() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "XX",
                    "specialtyId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("crmUf"))
                .andExpect(jsonPath("$[0].message").value("Invalid Brazilian state."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn400WhenSpecialtyIdIsMissing() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP"
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("specialtyId"))
                .andExpect(jsonPath("$[0].message").value("The specialty ID is mandatory."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn400WhenCrmIsBlank() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": " ",
                    "crmUf" : "SP",
                    "specialtyId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("crm"))
                .andExpect(jsonPath("$[0].message").value("CRM is required."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn400WhenCrmExceedsMaxLength() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456789012345678901",
                    "crmUf": "SP",
                    "specialtyId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("crm"))
                .andExpect(jsonPath("$[0].message").value("CRM must have a maximum of 20 characters."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn409WhenCrmAlreadyExists() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": 1
                }
                """;

        when(doctorService.create(any()))
                .thenThrow(new AlreadyExistingException("Doctor with this CRM and UF already exists."));

        // Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Doctor with this CRM and UF already exists."));
    }

    @Test
    void shouldReturn404WhenCreatingWithNonexistentSpecialty() throws Exception {

        // Arrange
        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": 99
                }
                """;

        when(doctorService.create(any()))
                .thenThrow(new NotFoundException("Specialty not found."));

        // Act + Assert
        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialty not found."));

    }

    @Test
    void shouldReturn200WhenDoctorIsUpdated() throws Exception {

        // Arrange
        Long doctorId = 1L;
        Long specialtyId = 1L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": %d
                }
                """.formatted(specialtyId);

        DoctorResponseDTO response = new DoctorResponseDTO(
                doctorId, "Arthur Morgan", "123456", "SP", specialtyId, "Cardiology"

        );

        when(doctorService.update(any(), eq(doctorId)))
                .thenReturn(response);


        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(doctorId))
                .andExpect(jsonPath("$.name").value("Arthur Morgan"))
                .andExpect(jsonPath("$.crm").value("123456"))
                .andExpect(jsonPath("$.crmUf").value("SP"))
                .andExpect(jsonPath("$.specialtyId").value(specialtyId))
                .andExpect(jsonPath("$.specialty").value("Cardiology"));

        ArgumentCaptor<DoctorRequestDTO> captor =
                ArgumentCaptor.forClass(DoctorRequestDTO.class);

        verify(doctorService).update(captor.capture(), eq(doctorId));

        assertEquals("Arthur Morgan", captor.getValue().getName());
        assertEquals("123456", captor.getValue().getCrm());
        assertEquals("SP", captor.getValue().getCrmUf());
        assertEquals(specialtyId, captor.getValue().getSpecialtyId());
    }

    @Test
    void shouldReturn409WhenUpdatingToExistingCrm() throws Exception {

        // Arrange
        Long doctorId = 1L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": 1
                }
                """;

        when(doctorService.update(any(), eq(doctorId)))
                .thenThrow(new AlreadyExistingException("Doctor with this CRM and UF already exists."));

        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Doctor with this CRM and UF already exists."));
    }

    @Test
    void shouldReturn404WhenUpdatingNonexistentDoctor() throws Exception {

        // Arrange
        Long doctorId = 99L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": 1
                }
                """;

        when(doctorService.update(any(), eq(doctorId)))
                .thenThrow(new NotFoundException("Doctor not found."));

        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Doctor not found."));
    }

    @Test
    void shouldReturn404WhenUpdatingWithNonexistentSpecialty() throws Exception {

        // Arrange
        Long doctorId = 1L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "SP",
                    "specialtyId": 99
                }
                """;

        when(doctorService.update(any(), eq(doctorId)))
                .thenThrow(new NotFoundException("Specialty not found."));

        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Specialty not found."));
    }

    @Test
    void shouldReturn400WhenUpdatingWithInvalidCrmUf() throws Exception {

        // Arrange
        Long doctorId = 1L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf" : "XX",
                    "specialtyId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("crmUf"))
                .andExpect(jsonPath("$[0].message").value("Invalid Brazilian state."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn400WhenUpdatingWithBlankName() throws Exception {

        // Arrange
        Long doctorId = 1L;

        String json = """
                {
                    "name": " ",
                    "crm": "123456",
                    "crmUf": "SP",
                    "specialtyId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("name"))
                .andExpect(jsonPath("$[0].message").value("Name is required."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn400WhenUpdatingWithMissingSpecialtyId() throws Exception {

        // Arrange
        Long doctorId = 1L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": "123456",
                    "crmUf": "SP"
                }
                """;

        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("specialtyId"))
                .andExpect(jsonPath("$[0].message").value("The specialty ID is mandatory."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn400WhenUpdatingWithBlankCrm() throws Exception {

        // Arrange
        Long doctorId = 1L;

        String json = """
                {
                    "name": "Arthur Morgan",
                    "crm": " ",
                    "crmUf": "SP",
                    "specialtyId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(put("/api/doctors/{id}", doctorId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("crm"))
                .andExpect(jsonPath("$[0].message").value("CRM is required."));

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldReturn204WhenDoctorIsDeleted() throws Exception {

        // Arrange
        Long doctorId = 1L;

        doNothing().when(doctorService).delete(doctorId);

        // Act + Assert
        mockMvc.perform(delete("/api/doctors/{id}", doctorId))
                .andExpect(status().isNoContent());

        verify(doctorService).delete(doctorId);
    }

    @Test
    void shouldReturn404WhenDeletingNonexistentDoctor() throws Exception {

        // Arrange
        Long doctorId = 99L;

        doThrow(new NotFoundException("Doctor not found."))
                .when(doctorService).delete(doctorId);

        // Act + Assert
        mockMvc.perform(delete("/api/doctors/{id}", doctorId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Doctor not found."));
    }


}
