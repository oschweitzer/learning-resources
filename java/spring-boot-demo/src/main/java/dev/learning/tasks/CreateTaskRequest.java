package dev.learning.tasks;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Validated by @Valid in the controller, like a class-validator DTO behind ValidationPipe.
public record CreateTaskRequest(@NotBlank @Size(max = 100) String title) {
}
