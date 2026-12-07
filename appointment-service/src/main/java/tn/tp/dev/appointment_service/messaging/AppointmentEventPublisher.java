package tn.tp.dev.appointment_service.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tn.tp.dev.appointment_service.config.RabbitConfig;
import tn.tp.dev.appointment_service.dto.AppointmentCreatedEvent;

@Component
public class AppointmentEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public AppointmentEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    // A broker outage must not undo a booking that is already confirmed in the database.
    public void publishCreated(AppointmentCreatedEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.APPOINTMENT_CREATED_KEY, event);
        } catch (AmqpException e) {
            log.error("Could not publish appointment.created for appointment {}", event.appointmentId(), e);
        }
    }
}
