package tn.tp.dev.notification_service.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;
import tn.tp.dev.notification_service.dto.AppointmentCreatedEvent;
import tn.tp.dev.notification_service.model.Notification;
import tn.tp.dev.notification_service.repository.NotificationRepository;

@Service
public class NotificationService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    private final NotificationRepository repository;
    private final Sinks.Many<Notification> liveNotifications = Sinks.many().multicast().directBestEffort();

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public Notification onAppointmentCreated(AppointmentCreatedEvent event) {
        String formattedTime = event.startTime().format(DATE_TIME);
        String patientMessage = "Appointment #%d with %s is confirmed for %s."
                .formatted(event.appointmentId(), event.doctorName(), formattedTime);
        Notification patientNotification = repository.save(
                new Notification(UUID.randomUUID().toString(), event.patientUsername(), patientMessage, LocalDateTime.now()));
        liveNotifications.emitNext(patientNotification, Sinks.EmitFailureHandler.busyLooping(Duration.ofMillis(100)));

        if (event.doctorUsername() != null && !event.doctorUsername().isBlank()) {
            String doctorMessage = "New appointment #%d booked by %s for %s."
                    .formatted(event.appointmentId(), event.patientUsername(), formattedTime);
            Notification doctorNotification = repository.save(
                    new Notification(UUID.randomUUID().toString(), event.doctorUsername(), doctorMessage, LocalDateTime.now()));
            liveNotifications.emitNext(doctorNotification, Sinks.EmitFailureHandler.busyLooping(Duration.ofMillis(100)));
        }

        return patientNotification;
    }

    public Flux<Notification> findAll() {
        return repository.findAll();
    }

    public Flux<Notification> findFor(String recipient) {
        return repository.findByRecipient(recipient);
    }

    public Flux<Notification> streamFor(String recipient) {
        return liveNotifications.asFlux().filter(n -> n.recipient().equals(recipient));
    }
}
