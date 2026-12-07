package tn.tp.dev.notification_service;

import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tn.tp.dev.notification_service.dto.AppointmentCreatedEvent;
import tn.tp.dev.notification_service.model.Notification;
import tn.tp.dev.notification_service.service.NotificationService;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration"
})
@AutoConfigureWebTestClient
class NotificationControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private NotificationService notifications;

    private AppointmentCreatedEvent eventFor(String patient) {
        return new AppointmentCreatedEvent(7L, patient, 1L, "Dr. Sami", LocalDateTime.of(2030, 1, 1, 9, 0));
    }

    @Test
    void meReturnsOnlyTheCallersNotifications() {
        notifications.onAppointmentCreated(eventFor("alice"));
        notifications.onAppointmentCreated(eventFor("bob"));

        webTestClient.get().uri("/notifications/me").header("X-User-Name", "alice")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(Notification.class)
                .hasSize(1)
                .value(list -> org.assertj.core.api.Assertions.assertThat(list.get(0).message())
                        .contains("n°7").contains("Dr. Sami").contains("01/01/2030"));
    }

    @Test
    void streamPushesNewNotificationsToTheirRecipient() {
        // SSE headers are only flushed with the first event, so events are published once the request is open.
        Mono.delay(Duration.ofMillis(500)).subscribe(tick -> {
            notifications.onAppointmentCreated(eventFor("dave"));
            notifications.onAppointmentCreated(eventFor("carol"));
        });

        Flux<Notification> stream = webTestClient.get().uri("/notifications/stream")
                .header("X-User-Name", "carol")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .returnResult(Notification.class)
                .getResponseBody();

        StepVerifier.create(stream.take(1))
                .assertNext(n -> org.assertj.core.api.Assertions.assertThat(n.recipient()).isEqualTo("carol"))
                .verifyComplete();
    }
}
