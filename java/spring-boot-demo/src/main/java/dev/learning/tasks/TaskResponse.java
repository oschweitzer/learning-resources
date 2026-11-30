package dev.learning.tasks;

import java.time.Instant;

// The API never exposes the entity itself, so the database model can change without breaking clients.
public record TaskResponse(long id, String title, boolean done, Instant createdAt) {

	public static TaskResponse from(Task task) {
		return new TaskResponse(task.getId(), task.getTitle(), task.isDone(), task.getCreatedAt());
	}

}
