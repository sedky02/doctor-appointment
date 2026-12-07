package tn.tp.dev.auth_service.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tn.tp.dev.auth_service.dto.LoginRequest;
import tn.tp.dev.auth_service.dto.RegisterRequest;
import tn.tp.dev.auth_service.dto.TokenResponse;
import tn.tp.dev.auth_service.dto.UserResponse;
import tn.tp.dev.auth_service.exception.InvalidCredentialsException;
import tn.tp.dev.auth_service.exception.UsernameTakenException;
import tn.tp.dev.auth_service.model.AppUser;
import tn.tp.dev.auth_service.model.Role;
import tn.tp.dev.auth_service.repository.AppUserRepository;
import tn.tp.dev.auth_service.security.JwtService;

@Service
public class AuthService {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository users, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request, Role role) {
        if (users.existsByUsername(request.username())) {
            throw new UsernameTakenException(request.username());
        }
        AppUser saved = users.save(
                new AppUser(request.username(), passwordEncoder.encode(request.password()), role));
        return UserResponse.from(saved);
    }

    public TokenResponse login(LoginRequest request) {
        AppUser user = users.findByUsername(request.username())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new TokenResponse(token, user.getUsername(), user.getRole().name());
    }
}
