package dev.learning.tasks;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

// Web slice: only MVC beans (controller, advice, JSON) are loaded. The service is a Mockito mock.
@WebMvcTest(TaskController.class)
class TaskControllerTest {

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private TaskService service;

	@Test
	void postCreatesTaskAndReturnsLocation() {
		Task task = new Task("Write tests");
		ReflectionTestUtils.setField(task, "id", 1L);
		given(service.create("Write tests")).willReturn(task);

		assertThat(mvc.post().uri("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("""
				{"title": "Write tests"}
				"""))
			.hasStatus(HttpStatus.CREATED)
			.hasHeader("Location", "http://localhost/api/tasks/1")
			.bodyJson()
			.extractingPath("$.title")
			.isEqualTo("Write tests");
	}

	@Test
	void getUnknownTaskReturns404ProblemDetail() {
		given(service.get(99L)).willThrow(new TaskNotFoundException(99L));

		assertThat(mvc.get().uri("/api/tasks/99"))
			.hasStatus(HttpStatus.NOT_FOUND)
			.bodyJson()
			.extractingPath("$.detail")
			.isEqualTo("Task 99 not found");
	}

	@Test
	void postWithBlankTitleReturns400() {
		assertThat(mvc.post().uri("/api/tasks").contentType(MediaType.APPLICATION_JSON).content("""
				{"title": "  "}
				"""))
			.hasStatus(HttpStatus.BAD_REQUEST);
	}

}
