package com.nuclera.backend.experiment;

import java.time.Instant;
import java.util.List;

public record Experiment(long id, String name, List<String> sequences, Instant createdAt) {

	public static final int SEQUENCE_COUNT = 20;

	public Experiment {
		sequences = List.copyOf(sequences);
	}
}
