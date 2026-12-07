package tn.tp.dev.appointment_service.controller;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.tp.dev.appointment_service.dto.AppointmentResponse;
import tn.tp.dev.appointment_service.dto.CreateAppointmentRequest;
import tn.tp.dev.appointment_service.service.AppointmentService;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    static final String USER_HEADER = "X-User-Name";
    static final String ROLE_HEADER = "X-User-Role";

    private final AppointmentService appointments;

    public AppointmentController(AppointmentService appointments) {
        this.appointments = appointments;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse book(
            @RequestHeader(USER_HEADER) String username, @Valid @RequestBody CreateAppointmentRequest request) {
        return appointments.book(username, request);
    }

    @GetMapping("/me")
    public List<AppointmentResponse> mine(@RequestHeader(USER_HEADER) String username) {
        return appointments.findByPatient(username);
    }

    @GetMapping("/{id}")
    public AppointmentResponse findById(
            @PathVariable Long id,
            @RequestHeader(USER_HEADER) String username,
            @RequestHeader(ROLE_HEADER) String role) {
        return appointments.findById(id, username, !"PATIENT".equals(role));
    }
}
