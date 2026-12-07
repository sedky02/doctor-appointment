package tn.tp.dev.auth_service.dto;

public record TokenResponse(String token, String username, String role) {
}
