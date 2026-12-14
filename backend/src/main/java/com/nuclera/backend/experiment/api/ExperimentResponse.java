package com.nuclera.backend.experiment.api;

import java.time.Instant;

import com.nuclera.backend.experiment.Experiment;
import com.nuclera.backend.experiment.domain.SequenceAnalysis;
import com.nuclera.backend.experiment.domain.SequenceDesign;

/** A single experiment with every sequence split into prefix, middle and postfix. */
public record ExperimentResponse(long id, String name, Instant createdAt, SequenceAnalysis analysis) {

	public static ExperimentResponse from(Experiment experiment) {
		return new ExperimentResponse(experiment.id(), experiment.name(), experiment.createdAt(),
				SequenceDesign.analyze(experiment.sequences()));
	}
}
