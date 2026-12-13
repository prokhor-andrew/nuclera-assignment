package com.nuclera.backend.experiment.domain;

import java.util.List;

/**
 * @param accepted true when no rule is broken; always equal to {@code violations.isEmpty()}
 */
public record SequenceAnalysis(
		String commonPrefix,
		String commonPostfix,
		List<AnalyzedSequence> sequences,
		List<Violation> violations,
		boolean accepted) {

	public SequenceAnalysis {
		sequences = List.copyOf(sequences);
		violations = List.copyOf(violations);
		if (accepted != violations.isEmpty()) {
			throw new IllegalArgumentException("accepted must be true exactly when there are no violations");
		}
	}

	public SequenceAnalysis(String commonPrefix, String commonPostfix, List<AnalyzedSequence> sequences,
			List<Violation> violations) {
		this(commonPrefix, commonPostfix, sequences, violations, violations.isEmpty());
	}
}
