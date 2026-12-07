package tn.tp.dev.notification_service.model;

import java.time.LocalDateTime;

public record Notification(String id, String recipient, String message, LocalDateTime createdAt) {
}
