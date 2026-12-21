package com.bookmydoc.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingRequest(
        @NotNull(message = "doctorId is required") Long doctorId,
        @NotNull(message = "patientId is required") Long patientId,
        @NotNull(message = "appointmentTime is required") LocalDateTime appointmentTime) {
}