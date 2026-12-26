package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Models.Bill;
import org.example.hospitalmanagementapp.Repositories.BillRepository;
import org.example.hospitalmanagementapp.Repositories.DoctorRepository;
import org.example.hospitalmanagementapp.Repositories.PatientRepository;
import org.example.hospitalmanagementapp.Services.BillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Uses the real controller and service with fake repositories, so no database is needed
class BillControllerTest {

    private BillRepository billRepository;
    private PatientRepository patientRepository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        billRepository = mock(BillRepository.class);
        patientRepository = mock(PatientRepository.class);
        BillService billService = new BillService(billRepository, patientRepository, mock(DoctorRepository.class));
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
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/v1/bills/1"))
                .andExpect(status().isNoContent());

        verify(billRepository).deleteById(1L);
    }

    private static Bill bill(Long id) {
        Bill bill = new Bill();
        bill.setId(id);
        return bill;
    }
}
