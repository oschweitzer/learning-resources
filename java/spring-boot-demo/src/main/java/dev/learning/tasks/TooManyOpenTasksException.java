package dev.learning.tasks;

public class TooManyOpenTasksException extends RuntimeException {

	public TooManyOpenTasksException(int maxOpen) {
		super("You already have " + maxOpen + " open tasks");
	}

}
