package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Dtos.DoctorDto;
import org.example.hospitalmanagementapp.Models.Doctor;
import org.example.hospitalmanagementapp.Repositories.DoctorRepository;
import org.example.hospitalmanagementapp.Services.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;
    @Autowired
    private DoctorRepository doctorRepository;

    public DoctorController(DoctorService doctorService){
        this.doctorService= doctorService;
    }

    @GetMapping
    public Page<Doctor> getAllDoctors(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size){
        return doctorService.findAllDoctor(page, size);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable Long id){
        Optional<Doctor> doctor= doctorService.getDoctorById(id);
        return doctor.map(ResponseEntity::ok).orElseGet(() ->ResponseEntity.notFound().build());
    }

    @PostMapping
    public Doctor createDoc(@RequestBody DoctorDto doctorDto){
        return doctorService.createDoctor(doctorDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctorById(@PathVariable Long id){
        doctorService.deleteDoctorById(id);
        return ResponseEntity.noContent().build();
    }

}
