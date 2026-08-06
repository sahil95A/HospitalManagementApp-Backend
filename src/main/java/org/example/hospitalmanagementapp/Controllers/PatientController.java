package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Dtos.PatientDto;
import org.example.hospitalmanagementapp.Models.Patient;
import org.example.hospitalmanagementapp.Services.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/patients")
public class PatientController {
    @Autowired
    private PatientService patientService;

    public PatientController(PatientService patientService){
        this.patientService=patientService;
    }

    @GetMapping
    public Page<Patient> getPatients(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size){
        return patientService.findAllPatients(page,size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id){
        Optional<Patient> patient= patientService.findPatientById(id);
        return patient.map(ResponseEntity::ok).orElseGet(() ->ResponseEntity.notFound().build());
    }

    @PostMapping
    public Patient createPatient(@RequestBody PatientDto patientDto){
        return patientService.createPatient(patientDto);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deletePatientById(@PathVariable Long id){
        patientService.deletePatientbyId(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public Patient updatingpatient(Long id, Patient patient){
        return patientService.updatePatient(id,patient);
    }
}
