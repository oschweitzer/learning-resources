package dev.learning.tasks;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Task {

	@Id
	@GeneratedValue
	private Long id;

	@Column(nullable = false)
	private String title;

	private boolean done;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	// JPA needs a no-arg constructor. Protected keeps it out of application code.
	protected Task() {
	}

	public Task(String title) {
		this.title = title;
		this.createdAt = Instant.now();
	}

	public void markDone() {
		this.done = true;
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public boolean isDone() {
		return done;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

}
