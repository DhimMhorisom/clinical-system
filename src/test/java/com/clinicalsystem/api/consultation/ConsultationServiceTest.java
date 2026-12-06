package com.clinicalsystem.api.consultation;

import com.clinicalsystem.api.consultation.dto.ConsultationRequestDTO;
import com.clinicalsystem.api.consultation.dto.ConsultationResponseDTO;
import com.clinicalsystem.api.consultation.dto.ConsultationUpdateRequestDTO;
import com.clinicalsystem.api.doctor.Doctor;
import com.clinicalsystem.api.doctor.DoctorRepository;
import com.clinicalsystem.api.exception.BadRequestException;
import com.clinicalsystem.api.exception.NotFoundException;
import com.clinicalsystem.api.patient.Patient;
import com.clinicalsystem.api.patient.PatientRepository;
import com.clinicalsystem.api.specialty.Specialty;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static com.clinicalsystem.api.consultation.ConsultationStatus.SCHEDULED;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@Slf4j
@ExtendWith(MockitoExtension.class)
public class ConsultationServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private ConsultationService consultationService;

    @Test
    public void shouldReturnAllConsultationsPaginated(){

        Long consultationId = 1L;
        Long doctorId = 1L;
        Long patientId = 1L;
        Long specialtyId = 1L;

        Specialty specialty = new Specialty(
                "Cardiology" , "Heart and blood vessel care"
        );
        ReflectionTestUtils.setField(specialty , "id" , specialtyId);

        Doctor doctor = new Doctor(
                "Artur Morgan" , "123456" , "SP" , specialty
        );
        ReflectionTestUtils.setField(doctor , "id" , doctorId);

        Patient patient = new Patient(
                "Walter White" , "52998224725"
        );
        ReflectionTestUtils.setField(patient , "id" , patientId);

        LocalDateTime consultationDate = LocalDateTime.of(
                2026, 12,10,14,20
        );

        Consultation consultation = new Consultation(
                consultationDate,
                doctor,
                patient
        );
        ReflectionTestUtils.setField(consultation, "id" , consultationId);

        Pageable pageable = PageRequest.of(0,10);
        Page<Consultation> consultationPage = new PageImpl<Consultation>(
                Collections.singletonList(consultation),
                pageable,
                1
        );

        when(consultationRepository.findAll(pageable))
                .thenReturn(consultationPage);

        Page<ConsultationResponseDTO> result = consultationService.findAll(null, null, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getTotalElements());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals(1, result.getTotalPages());
        assertTrue(result.isFirst());
        assertTrue(result.isLast());

        ConsultationResponseDTO consultationDTO = result.getContent().get(0);

        assertEquals(consultationId , consultationDTO.getId());
        assertEquals("Artur Morgan" , consultationDTO.getDoctorName());
        assertEquals("Walter White" ,consultationDTO.getPatientName());
        assertEquals(consultationDate , consultationDTO.getConsultationDate());
        assertEquals(SCHEDULED, consultationDTO.getStatus());

        verify(consultationRepository).findAll(pageable);
    }

    @Test
    public void shouldReturnConsultationsFilteredByDoctor(){

        Long consultationId = 1L;
        Long doctorId = 1L;
        Long patientId = 1L;
        Long specialtyId = 1L;

        Specialty specialty = new Specialty(
                "Cardiology" , "Heart and blood vessel care"
        );
        ReflectionTestUtils.setField(specialty , "id" , specialtyId);

        Doctor doctor = new Doctor(
                "Artur Morgan" , "123456" , "SP" , specialty
        );
        ReflectionTestUtils.setField(doctor , "id" , doctorId);

        Patient patient = new Patient(
                "Walter White" , "52998224725"
        );
        ReflectionTestUtils.setField(patient , "id" , patientId);

        LocalDateTime consultationDate = LocalDateTime.of(
                2026, 12,10,14,20
        );

        Consultation consultation = new Consultation(
                consultationDate,
                doctor,
                patient
        );
        ReflectionTestUtils.setField(consultation, "id" , consultationId);

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.of(doctor));

        Pageable pageable = PageRequest.of(0,10);
        Page<Consultation> consultationPage = new PageImpl<Consultation>(
                Collections.singletonList(consultation),
                pageable,
                1
        );

        when(consultationRepository.findByDoctorId(doctorId, pageable))
                .thenReturn(consultationPage);

        Page<ConsultationResponseDTO> result = consultationService.findAll(null, doctorId, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getTotalElements());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals(1, result.getTotalPages());
        assertFalse(result.isEmpty());

        ConsultationResponseDTO consultationDTO = result.getContent().get(0);

        assertEquals("Artur Morgan" , consultationDTO.getDoctorName());
        assertEquals("Walter White", consultationDTO.getPatientName());

        verify(doctorRepository).findById(doctorId);
        verify(consultationRepository).findByDoctorId(doctorId, pageable);
    }

    @Test
    public void shouldReturnConsultationsFilteredByPatient() {

        Long consultationId = 1L;
        Long doctorId = 1L;
        Long patientId = 1L;
        Long specialtyId = 1L;

        Specialty specialty = new Specialty(
                "Cardiology", "Heart and blood vessel care"
        );
        ReflectionTestUtils.setField(specialty, "id", specialtyId);

        Doctor doctor = new Doctor(
                "Artur Morgan", "123456", "SP", specialty
        );
        ReflectionTestUtils.setField(doctor, "id", doctorId);

        Patient patient = new Patient(
                "Walter White", "52998224725"
        );
        ReflectionTestUtils.setField(patient, "id", patientId);

        LocalDateTime consultationDate = LocalDateTime.of(
                2026, 12, 10, 14, 20
        );

        Consultation consultation = new Consultation(
                consultationDate,
                doctor,
                patient
        );
        ReflectionTestUtils.setField(consultation, "id", consultationId);

        when(patientRepository.findById(patientId))
                .thenReturn(Optional.of(patient));

        Pageable pageable = PageRequest.of(0, 10);
        Page<Consultation> consultationPage = new PageImpl<Consultation>(
                Collections.singletonList(consultation),
                pageable,
                1
        );

        when(consultationRepository.findByPatientId(patientId, pageable))
                .thenReturn(consultationPage);

        Page<ConsultationResponseDTO> result = consultationService.findAll(patientId, null, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals(1L, result.getTotalElements());
        assertEquals(0, result.getNumber());
        assertEquals(10, result.getSize());
        assertEquals(1, result.getTotalPages());
        assertFalse(result.isEmpty());

        ConsultationResponseDTO consultationDTO = result.getContent().get(0);

        assertEquals("Walter White", consultationDTO.getPatientName());
        assertEquals("Artur Morgan", consultationDTO.getDoctorName());

        verify(patientRepository).findById(patientId);
        verify(consultationRepository).findByPatientId(patientId, pageable);
    }

    @Test
    public void shouldThrowNotFoundExceptionWhenDoctorDoesNotExist(){

        Long doctorId = 1L;

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.empty());

        Pageable pageable = PageRequest.of(0, 10);

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.findAll(null, doctorId , pageable)
        );

        assertEquals("Doctor not found." , exception.getMessage());

        verify(doctorRepository).findById(doctorId);
    }

    @Test
    public void shouldThrowNotFoundExceptionWhenPatientDoesNotExist(){

        Long patientId = 1L;

        when(patientRepository.findById(patientId))
                .thenReturn(Optional.empty());

        Pageable pageable = PageRequest.of(0, 10);

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.findAll(patientId, null , pageable)
        );

        assertEquals("Patient not found." , exception.getMessage());

        verify(patientRepository).findById(patientId);
    }

    @Test
    public void shouldThrowBadRequestExceptionWhenBothFiltersAreProvided(){

        Long doctorId = 1L;
        Long patientId = 1L;

        Pageable pageable = PageRequest.of(0, 10);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> consultationService.findAll(patientId,doctorId,pageable)
        );

        assertEquals("Use only one filter at a time.", exception.getMessage());

        verifyNoInteractions(
                consultationRepository,
                doctorRepository,
                patientRepository
        );
    }

    @Test
    public void shouldReturnConsultationWhenIdExists(){

        Long consultationId = 1L;
        Long doctorId = 1L;
        Long patientId = 1L;
        Long specialtyId = 1L;

        Specialty specialty = new Specialty(
                "Cardiology" , "Heart and blood vessel care"
        );
        ReflectionTestUtils.setField(specialty , "id" , specialtyId);

        Doctor doctor = new Doctor(
                "Artur Morgan" , "123456" , "SP" , specialty
        );
        ReflectionTestUtils.setField(doctor , "id" , doctorId);

        Patient patient = new Patient(
                "Walter White" , "52998224725"
        );
        ReflectionTestUtils.setField(patient , "id" , patientId);

        LocalDateTime consultationDate = LocalDateTime.of(
                2026, 12,10,14,20
        );

        Consultation consultation = new Consultation(
                consultationDate,
                doctor,
                patient
        );
        ReflectionTestUtils.setField(consultation, "id" , consultationId);

        when(consultationRepository.findById(consultationId))
                .thenReturn(Optional.of(consultation));

        ConsultationResponseDTO result = consultationService.findById(consultationId);

        assertEquals(consultationId , result.getId());
        assertEquals("Artur Morgan" , result.getDoctorName());
        assertEquals("Walter White" ,result.getPatientName());
        assertEquals(consultationDate , result.getConsultationDate());
        assertEquals(SCHEDULED, result.getStatus());

        verify(consultationRepository).findById(consultationId);

    }

    @Test
    public void shouldThrowNotFoundExceptionWhenConsultationDoesNotExist(){

        Long id = 1L;

        when(consultationRepository.findById(id))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.findById(id)
        );

        assertEquals("Consultation not found." , exception.getMessage());

        verify(consultationRepository).findById(id);
    }

    @Test
    public void shouldCreateConsultationSuccessfully(){

        Long consultationId = 1L;
        Long doctorId = 1L;
        Long patientId = 1L;
        Long specialtyId = 1L;

        Specialty specialty = new Specialty(
                "Cardiology" , "Heart and blood vessel care"
        );
        ReflectionTestUtils.setField(specialty , "id" , specialtyId);

        Doctor doctor = new Doctor(
                "Artur Morgan" , "123456" , "SP" , specialty
        );
        ReflectionTestUtils.setField(doctor , "id" , doctorId);

        Patient patient = new Patient(
                "Walter White" , "52998224725"
        );
        ReflectionTestUtils.setField(patient , "id" , patientId);

        LocalDateTime consultationDate = LocalDateTime.of(
                2026, 12,10,14,20
        );

        Consultation consultation = new Consultation(
                consultationDate,
                doctor,
                patient
        );
        ReflectionTestUtils.setField(consultation, "id" , consultationId);


        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(patientId))
                .thenReturn(Optional.of(patient));

        ConsultationRequestDTO requestDTO = new ConsultationRequestDTO();
        requestDTO.setDoctorId(doctorId);
        requestDTO.setPatientId(patientId);
        requestDTO.setConsultationDate(consultationDate);

        Consultation consultationSaved = new Consultation();
        consultationSaved.setDoctor(doctor);
        consultationSaved.setPatient(patient);
        consultationSaved.setConsultationDate(consultationDate);
        consultationSaved.setStatus(SCHEDULED);

        ReflectionTestUtils.setField(consultationSaved, "id", consultationId);

        when(consultationRepository.save(any(Consultation.class)))
                .thenReturn(consultationSaved);

        ArgumentCaptor<Consultation> consultationCaptor =
                ArgumentCaptor.forClass(Consultation.class);

        ConsultationResponseDTO result = consultationService.create(requestDTO);

        verify(consultationRepository).save(consultationCaptor.capture());

        Consultation capturedConsultation = consultationCaptor.getValue();

        assertNotNull(result.getId());
        assertEquals(consultationId, result.getId());
        assertEquals("Artur Morgan" , result.getDoctorName());
        assertEquals("Walter White" ,result.getPatientName());
        assertEquals(SCHEDULED , result.getStatus());
        assertEquals(consultationDate , result.getConsultationDate());

        assertNotNull(capturedConsultation.getDoctor());
        assertEquals("Artur Morgan",capturedConsultation.getDoctor().getName());

        assertNotNull(capturedConsultation.getPatient());
        assertEquals("Walter White", capturedConsultation.getPatient().getName());

        assertEquals(consultationDate, capturedConsultation.getConsultationDate());
        assertEquals(SCHEDULED, capturedConsultation.getStatus());

        verify(doctorRepository).findById(doctorId);
        verify(patientRepository).findById(patientId);
    }

    @Test
    public void shouldThrowNotFoundExceptionWhenDoctorDoesNotExistDuringCreation(){

        Long doctorId = 1L;
        Long patientId = 1L;

        LocalDateTime consultationDate = LocalDateTime.of(
                2026, 12,10,14,20
        );

        ConsultationRequestDTO requestDTO = new ConsultationRequestDTO();
        requestDTO.setConsultationDate(consultationDate);
        requestDTO.setDoctorId(doctorId);
        requestDTO.setPatientId(patientId);

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.create(requestDTO)
        );

        assertEquals("Doctor not found." , exception.getMessage());

        verify(doctorRepository).findById(doctorId);
        verify(consultationRepository , never()).save(any(Consultation.class));
        verifyNoInteractions(patientRepository);
    }

    @Test
    public void shouldThrowNotFoundExceptionWhenPatientDoesNotExistDuringCreation(){

        Long patientId = 1L;
        Long doctorId = 1L;

        LocalDateTime consultationDate = LocalDateTime.of(
                2026,12,10,14,20
        );

        ConsultationRequestDTO requestDTO = new ConsultationRequestDTO();
        requestDTO.setConsultationDate(consultationDate);
        requestDTO.setDoctorId(doctorId);
        requestDTO.setPatientId(patientId);

        Doctor doctor = mock(Doctor.class);

        when(doctorRepository.findById(doctorId))
                .thenReturn(Optional.of(doctor));

        when(patientRepository.findById(patientId))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.create(requestDTO)
        );

        assertEquals("Patient not found." , exception.getMessage());

        verify(patientRepository).findById(patientId);
        verify(consultationRepository, never()).save(any(Consultation.class));
        verify(doctorRepository).findById(doctorId);
    }

    @Test
    public void shouldUpdateConsultationSuccessfully(){

        Long consultationId = 1L;
        Long oldDoctorId = 1L;
        Long newDoctorId = 2L;
        Long patientId = 1L;
        Long specialtyId = 1L;

        Specialty specialty = new Specialty(
                "Cardiology" , "Heart and blood vessel care"
        );
        ReflectionTestUtils.setField(specialty , "id" , specialtyId);

        Doctor oldDoctor = new Doctor(
                "Artur Morgan" , "123456" , "RJ" , specialty
        );
        ReflectionTestUtils.setField(oldDoctor , "id" , oldDoctorId);

        Doctor newDoctor = new Doctor(
                "John Marston" , "234567" , "SP" , specialty
        );
        ReflectionTestUtils.setField(newDoctor , "id" , newDoctorId);

        Patient patient = new Patient(
                "Walter White" , "52998224725"
        );
        ReflectionTestUtils.setField(patient , "id" , patientId);


        LocalDateTime oldConsultationDate = LocalDateTime.of(
                2026,12,10,14,20
        );

        LocalDateTime newConsultationDate = LocalDateTime.of(
                2027,5,2,14,20
        );

        Consultation existingConsultation = new Consultation(
                oldConsultationDate,
                oldDoctor,
                patient
        );
        ReflectionTestUtils.setField(existingConsultation, "id" , consultationId);

        ConsultationUpdateRequestDTO dto = new ConsultationUpdateRequestDTO();
        dto.setConsultationDate(newConsultationDate);
        dto.setDoctorId(newDoctorId);

        when(consultationRepository.findById(consultationId))
                .thenReturn(Optional.of(existingConsultation));

        when(doctorRepository.findById(newDoctorId))
                .thenReturn(Optional.of(newDoctor));

        when(consultationRepository.save(any(Consultation.class)))
                .thenReturn(existingConsultation);

        ConsultationResponseDTO result = consultationService.update(dto, consultationId);

        assertEquals(consultationId, existingConsultation.getId());
        assertEquals(newDoctorId, existingConsultation.getDoctor().getId());
        assertEquals("John Marston", existingConsultation.getDoctor().getName());
        assertEquals("234567", existingConsultation.getDoctor().getCrm());
        assertEquals("SP", existingConsultation.getDoctor().getCrmUf());
        assertEquals(specialty, existingConsultation.getDoctor().getSpecialty());
        assertEquals(newConsultationDate, existingConsultation.getConsultationDate());

        assertSame(patient, existingConsultation.getPatient());

        assertEquals(consultationId, result.getId());
        assertEquals(newConsultationDate, result.getConsultationDate());
        assertEquals("John Marston", result.getDoctorName());
        assertEquals("Walter White", result.getPatientName());
        assertEquals(ConsultationStatus.SCHEDULED, result.getStatus());

        verify(consultationRepository).findById(consultationId);
        verify(doctorRepository).findById(newDoctorId);
        verify(consultationRepository).save(existingConsultation);
        verifyNoInteractions(patientRepository);
    }

    @Test
    public void shouldThrowNotFoundExceptionWhenConsultationDoesNotExistDuringUpdate(){

        Long consultationId = 1L;
        Long doctorId = 1L;

        LocalDateTime consultationDate = LocalDateTime.of(
                2026,12,10,14,20
        );

        ConsultationUpdateRequestDTO dto = new ConsultationUpdateRequestDTO();
        dto.setConsultationDate(consultationDate);
        dto.setDoctorId(doctorId);

        when(consultationRepository.findById(consultationId))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.update(dto , consultationId)
        );

        assertEquals("Consultation not found." , exception.getMessage());

        verify(consultationRepository).findById(consultationId);
        verify(consultationRepository, never()).save(any(Consultation.class));
        verifyNoInteractions(doctorRepository);
    }

    @Test
    public void shouldThrowNotFoundExceptionWhenDoctorDoesNotExistDuringUpdate(){

        Long existingConsultationId = 1L;
        Long doctorId = 1L;
        Long nonExistingDoctorId = 99L;
        Long patientId = 1L;
        Long specialtyId = 1L;

        Specialty specialty = new Specialty(
                "Cardiology" , "Heart and blood vessel care"
        );
        ReflectionTestUtils.setField(specialty , "id" , specialtyId);

        Doctor doctor = new Doctor(
                "Artur Morgan" , "123456" , "SP" , specialty
        );
        ReflectionTestUtils.setField(doctor , "id" , doctorId);

        Patient patient = new Patient(
                "Walter White" , "52998224725"
        );
        ReflectionTestUtils.setField(patient , "id" , patientId);

        LocalDateTime consultationDate = LocalDateTime.of(
                2026, 12,10,14,20
        );

        Consultation existingConsultation = new Consultation(
                consultationDate,
                doctor,
                patient
        );
        ReflectionTestUtils.setField(existingConsultation, "id" , existingConsultationId);


        ConsultationUpdateRequestDTO dto = new ConsultationUpdateRequestDTO();
        dto.setConsultationDate(consultationDate);
        dto.setDoctorId(nonExistingDoctorId);

        when(consultationRepository.findById(existingConsultationId))
                .thenReturn(Optional.of(existingConsultation));

        when(doctorRepository.findById(nonExistingDoctorId))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.update(dto, existingConsultationId)
        );

        assertEquals("Doctor not found." , exception.getMessage());

        verify(consultationRepository).findById(existingConsultationId);
        verify(doctorRepository).findById(nonExistingDoctorId);
        verify(consultationRepository , never()).save(any(Consultation.class));
        verifyNoInteractions(patientRepository);
    }

    @Test
    public void shouldDeleteConsultationSuccessfully(){

        Long consultationId = 1L;

        Consultation consultation = mock(Consultation.class);

        when(consultationRepository.findById(consultationId))
                .thenReturn(Optional.of(consultation));

        consultationService.delete(consultationId);

        verify(consultationRepository).findById(consultationId);
        verify(consultationRepository).delete(consultation);
        verifyNoInteractions(doctorRepository);
        verifyNoInteractions(patientRepository);
    }

    @Test
    public void shouldThrowNotFoundExceptionWhenConsultationDoesNotExistDuringDeletion(){

        Long consultationId = 1L;

        when(consultationRepository.findById(consultationId))
                .thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> consultationService.delete(consultationId)
        );

        assertEquals("Consultation not found.", exception.getMessage());

        verify(consultationRepository).findById(consultationId);
        verify(consultationRepository, never()).delete(any(Consultation.class));
        verifyNoInteractions(doctorRepository);
        verifyNoInteractions(patientRepository);
    }




}
