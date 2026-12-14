package com.nuclera.backend.experiment.api;

import java.time.Instant;

import com.nuclera.backend.experiment.Experiment;
import com.nuclera.backend.experiment.domain.SequenceAnalysis;
import com.nuclera.backend.experiment.domain.SequenceDesign;

/** An experiment as shown in the list: no sequences, just what they share. */
public record ExperimentSummary(long id, String name, Instant createdAt, String commonPrefix, String commonPostfix) {

	public static ExperimentSummary from(Experiment experiment) {
		SequenceAnalysis analysis = SequenceDesign.analyze(experiment.sequences());
		return new ExperimentSummary(experiment.id(), experiment.name(), experiment.createdAt(),
				analysis.commonPrefix(), analysis.commonPostfix());
	}
}
