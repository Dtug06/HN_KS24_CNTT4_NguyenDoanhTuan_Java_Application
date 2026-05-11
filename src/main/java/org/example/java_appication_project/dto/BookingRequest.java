package org.example.java_appication_project.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRequest(
        @NotNull Long departmentId,
        @NotNull Long lecturerId,
        @NotNull LocalDate sessionDate,
        @NotNull LocalTime sessionTime
) {
}
