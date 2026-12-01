package dev.learning.tasks;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Smoke test: the whole context (database, web layer, config binding) must start.
@SpringBootTest
class TasksApplicationTests {

	@Test
	void contextLoads() {
	}

}
