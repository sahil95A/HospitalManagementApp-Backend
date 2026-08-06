package org.example.hospitalmanagementapp.Dtos;

import lombok.Data;

@Data
public class BillResponseDto {
    private String patientName;
    private String doctorName;
    private Double amount;
    private String billStatus;
}
