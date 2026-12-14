package com.nuclera.backend.experiment;

public class ExperimentNotFoundException extends RuntimeException {

	public ExperimentNotFoundException(long id) {
		super("Experiment %d does not exist.".formatted(id));
	}
}
