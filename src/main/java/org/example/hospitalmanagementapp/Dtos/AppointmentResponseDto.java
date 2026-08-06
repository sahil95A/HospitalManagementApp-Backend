package org.example.hospitalmanagementapp.Dtos;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.sql.Time;
import java.util.Date;

@Data
//@EqualsAndHashCode(callSuper = true)
public class AppointmentResponseDto extends BaseModelDto{
    private Long id;
    private String title;
    private Date date;
    private Time time;
    private String patientName;
    private String doctorName;
}