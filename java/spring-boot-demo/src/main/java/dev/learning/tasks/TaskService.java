package dev.learning.tasks;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// A singleton bean, the equivalent of an @Injectable() provider. Dependencies arrive through the constructor.
@Service
@Transactional(readOnly = true)
public class TaskService {

	private final TaskRepository repository;

	private final TasksProperties properties;

	public TaskService(TaskRepository repository, TasksProperties properties) {
		this.repository = repository;
		this.properties = properties;
	}

	public List<Task> findAll() {
		return repository.findAll();
	}

	public Task get(long id) {
		return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
	}

	@Transactional
	public Task create(String title) {
		if (repository.countByDoneFalse() >= properties.maxOpen()) {
			throw new TooManyOpenTasksException(properties.maxOpen());
		}
		return repository.save(new Task(title));
	}

	// No save() call: the entity is managed inside the transaction, so JPA flushes the change on commit.
	@Transactional
	public Task markDone(long id) {
		Task task = get(id);
		task.markDone();
		return task;
	}

	@Transactional
	public void delete(long id) {
		repository.delete(get(id));
	}

}
