package org.example.hospitalmanagementapp.Services;

import org.example.hospitalmanagementapp.Dtos.DoctorDto;
import org.example.hospitalmanagementapp.Models.Doctor;
import org.example.hospitalmanagementapp.Repositories.DoctorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepository;
    private static final Logger logger = LoggerFactory.getLogger(DoctorService.class);

    public DoctorService(DoctorRepository doctorRepository){
        this.doctorRepository = doctorRepository;
    }

    public Page<Doctor> findAllDoctor(int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            return doctorRepository.findAll(pageable);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while fetching all doctors : " + e.getMessage());
            return null;
        }
    }

    public Optional<Doctor> getDoctorById(Long id){
        try {
            return doctorRepository.findById(id);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while fetching doctor by id: "+ id + e.getMessage());
            return null;
        }
    }

    public Doctor createDoctor(@RequestBody DoctorDto doctorDto){
        try {
            Doctor doctor = new Doctor();
            doctor.setName(doctorDto.getName());
            doctor.setAge(doctorDto.getAge());
            doctor.setPhoneNum(doctorDto.getPhoneNum());
            doctor.setGender(doctorDto.getGender());
            doctor.setSpeciality(doctorDto.getSpeciality());
            return doctorRepository.save(doctor);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while creating doctor: " + e.getMessage());
            return null;
        }
    }

    public void deleteDoctorById(Long id){
        try {
            doctorRepository.deleteById(id);
        }catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured while deleating doctor by id: "+ id + e.getMessage());

        }
    }


}
