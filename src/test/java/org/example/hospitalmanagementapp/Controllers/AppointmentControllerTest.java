package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Repositories.AppointmentRepository;
import org.example.hospitalmanagementapp.Services.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Uses the real controller and service with a fake repository, so no database is needed
class AppointmentControllerTest {

    private AppointmentRepository appointmentRepository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        appointmentRepository = mock(AppointmentRepository.class);
        AppointmentController controller = new AppointmentController(new AppointmentService(appointmentRepository));
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void deleteReturns204WhenItWorks() throws Exception {
        mockMvc.perform(delete("/api/v1/appointments/1"))
                .andExpect(status().isNoContent());

        verify(appointmentRepository).deleteById(1L);
    }
}
