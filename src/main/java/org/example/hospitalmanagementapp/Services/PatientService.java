package org.example.hospitalmanagementapp.Services;

import org.example.hospitalmanagementapp.Dtos.PatientDto;
import org.example.hospitalmanagementapp.Models.Patient;
import org.example.hospitalmanagementapp.Repositories.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {
    private PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository){
        this.patientRepository = patientRepository;
    }
    private static final Logger logger = LoggerFactory.getLogger(PatientService.class);

    public Page<Patient> findAllPatients(int page, int size){
        try {
            Pageable pageable = PageRequest.of(page, size);
            return patientRepository.findAll(pageable);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while fetching all patients : " + e.getMessage());
            return null;
        }
    }

    public Optional<Patient> findPatientById(Long id){

        try {
            return patientRepository.findById(id);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while fetching all patients by id : "+ id + e.getMessage());
            return null;
        }
    }

    public Patient createPatient(PatientDto patientDto){
        try {
            Patient patient= new Patient();
            patient.setName(patientDto.getName());
            patient.setAge(patientDto.getAge());
            patient.setPhoneNum(patientDto.getPhoneNum());
            patient.setGender(patientDto.getGender());
            return patientRepository.save(patient);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while creating a patient : " + e.getMessage());
            return null;
        }

    }

    public void deletePatientbyId(Long id){
        patientRepository.deleteById(id);
    }

    public Optional<Patient> updatePatient(Long id, PatientDto patientDto){
        Optional<Patient> existingPatient = patientRepository.findById(id);
        if (existingPatient.isEmpty()){
            return Optional.empty();
        }
        // Copy the new values from the request onto the saved patient
        Patient patient = existingPatient.get();
        patient.setName(patientDto.getName());
        patient.setAge(patientDto.getAge());
        patient.setGender(patientDto.getGender());
        patient.setPhoneNum(patientDto.getPhoneNum());
        return Optional.of(patientRepository.save(patient));
    }


}
