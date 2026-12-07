package tn.tp.dev.auth_service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tn.tp.dev.auth_service.dto.LoginRequest;
import tn.tp.dev.auth_service.dto.RegisterRequest;
import tn.tp.dev.auth_service.dto.TokenResponse;
import tn.tp.dev.auth_service.exception.InvalidCredentialsException;
import tn.tp.dev.auth_service.exception.UsernameTakenException;
import tn.tp.dev.auth_service.model.Role;
import tn.tp.dev.auth_service.service.AuthService;

@SpringBootTest(properties = "eureka.client.enabled=false")
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Value("${jwt.secret}")
    private String secret;

    @Test
    void loginIssuesTokenCarryingUsernameAndRole() {
        authService.register(new RegisterRequest("alice", "secret1"), Role.PATIENT);

        TokenResponse response = authService.login(new LoginRequest("alice", "secret1"));

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)))
                .build()
                .parseClaimsJws(response.token())
                .getBody();
        assertThat(claims.getSubject()).isEqualTo("alice");
        assertThat(claims.get("role", String.class)).isEqualTo("PATIENT");
    }

    @Test
    void wrongPasswordIsRejected() {
        authService.register(new RegisterRequest("bob", "secret1"), Role.PATIENT);

        assertThatThrownBy(() -> authService.login(new LoginRequest("bob", "wrong")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void duplicateUsernameIsRejected() {
        authService.register(new RegisterRequest("carol", "secret1"), Role.PATIENT);

        assertThatThrownBy(() -> authService.register(new RegisterRequest("carol", "secret2"), Role.PATIENT))
                .isInstanceOf(UsernameTakenException.class);
    }
}
