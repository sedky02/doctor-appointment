package tn.tp.dev.auth_service.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import tn.tp.dev.auth_service.model.AppUser;
import tn.tp.dev.auth_service.model.Role;
import tn.tp.dev.auth_service.repository.AppUserRepository;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seed("admin", "admin123", Role.ADMIN);
        seed("dr.sami", "doctor123", Role.DOCTOR);
        seed("dr.leila", "doctor123", Role.DOCTOR);
    }

    private void seed(String username, String password, Role role) {
        users.save(new AppUser(username, passwordEncoder.encode(password), role));
    }
}
