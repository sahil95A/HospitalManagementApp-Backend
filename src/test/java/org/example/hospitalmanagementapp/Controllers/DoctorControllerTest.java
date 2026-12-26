package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Repositories.DoctorRepository;
import org.example.hospitalmanagementapp.Services.DoctorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Uses the real controller and service with a fake repository, so no database is needed
class DoctorControllerTest {

    private DoctorRepository doctorRepository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        doctorRepository = mock(DoctorRepository.class);
        DoctorController controller = new DoctorController(new DoctorService(doctorRepository));
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void deleteReturns204WhenItWorks() throws Exception {
        mockMvc.perform(delete("/api/v1/doctors/1"))
                .andExpect(status().isNoContent());

        verify(doctorRepository).deleteById(1L);
    }

    @Test
    void deleteReturns409WhenTheDoctorStillHasABill() throws Exception {
        doThrow(new DataIntegrityViolationException("foreign key")).when(doctorRepository).deleteById(1L);

        mockMvc.perform(delete("/api/v1/doctors/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Doctor 1 cannot be deleted because they still have bills or appointments"));
    }
}
