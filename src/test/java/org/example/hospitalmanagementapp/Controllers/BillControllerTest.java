package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Models.Bill;
import org.example.hospitalmanagementapp.Models.Doctor;
import org.example.hospitalmanagementapp.Models.Patient;
import org.example.hospitalmanagementapp.Repositories.BillRepository;
import org.example.hospitalmanagementapp.Repositories.DoctorRepository;
import org.example.hospitalmanagementapp.Repositories.PatientRepository;
import org.example.hospitalmanagementapp.Services.BillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Uses the real controller and service with fake repositories, so no database is needed
class BillControllerTest {

    private static final String NEW_BILL = """
            {"patientId": 1, "doctorId": 2, "amount": 500, "billStatus": "PENDING"}
            """;

    private BillRepository billRepository;
    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        billRepository = mock(BillRepository.class);
        patientRepository = mock(PatientRepository.class);
        doctorRepository = mock(DoctorRepository.class);
        BillService billService = new BillService(billRepository, patientRepository, doctorRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(new BillController(billService)).build();
    }

    @Test
    void listReturnsOnePageOfBills() throws Exception {
        PageRequest firstPage = PageRequest.of(0, 10);
        when(billRepository.findAll(firstPage)).thenReturn(new PageImpl<>(List.of(bill(1L)), firstPage, 1));

        mockMvc.perform(get("/api/v1/bills"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void findByPatientReturnsAllBillsOfThatPatient() throws Exception {
        when(patientRepository.existsById(7L)).thenReturn(true);
        when(billRepository.findByPatientId(7L)).thenReturn(List.of(bill(1L), bill(2L)));

        mockMvc.perform(get("/api/v1/bills/patient/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void findByPatientReturns404WhenThePatientDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/bills/patient/5"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturnsTheNamesAndTheAmount() throws Exception {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient("Asha")));
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor("Dr Rao")));
        when(billRepository.save(any(Bill.class))).thenAnswer(call -> call.getArgument(0));

        mockMvc.perform(post("/api/v1/bills").contentType(MediaType.APPLICATION_JSON).content(NEW_BILL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patientName").value("Asha"))
                .andExpect(jsonPath("$.doctorName").value("Dr Rao"))
                .andExpect(jsonPath("$.amount").value(500));
    }

    @Test
    void createReturns404AndSavesNothingWhenThePatientDoesNotExist() throws Exception {
        when(doctorRepository.findById(2L)).thenReturn(Optional.of(doctor("Dr Rao")));

        mockMvc.perform(post("/api/v1/bills").contentType(MediaType.APPLICATION_JSON).content(NEW_BILL))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Patient 1 does not exist"));

        verify(billRepository, never()).save(any(Bill.class));
    }

    @Test
    void createReturns404AndSavesNothingWhenTheDoctorDoesNotExist() throws Exception {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient("Asha")));

        mockMvc.perform(post("/api/v1/bills").contentType(MediaType.APPLICATION_JSON).content(NEW_BILL))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Doctor 2 does not exist"));

        verify(billRepository, never()).save(any(Bill.class));
    }

    @Test
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/bills/1"))
                .andExpect(status().isNoContent());

        verify(billRepository).deleteById(1L);
    }

    private static Patient patient(String name) {
        Patient patient = new Patient();
        patient.setName(name);
        return patient;
    }

    private static Doctor doctor(String name) {
        Doctor doctor = new Doctor();
        doctor.setName(name);
        return doctor;
    }

    private static Bill bill(Long id) {
        Bill bill = new Bill();
        bill.setId(id);
        return bill;
    }
}
