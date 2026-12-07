package tn.tp.dev.doctor_service.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateDoctorRequest(
        @NotBlank String name,
        @NotBlank String specialty,
        @NotBlank String username) {
}
