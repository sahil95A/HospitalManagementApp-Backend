package org.example.hospitalmanagementapp.Repositories;

import org.example.hospitalmanagementapp.Models.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
}
