package org.example.hospitalmanagementapp.Dtos;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.sql.Time;

import java.util.Date;

@Data
public class AppointmentRequestDto {

    private String title;

        @JsonFormat(pattern = "yyyy-MM-dd")
        private Date date;

        @JsonFormat(pattern = "HH:mm:ss")
        private Time time;

        private Long pId;
        private Long dId;
    }

