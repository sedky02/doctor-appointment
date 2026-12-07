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
        String message = "Votre rendez-vous n°%d avec %s est confirmé pour le %s."
                .formatted(event.appointmentId(), event.doctorName(), event.startTime().format(DATE_TIME));
        Notification notification = repository.save(
                new Notification(UUID.randomUUID().toString(), event.patientUsername(), message, LocalDateTime.now()));
        liveNotifications.emitNext(notification, Sinks.EmitFailureHandler.busyLooping(Duration.ofMillis(100)));
        return notification;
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
