package dev.learning.tasks;

import org.springframework.data.jpa.repository.JpaRepository;

// No implementation to write: Spring Data generates it, and derives the query from the method name.
public interface TaskRepository extends JpaRepository<Task, Long> {

	long countByDoneFalse();

}
