package com.clinicalsystem.api.consultation;

import com.clinicalsystem.api.consultation.dto.ConsultationRequestDTO;
import com.clinicalsystem.api.consultation.dto.ConsultationResponseDTO;
import com.clinicalsystem.api.consultation.dto.ConsultationUpdateRequestDTO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    public ConsultationController(ConsultationService consultationService) {
        this.consultationService = consultationService;
    }

    @GetMapping
    public ResponseEntity<Page<ConsultationResponseDTO>> findAll(
            @RequestParam(required = false) Long patientId,
            @RequestParam(required = false) Long doctorId,
            Pageable pageable){

        return ResponseEntity.ok(consultationService.findAll(patientId, doctorId , pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConsultationResponseDTO> findById(@PathVariable Long id){

        ConsultationResponseDTO consultation = consultationService.findById(id);

        return ResponseEntity.ok(consultation);
    }

    @PostMapping
    public ResponseEntity<ConsultationResponseDTO> create(@RequestBody @Valid ConsultationRequestDTO dto){

        ConsultationResponseDTO consultationCreated = consultationService.create(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(consultationCreated);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConsultationResponseDTO> update(
            @RequestBody @Valid ConsultationUpdateRequestDTO dto,
            @PathVariable Long id){

        ConsultationResponseDTO consultationUpdated = consultationService.update(dto, id);

        return ResponseEntity.ok(consultationUpdated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){

        consultationService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
