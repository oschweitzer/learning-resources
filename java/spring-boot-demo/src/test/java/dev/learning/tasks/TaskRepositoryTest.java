package dev.learning.tasks;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

// JPA slice on an in-memory H2 database. Each test runs in a transaction that is rolled back.
@DataJpaTest
class TaskRepositoryTest {

	@Autowired
	private TaskRepository repository;

	@Test
	void countByDoneFalseIgnoresFinishedTasks() {
		Task done = new Task("Old task");
		done.markDone();
		repository.save(done);
		repository.save(new Task("Open task"));

		assertThat(repository.countByDoneFalse()).isEqualTo(1);
	}

}
