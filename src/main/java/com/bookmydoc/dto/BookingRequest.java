package com.bookmydoc.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingRequest(
        @NotNull(message = "is required") Long doctorId,
        @NotNull(message = "is required") Long patientId,
        @NotNull(message = "is required") LocalDateTime appointmentTime) {
}