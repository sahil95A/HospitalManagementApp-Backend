package org.example.hospitalmanagementapp.Controllers;

import org.example.hospitalmanagementapp.Models.Patient;
import org.example.hospitalmanagementapp.Repositories.PatientRepository;
import org.example.hospitalmanagementapp.Services.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Uses the real controller and service with a fake repository, so no database is needed
class PatientControllerTest {

    private static final String NEW_VALUES = """
            {"name": "New name", "age": 31, "gender": "F", "phoneNum": 999}
            """;

    private PatientRepository patientRepository;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        patientRepository = mock(PatientRepository.class);
        PatientController controller = new PatientController(new PatientService(patientRepository));
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void createSavesTheGender() throws Exception {
        when(patientRepository.save(any(Patient.class))).thenAnswer(call -> call.getArgument(0));

        mockMvc.perform(post("/api/v1/patients").contentType(MediaType.APPLICATION_JSON).content(NEW_VALUES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gender").value("F"));
    }

    @Test
    void updateSavesTheNewValuesOnTheExistingPatient() throws Exception {
        Patient saved = new Patient();
        saved.setId(1L);
        saved.setName("Old name");
        saved.setAge(30);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(saved));
        when(patientRepository.save(any(Patient.class))).thenAnswer(call -> call.getArgument(0));

        mockMvc.perform(put("/api/v1/patients/1").contentType(MediaType.APPLICATION_JSON).content(NEW_VALUES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("New name"));

        verify(patientRepository).save(saved);
        assertEquals("New name", saved.getName());
        assertEquals(31, saved.getAge());
        assertEquals("F", saved.getGender());
        assertEquals(999L, saved.getPhoneNum());
    }

    @Test
    void updateReturns404WhenThePatientDoesNotExist() throws Exception {
        when(patientRepository.findById(5L)).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/patients/5").contentType(MediaType.APPLICATION_JSON).content(NEW_VALUES))
                .andExpect(status().isNotFound());

        verify(patientRepository, never()).save(any());
    }

    @Test
    void deleteReturns204WhenItWorks() throws Exception {
        mockMvc.perform(delete("/api/v1/patients/1"))
                .andExpect(status().isNoContent());

        verify(patientRepository).deleteById(1L);
    }

    @Test
    void deleteReturns409WhenThePatientStillHasABill() throws Exception {
        doThrow(new DataIntegrityViolationException("foreign key")).when(patientRepository).deleteById(1L);

        mockMvc.perform(delete("/api/v1/patients/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Patient 1 cannot be deleted because they still have bills or appointments"));
    }
}
