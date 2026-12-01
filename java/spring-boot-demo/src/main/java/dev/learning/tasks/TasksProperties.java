package dev.learning.tasks;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Typed config bound from app.tasks.* in application.properties (the NestJS ConfigService, but checked at startup).
@ConfigurationProperties("app.tasks")
public record TasksProperties(int maxOpen) {
}
