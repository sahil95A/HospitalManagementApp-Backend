package org.example.hospitalmanagementapp.Models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Doctor extends BaseModel {

    private String name;
    private int age;
    private Long phoneNum;
    private String gender;
    private String speciality;

//    // In Doctor.java
//    @OneToMany(mappedBy = "doctor")
//    @JsonIgnoreProperties("doctor")
//    private List<Appointment> appointments;
}
