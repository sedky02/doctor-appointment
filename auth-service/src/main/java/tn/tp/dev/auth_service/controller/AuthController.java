package tn.tp.dev.auth_service.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.tp.dev.auth_service.dto.LoginRequest;
import tn.tp.dev.auth_service.dto.RegisterRequest;
import tn.tp.dev.auth_service.dto.TokenResponse;
import tn.tp.dev.auth_service.dto.UserResponse;
import tn.tp.dev.auth_service.model.Role;
import tn.tp.dev.auth_service.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerPatient(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request, Role.PATIENT);
    }

    @PostMapping("/register-doctor")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse registerDoctor(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request, Role.DOCTOR);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
