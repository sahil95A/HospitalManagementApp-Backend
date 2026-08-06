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
public class Patient extends BaseModel{

    private String name;
    private int age;
    private Long phoneNum;
    private String gender;

    @OneToMany(mappedBy = "patient")
    @JsonIgnoreProperties("patient")
    private List<Appointment> appointments;




}
