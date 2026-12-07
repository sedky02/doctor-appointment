package tn.tp.dev.auth_service.dto;

import tn.tp.dev.auth_service.model.AppUser;

public record UserResponse(Long id, String username, String role) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getRole().name());
    }
}
