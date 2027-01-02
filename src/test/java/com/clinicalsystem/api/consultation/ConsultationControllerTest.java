package com.clinicalsystem.api.consultation;

import com.clinicalsystem.api.consultation.dto.ConsultationRequestDTO;
import com.clinicalsystem.api.consultation.dto.ConsultationResponseDTO;
import com.clinicalsystem.api.consultation.dto.ConsultationUpdateRequestDTO;
import com.clinicalsystem.api.exception.BadRequestException;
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

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConsultationController.class)
public class ConsultationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultationService consultationService;

    @Test
    void shouldReturnPageOfConsultations() throws Exception {

        // Arrange
        ConsultationResponseDTO first = new ConsultationResponseDTO(
                1L, LocalDateTime.of(2027, 1, 10, 14, 30, 15),
                "Arthur Morgan", "Walter White", ConsultationStatus.SCHEDULED
        );

        ConsultationResponseDTO second = new ConsultationResponseDTO(
                2L, LocalDateTime.of(2027, 1, 11, 9, 0, 15),
                "Sadie Adler", "Jesse Pinkman", ConsultationStatus.COMPLETED
        );

        Page<ConsultationResponseDTO> page = new PageImpl<>(List.of(first, second));

        when(consultationService.findAll(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/consultations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].doctorName").value("Arthur Morgan"))
                .andExpect(jsonPath("$.content[0].status").value("SCHEDULED"))
                .andExpect(jsonPath("$.content[1].patientName").value("Jesse Pinkman"))
                .andExpect(jsonPath("$.content[1].status").value("COMPLETED"));
    }

    @Test
    void shouldReturnPageOfConsultationsFilteredByPatient() throws Exception {

        // Arrange
        Long patientId = 1L;

        ConsultationResponseDTO consultation = new ConsultationResponseDTO(
                1L, LocalDateTime.of(2027, 1, 10, 14, 30, 15),
                "Arthur Morgan", "Walter White", ConsultationStatus.SCHEDULED
        );

        Page<ConsultationResponseDTO> page = new PageImpl<>(List.of(consultation));

        when(consultationService.findAll(eq(patientId), isNull(), any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/consultations")
                        .param("patientId", String.valueOf(patientId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].patientName").value("Walter White"));

        verify(consultationService).findAll(eq(patientId), isNull(), any(Pageable.class));
    }

    @Test
    void shouldReturnPageOfConsultationsFilteredByDoctor() throws Exception {

        // Arrange
        Long doctorId = 1L;

        ConsultationResponseDTO consultation = new ConsultationResponseDTO(
                1L, LocalDateTime.of(2027, 1, 10, 14, 30, 15),
                "Arthur Morgan", "Walter White", ConsultationStatus.SCHEDULED
        );

        Page<ConsultationResponseDTO> page = new PageImpl<>(List.of(consultation));

        when(consultationService.findAll(isNull(), eq(doctorId), any(Pageable.class)))
                .thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/api/consultations")
                        .param("doctorId", String.valueOf(doctorId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].doctorName").value("Arthur Morgan"));

        verify(consultationService).findAll(isNull(), eq(doctorId), any(Pageable.class));
    }

    @Test
    void shouldReturn400WhenFilteringByPatientAndDoctorTogether() throws Exception {

        // Arrange
        Long patientId = 1L;
        Long doctorId = 1L;

        when(consultationService.findAll(eq(patientId), eq(doctorId), any(Pageable.class)))
                .thenThrow(new BadRequestException("Use only one filter at a time."));

        // Act + Assert
        mockMvc.perform(get("/api/consultations")
                        .param("patientId", String.valueOf(patientId))
                        .param("doctorId", String.valueOf(doctorId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Use only one filter at a time."));
    }

    @Test
    void shouldReturn404WhenFilteringByNonexistentPatient() throws Exception {

        // Arrange
        Long patientId = 99L;

        when(consultationService.findAll(eq(patientId), isNull(), any(Pageable.class)))
                .thenThrow(new NotFoundException("Patient not found."));

        // Act + Assert
        mockMvc.perform(get("/api/consultations")
                        .param("patientId", String.valueOf(patientId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Patient not found."));
    }

    @Test
    void shouldReturn404WhenFilteringByNonexistentDoctor() throws Exception {

        // Arrange
        Long doctorId = 99L;

        when(consultationService.findAll(isNull(), eq(doctorId), any(Pageable.class)))
                .thenThrow(new NotFoundException("Doctor not found."));

        // Act + Assert
        mockMvc.perform(get("/api/consultations")
                        .param("doctorId", String.valueOf(doctorId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Doctor not found."));
    }

    @Test
    void shouldReturnConsultationWhenIdExists() throws Exception {

        // Arrange
        Long consultationId = 1L;

        ConsultationResponseDTO consultation = new ConsultationResponseDTO(
                consultationId, LocalDateTime.of(2027, 1, 10, 14, 30, 15),
                "Arthur Morgan", "Walter White", ConsultationStatus.SCHEDULED
        );

        when(consultationService.findById(consultationId))
                .thenReturn(consultation);

        // Act + Assert
        mockMvc.perform(get("/api/consultations/{id}", consultationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(consultationId))
                .andExpect(jsonPath("$.doctorName").value("Arthur Morgan"))
                .andExpect(jsonPath("$.patientName").value("Walter White"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void shouldReturn404WhenConsultationNotFound() throws Exception {

        // Arrange
        Long consultationId = 99L;

        when(consultationService.findById(consultationId))
                .thenThrow(new NotFoundException("Consultation not found."));

        // Act + Assert
        mockMvc.perform(get("/api/consultations/{id}", consultationId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Consultation not found."));
    }

    @Test
    void shouldReturn201WhenConsultationIsCreated() throws Exception {

        // Arrange
        Long consultationId = 1L;
        Long doctorId = 1L;
        Long patientId = 1L;
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "doctorId": %d,
                    "patientId": %d
                }
                """.formatted(futureDate, doctorId, patientId);

        ConsultationResponseDTO response = new ConsultationResponseDTO(
                consultationId, futureDate,
                "Arthur Morgan", "Walter White", ConsultationStatus.SCHEDULED
        );

        when(consultationService.create(any()))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(consultationId))
                .andExpect(jsonPath("$.doctorName").value("Arthur Morgan"))
                .andExpect(jsonPath("$.patientName").value("Walter White"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));

        ArgumentCaptor<ConsultationRequestDTO> captor =
                ArgumentCaptor.forClass(ConsultationRequestDTO.class);

        verify(consultationService).create(captor.capture());

        assertEquals(futureDate, captor.getValue().getConsultationDate());
        assertEquals(doctorId, captor.getValue().getDoctorId());
        assertEquals(patientId, captor.getValue().getPatientId());
    }

    @Test
    void shouldReturn400WhenConsultationDateIsMissing() throws Exception {

        // Arrange
        String json = """
                {
                    "doctorId": 1,
                    "patientId": 1
                }
                """;

        // Act + Assert
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("consultationDate"))
                .andExpect(jsonPath("$[0].message").value("The date and time of the appointment are mandatory."));

        verifyNoInteractions(consultationService);
    }

    @Test
    void shouldReturn400WhenConsultationDateIsInThePast() throws Exception {

        // Arrange
        LocalDateTime pastDate = LocalDateTime.now().minusDays(1).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "doctorId": 1,
                    "patientId": 1
                }
                """.formatted(pastDate);

        // Act + Assert
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("consultationDate"))
                .andExpect(jsonPath("$[0].message").value("The appointment date must be in the future."));

        verifyNoInteractions(consultationService);
    }

    @Test
    void shouldReturn400WhenDoctorIdIsMissing() throws Exception {

        // Arrange
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "patientId": 1
                }
                """.formatted(futureDate);

        // Act + Assert
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("doctorId"))
                .andExpect(jsonPath("$[0].message").value("The doctor's ID is mandatory."));

        verifyNoInteractions(consultationService);
    }

    @Test
    void shouldReturn400WhenPatientIdIsMissing() throws Exception {

        // Arrange
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "doctorId": 1
                }
                """.formatted(futureDate);

        // Act + Assert
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("patientId"))
                .andExpect(jsonPath("$[0].message").value("The patient ID is mandatory."));

        verifyNoInteractions(consultationService);
    }

    @Test
    void shouldReturn404WhenCreatingWithNonexistentDoctor() throws Exception {

        // Arrange
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "doctorId": 99,
                    "patientId": 1
                }
                """.formatted(futureDate);

        when(consultationService.create(any()))
                .thenThrow(new NotFoundException("Doctor not found."));

        // Act + Assert
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Doctor not found."));
    }

    @Test
    void shouldReturn404WhenCreatingWithNonexistentPatient() throws Exception {

        // Arrange
        LocalDateTime futureDate = LocalDateTime.now().plusDays(1).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "doctorId": 1,
                    "patientId": 99
                }
                """.formatted(futureDate);

        when(consultationService.create(any()))
                .thenThrow(new NotFoundException("Patient not found."));

        // Act + Assert
        mockMvc.perform(post("/api/consultations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Patient not found."));
    }

    @Test
    void shouldReturn200WhenConsultationIsUpdated() throws Exception {

        // Arrange
        Long consultationId = 1L;
        Long doctorId = 2L;
        LocalDateTime newDate = LocalDateTime.now().plusDays(3).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "status": "SCHEDULED",
                    "doctorId": %d
                }
                """.formatted(newDate, doctorId);

        ConsultationResponseDTO response = new ConsultationResponseDTO(
                consultationId, newDate,
                "Sadie Adler", "Walter White", ConsultationStatus.SCHEDULED
        );

        when(consultationService.update(any(), eq(consultationId)))
                .thenReturn(response);

        // Act + Assert
        mockMvc.perform(put("/api/consultations/{id}", consultationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(consultationId))
                .andExpect(jsonPath("$.doctorName").value("Sadie Adler"))
                .andExpect(jsonPath("$.patientName").value("Walter White"))
                .andExpect(jsonPath("$.status").value("SCHEDULED"));

        ArgumentCaptor<ConsultationUpdateRequestDTO> captor =
                ArgumentCaptor.forClass(ConsultationUpdateRequestDTO.class);

        verify(consultationService).update(captor.capture(), eq(consultationId));

        assertEquals(newDate, captor.getValue().getConsultationDate());
        assertEquals(ConsultationStatus.SCHEDULED, captor.getValue().getStatus());
        assertEquals(doctorId, captor.getValue().getDoctorId());
    }

    @Test
    void shouldReturn400WhenUpdatingWithMissingStatus() throws Exception {

        // Arrange
        Long consultationId = 1L;
        LocalDateTime newDate = LocalDateTime.now().plusDays(3).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "doctorId": 1
                }
                """.formatted(newDate);

        // Act + Assert
        mockMvc.perform(put("/api/consultations/{id}", consultationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("status"))
                .andExpect(jsonPath("$[0].message").value("The status is mandatory."));

        verifyNoInteractions(consultationService);
    }

    @Test
    void shouldReturn400WhenUpdatingWithMissingDoctorId() throws Exception {

        // Arrange
        Long consultationId = 1L;
        LocalDateTime newDate = LocalDateTime.now().plusDays(3).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "status": "SCHEDULED"
                }
                """.formatted(newDate);

        // Act + Assert
        mockMvc.perform(put("/api/consultations/{id}", consultationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].field").value("doctorId"))
                .andExpect(jsonPath("$[0].message").value("The doctor's ID is mandatory."));

        verifyNoInteractions(consultationService);
    }

    @Test
    void shouldReturn404WhenUpdatingNonexistentConsultation() throws Exception {

        // Arrange
        Long consultationId = 99L;
        LocalDateTime newDate = LocalDateTime.now().plusDays(3).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "status": "SCHEDULED",
                    "doctorId": 1
                }
                """.formatted(newDate);

        when(consultationService.update(any(), eq(consultationId)))
                .thenThrow(new NotFoundException("Consultation not found."));

        // Act + Assert
        mockMvc.perform(put("/api/consultations/{id}", consultationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Consultation not found."));
    }

    @Test
    void shouldReturn404WhenUpdatingWithNonexistentDoctor() throws Exception {

        // Arrange
        Long consultationId = 1L;
        LocalDateTime newDate = LocalDateTime.now().plusDays(3).withNano(0);

        String json = """
                {
                    "consultationDate": "%s",
                    "status": "SCHEDULED",
                    "doctorId": 99
                }
                """.formatted(newDate);

        when(consultationService.update(any(), eq(consultationId)))
                .thenThrow(new NotFoundException("Doctor not found."));

        // Act + Assert
        mockMvc.perform(put("/api/consultations/{id}", consultationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Doctor not found."));
    }

    @Test
    void shouldReturn204WhenConsultationIsDeleted() throws Exception {

        // Arrange
        Long consultationId = 1L;

        doNothing().when(consultationService).delete(consultationId);

        // Act + Assert
        mockMvc.perform(delete("/api/consultations/{id}", consultationId))
                .andExpect(status().isNoContent());

        verify(consultationService).delete(consultationId);
    }

    @Test
    void shouldReturn404WhenDeletingNonexistentConsultation() throws Exception {

        // Arrange
        Long consultationId = 99L;

        doThrow(new NotFoundException("Consultation not found."))
                .when(consultationService).delete(consultationId);

        // Act + Assert
        mockMvc.perform(delete("/api/consultations/{id}", consultationId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Consultation not found."));
    }
}