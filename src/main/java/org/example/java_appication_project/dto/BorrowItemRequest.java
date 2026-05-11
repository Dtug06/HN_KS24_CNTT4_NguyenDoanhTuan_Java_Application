package org.example.java_appication_project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BorrowItemRequest(
        @NotNull Long equipmentId,
        @Min(1) int quantity
) {
}
