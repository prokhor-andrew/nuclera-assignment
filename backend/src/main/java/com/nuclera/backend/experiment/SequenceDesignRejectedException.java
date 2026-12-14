package com.nuclera.backend.experiment;

import com.nuclera.backend.experiment.domain.SequenceAnalysis;

public class SequenceDesignRejectedException extends RuntimeException {

	private final transient SequenceAnalysis analysis;

	public SequenceDesignRejectedException(SequenceAnalysis analysis) {
		super("The sequences do not meet the design criteria.");
		this.analysis = analysis;
	}

	public SequenceAnalysis analysis() {
		return analysis;
	}
}
