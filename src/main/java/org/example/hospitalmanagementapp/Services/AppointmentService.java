package org.example.hospitalmanagementapp.Services;

import org.example.hospitalmanagementapp.Dtos.AppointmentRequestDto;
import org.example.hospitalmanagementapp.Dtos.AppointmentResponseDto;
import org.example.hospitalmanagementapp.Models.Appointment;
import org.example.hospitalmanagementapp.Models.Patient;
import org.example.hospitalmanagementapp.Repositories.AppointmentRepository;
import org.example.hospitalmanagementapp.Repositories.DoctorRepository;
import org.example.hospitalmanagementapp.Repositories.PatientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Optional;


@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;
    @Autowired
    private PatientRepository patientRepository;
    @Autowired
    private DoctorRepository doctorRepository;

    private static final Logger logger = LoggerFactory.getLogger(AppointmentService.class);

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Page<Appointment> findAllAppointment(int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            return appointmentRepository.findAll(pageable);
        } catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured : " + e.getMessage());
            return null;
        }
    }

    public Optional<Appointment> findAppointmentById(Long id) {

        try {
            return appointmentRepository.findById(id);
        } catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while feteching appointment by id: " + id + e.getMessage());
            return null;
        }
    }

    public AppointmentResponseDto createAppointment(@RequestBody AppointmentRequestDto appointmentDto) {
//        try {
            Appointment appointment = new Appointment();
            appointment.setTitle(appointmentDto.getTitle());
            appointment.setDate(appointmentDto.getDate());
            appointment.setTime(appointmentDto.getTime());
            if (appointmentDto.getPId() != null) {
                Optional<Patient> patient = patientRepository.findById(appointmentDto.getPId());
                patient.ifPresent(appointment::setPatient);
            }
            if (appointmentDto.getDId() != null) {
                doctorRepository.findById(appointmentDto.getDId()).ifPresent(appointment::setDoctor);
            }
            Appointment savedAppointment = appointmentRepository.save(appointment);

            AppointmentResponseDto response = new AppointmentResponseDto();
            response.setId(savedAppointment.getId());
            response.setTitle(savedAppointment.getTitle());
            response.setDate(savedAppointment.getDate());
            response.setTime(savedAppointment.getTime());
            if (savedAppointment.getPatient() != null) {
                response.setPatientName(savedAppointment.getPatient().getName());
            }
            if (savedAppointment.getDoctor() != null) {
                response.setDoctorName(savedAppointment.getDoctor().getName());
            }
            System.out.println("RESPONSE BODY: " + response);
            return response;
//        } catch (Exception e) {
//            System.out.println("error occured: " + e.getMessage());
//            logger.error("An error occured : " + e.getMessage());
//            return null;
//        }
    }


    public void deleteAppointmentById(Long id) {
        try {
            appointmentRepository.deleteById(id);
        } catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured : " + e.getMessage());
        }

    }
}
