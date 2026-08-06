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
            patient.setGender(patient.getGender());
            return patientRepository.save(patient);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while creating a patient : " + e.getMessage());
            return null;
        }

    }

    public void deletePatientbyId(Long id){

        try {
            patientRepository.deleteById(id);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while deleting a patient by id : "+ id + e.getMessage());
        }
    }
    public Patient updatePatient(Long id, Patient updatedPatient){
        try {
            Optional<Patient> existingPatient = patientRepository.findById(id);
            if (existingPatient.isPresent()){
                Patient p = existingPatient.get();
                updatedPatient.setName(p.getName());
                updatedPatient.setAge(p.getAge());
                updatedPatient.setGender(p.getGender());
                updatedPatient.setPhoneNum(p.getPhoneNum());
                return patientRepository.save(updatedPatient);
            }else {
                logger.error("Error updating the patient with id {}"+ id);
                return null;
            }
        } catch (Exception e) {
            System.out.println("error" + e.getMessage());
            logger.error("Error updating patient by id"+ e.getMessage());
            return null;
        }

    }


}
