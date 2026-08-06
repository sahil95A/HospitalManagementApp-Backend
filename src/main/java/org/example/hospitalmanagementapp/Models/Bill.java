package org.example.hospitalmanagementapp.Models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Bill extends BaseModel{
    @ManyToOne
    private Patient patient;
    @ManyToOne
    private Doctor doctor;

    private double amount;
    private String billStatus;
}
