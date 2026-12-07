package tn.tp.dev.notification_service.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import tn.tp.dev.notification_service.model.Notification;
import tn.tp.dev.notification_service.service.NotificationService;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private static final String USER_HEADER = "X-User-Name";

    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public Flux<Notification> all() {
        return notifications.findAll();
    }

    @GetMapping("/me")
    public Flux<Notification> mine(@RequestHeader(USER_HEADER) String username) {
        return notifications.findFor(username);
    }

    @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Notification> stream(@RequestHeader(USER_HEADER) String username) {
        return notifications.streamFor(username);
    }
}
