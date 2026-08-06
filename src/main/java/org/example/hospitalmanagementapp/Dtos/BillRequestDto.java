package org.example.hospitalmanagementapp.Dtos;

import lombok.Data;

@Data
public class BillRequestDto extends BaseModelDto {
    private Long patientId;
    private Long doctorId;
    private Double amount;
    private String billStatus;
}
