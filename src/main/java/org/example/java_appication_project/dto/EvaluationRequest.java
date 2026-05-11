package org.example.java_appication_project.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record EvaluationRequest(
        @NotBlank String evaluation,
        @NotEmpty List<@Valid BorrowItemRequest> items
) {
}
