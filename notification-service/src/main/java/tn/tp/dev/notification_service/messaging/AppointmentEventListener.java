package tn.tp.dev.notification_service.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tn.tp.dev.notification_service.config.RabbitConfig;
import tn.tp.dev.notification_service.dto.AppointmentCreatedEvent;
import tn.tp.dev.notification_service.service.NotificationService;

@Component
public class AppointmentEventListener {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventListener.class);

    private final NotificationService notifications;

    public AppointmentEventListener(NotificationService notifications) {
        this.notifications = notifications;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void onAppointmentCreated(AppointmentCreatedEvent event) {
        log.info("Notification for {}: appointment {}", event.patientUsername(), event.appointmentId());
        notifications.onAppointmentCreated(event);
    }
}
