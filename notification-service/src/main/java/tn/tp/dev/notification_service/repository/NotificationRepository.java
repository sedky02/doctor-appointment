package tn.tp.dev.notification_service.repository;

import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import tn.tp.dev.notification_service.model.Notification;

@Repository
public class NotificationRepository {

    private final Map<String, Notification> notifications = new ConcurrentHashMap<>();

    public Notification save(Notification notification) {
        notifications.put(notification.id(), notification);
        return notification;
    }

    public Flux<Notification> findAll() {
        return Flux.fromIterable(notifications.values())
                .sort(Comparator.comparing(Notification::createdAt));
    }

    public Flux<Notification> findByRecipient(String recipient) {
        return findAll().filter(n -> n.recipient().equals(recipient));
    }
}
