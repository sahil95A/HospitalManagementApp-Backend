package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Dtos.AppointmentRequestDto;
import org.example.hospitalmanagementapp.Dtos.AppointmentResponseDto;
import org.example.hospitalmanagementapp.Models.Appointment;
import org.example.hospitalmanagementapp.Services.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService){
         this.appointmentService = appointmentService;
     }

    @GetMapping
    public Page<Appointment> getAllAppointments(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size){

        return appointmentService.findAllAppointment(page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id){
        Optional<Appointment> appointment = appointmentService.findAppointmentById(id);
        return appointment.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<AppointmentResponseDto> createAppointment(@RequestBody AppointmentRequestDto appointmentDto) {
        return ResponseEntity.ok(appointmentService.createAppointment(appointmentDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointmentById(@PathVariable Long id){
        appointmentService.deleteAppointmentById(id);
        return ResponseEntity.noContent().build();
    }

}
