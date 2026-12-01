package dev.learning.tasks;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

// The root "module": component scanning picks up every @Component/@Service/@RestController below this package.
@SpringBootApplication
@ConfigurationPropertiesScan
public class TasksApplication {

	public static void main(String[] args) {
		SpringApplication.run(TasksApplication.class, args);
	}

}
