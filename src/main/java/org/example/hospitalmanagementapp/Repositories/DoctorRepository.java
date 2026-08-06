package org.example.hospitalmanagementapp.Repositories;

import org.example.hospitalmanagementapp.Models.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
}
