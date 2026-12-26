package org.example.hospitalmanagementapp.Services;

import org.example.hospitalmanagementapp.Dtos.BillRequestDto;
import org.example.hospitalmanagementapp.Dtos.BillResponseDto;
import org.example.hospitalmanagementapp.Models.Bill;
import org.example.hospitalmanagementapp.Models.Doctor;
import org.example.hospitalmanagementapp.Models.Patient;
import org.example.hospitalmanagementapp.Repositories.BillRepository;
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

import java.util.List;
import java.util.Optional;

@Service
public class BillService {

    private final DoctorRepository doctorRepository;
    private final BillRepository billRepository;

    private final PatientRepository patientRepository;

    private static final Logger logger = LoggerFactory.getLogger(BillService.class);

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
    public BillResponseDto createBill(@RequestBody BillRequestDto billRequestDto){
        try {
            Bill bill = new Bill();
            bill.setId(billRequestDto.getId());
            if (billRequestDto.getPatientId() != null){
                Optional<Patient> patient = patientRepository.findById(billRequestDto.getPatientId());
                patient.ifPresent(bill::setPatient);
            }
            if (billRequestDto.getDoctorId() != null){
                Optional<Doctor> doctor = doctorRepository.findById(billRequestDto.getDoctorId());
                doctor.ifPresent(bill::setDoctor);
            }
            bill.setAmount(billRequestDto.getAmount());
            bill.setBillStatus(billRequestDto.getBillStatus());
            Bill savedBill =  billRepository.save(bill);

            BillResponseDto response = new BillResponseDto();
            response.setPatientName(savedBill.getPatient().getName());
            response.setDoctorName(savedBill.getDoctor().getName());
            response.setAmount(savedBill.getAmount());
            response.setBillStatus(savedBill.getBillStatus());
            return response;
        } catch (Exception e) {
            System.out.println("error occured: " + e.getMessage());
            logger.error("An error occured : " + e.getMessage());
            return null;
        }
    }

    public void deleteBillById(Long id){
        billRepository.deleteById(id);
    }

}
