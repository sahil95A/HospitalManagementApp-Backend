package org.example.hospitalmanagementapp.Repositories;

import org.example.hospitalmanagementapp.Models.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
}
