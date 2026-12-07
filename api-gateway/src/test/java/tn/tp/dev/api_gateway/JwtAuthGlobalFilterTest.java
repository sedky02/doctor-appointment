package tn.tp.dev.api_gateway;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureWebTestClient
class JwtAuthGlobalFilterTest {

    @Autowired
    private WebTestClient client;

    @Value("${jwt.secret}")
    private String secret;

    private String token(String username, String role, long validForMillis) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .addClaims(Map.of("role", role))
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + validForMillis))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret)), SignatureAlgorithm.HS256)
                .compact();
    }

    private WebTestClient.ResponseSpec call(HttpMethod method, String path, String bearer) {
        WebTestClient.RequestBodySpec request = client.method(method).uri(path);
        if (bearer != null) {
            request.header("Authorization", "Bearer " + bearer);
        }
        return request.exchange();
    }

    @Test
    void missingTokenIsUnauthorized() {
        call(HttpMethod.GET, "/doctors", null).expectStatus().isUnauthorized();
    }

    @Test
    void tamperedTokenIsUnauthorized() {
        call(HttpMethod.GET, "/doctors", token("alice", "PATIENT", 60_000) + "x").expectStatus().isUnauthorized();
    }

    @Test
    void expiredTokenIsUnauthorized() {
        call(HttpMethod.GET, "/doctors", token("alice", "PATIENT", -60_000)).expectStatus().isUnauthorized();
    }

    @Test
    void patientCannotCreateDoctor() {
        call(HttpMethod.POST, "/doctors", token("alice", "PATIENT", 60_000)).expectStatus().isForbidden();
    }

    @Test
    void doctorCannotBookAppointment() {
        call(HttpMethod.POST, "/appointments", token("dr.sami", "DOCTOR", 60_000)).expectStatus().isForbidden();
    }

    @Test
    void patientCannotReadAllNotifications() {
        call(HttpMethod.GET, "/notifications", token("alice", "PATIENT", 60_000)).expectStatus().isForbidden();
    }

    @Test
    void allowedRoleIsRoutedToTheService() {
        // No doctor-service instance is registered in this test, so a request that passed the filter ends in 503.
        call(HttpMethod.POST, "/doctors", token("admin", "ADMIN", 60_000))
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void loginIsPublic() {
        call(HttpMethod.POST, "/auth/login", null).expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void internalEndpointsAreNotRouted() {
        call(HttpMethod.PUT, "/internal/slots/1/reserve", token("admin", "ADMIN", 60_000))
                .expectStatus().isNotFound();
    }
}
