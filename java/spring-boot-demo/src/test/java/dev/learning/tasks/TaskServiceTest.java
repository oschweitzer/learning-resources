package dev.learning.tasks;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

// Plain unit test: no Spring context, so it runs in milliseconds.
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

	@Mock
	private TaskRepository repository;

	private TaskService service;

	@BeforeEach
	void setUp() {
		service = new TaskService(repository, new TasksProperties(2));
	}

	@Test
	void createSavesTaskWhenUnderTheLimit() {
		given(repository.countByDoneFalse()).willReturn(1L);
		given(repository.save(any(Task.class))).willAnswer(invocation -> invocation.getArgument(0));

		Task task = service.create("Learn Spring");

		assertThat(task.getTitle()).isEqualTo("Learn Spring");
		assertThat(task.isDone()).isFalse();
	}

	@Test
	void createRejectsTaskWhenTheLimitIsReached() {
		given(repository.countByDoneFalse()).willReturn(2L);

		assertThatThrownBy(() -> service.create("One too many")).isInstanceOf(TooManyOpenTasksException.class);
		verify(repository, never()).save(any());
	}

	@Test
	void getThrowsWhenTaskIsMissing() {
		given(repository.findById(42L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> service.get(42L)).isInstanceOf(TaskNotFoundException.class)
			.hasMessage("Task 42 not found");
	}

	@Test
	void markDoneUpdatesTheEntity() {
		Task task = new Task("Ship it");
		given(repository.findById(1L)).willReturn(Optional.of(task));

		assertThat(service.markDone(1L).isDone()).isTrue();
	}

}
