package org.example.hospitalmanagementapp.Services;

import jakarta.persistence.EntityNotFoundException;
import org.example.hospitalmanagementapp.Dtos.BillRequestDto;
import org.example.hospitalmanagementapp.Dtos.BillResponseDto;
import org.example.hospitalmanagementapp.Models.Bill;
import org.example.hospitalmanagementapp.Models.Doctor;
import org.example.hospitalmanagementapp.Models.Patient;
import org.example.hospitalmanagementapp.Repositories.BillRepository;
import org.example.hospitalmanagementapp.Repositories.DoctorRepository;
import org.example.hospitalmanagementapp.Repositories.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BillService {

    private final DoctorRepository doctorRepository;
    private final BillRepository billRepository;

    private final PatientRepository patientRepository;

    public BillService(BillRepository billRepository, PatientRepository patientRepository, DoctorRepository doctorRepository){
        this.billRepository = billRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    public Page<Bill> findAllBills(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return billRepository.findAll(pageable);
    }

    public Optional<Bill> getBillById(Long billId){
        return billRepository.findById(billId);
    }

    // A patient can have many bills. Empty means the patient does not exist.
    public Optional<List<Bill>> findBillsByPatientId(Long patientId){
        if (!patientRepository.existsById(patientId)){
            return Optional.empty();
        }
        return Optional.of(billRepository.findByPatientId(patientId));
    }
    // Find the patient and the doctor before saving, so a wrong id never leaves a half-empty bill
    public BillResponseDto createBill(BillRequestDto billRequestDto){
        Patient patient = Optional.ofNullable(billRequestDto.getPatientId())
                .flatMap(patientRepository::findById)
                .orElseThrow(() -> new EntityNotFoundException("Patient " + billRequestDto.getPatientId() + " does not exist"));
        Doctor doctor = Optional.ofNullable(billRequestDto.getDoctorId())
                .flatMap(doctorRepository::findById)
                .orElseThrow(() -> new EntityNotFoundException("Doctor " + billRequestDto.getDoctorId() + " does not exist"));

        Bill bill = new Bill();
        bill.setId(billRequestDto.getId());
        bill.setPatient(patient);
        bill.setDoctor(doctor);
        bill.setAmount(billRequestDto.getAmount());
        bill.setBillStatus(billRequestDto.getBillStatus());
        Bill savedBill = billRepository.save(bill);

        BillResponseDto response = new BillResponseDto();
        response.setPatientName(patient.getName());
        response.setDoctorName(doctor.getName());
        response.setAmount(savedBill.getAmount());
        response.setBillStatus(savedBill.getBillStatus());
        return response;
    }

    public void deleteBillById(Long id){
        billRepository.deleteById(id);
    }

}
