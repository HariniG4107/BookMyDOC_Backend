package com.bookmydoc.dto;

import com.bookmydoc.entity.Appointment;
import com.bookmydoc.entity.AppointmentStatus;
import java.time.LocalDateTime;

public record AppointmentResponse(Long id, Long doctorId, String doctorName,
                                  Long patientId, String patientName,
                                  LocalDateTime appointmentTime,
                                  AppointmentStatus status, LocalDateTime createdAt) {
    public static AppointmentResponse from(Appointment a) {
        return new AppointmentResponse(a.getId(),
                a.getDoctor().getId(), a.getDoctor().getName(),
                a.getPatient().getId(), a.getPatient().getName(),
                a.getAppointmentTime(), a.getStatus(), a.getCreatedAt());
    }
}