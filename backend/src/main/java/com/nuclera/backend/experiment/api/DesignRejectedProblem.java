package com.nuclera.backend.experiment.api;

import java.util.List;

import com.nuclera.backend.experiment.domain.SequenceAnalysis;
import com.nuclera.backend.experiment.domain.Violation;

/**
 * The 422 body when an experiment is rejected: an RFC 9457 problem plus the
 * broken rules and the full analysis, so the client can show what to fix.
 */
public record DesignRejectedProblem(
		String type,
		String title,
		int status,
		String detail,
		String instance,
		List<Violation> violations,
		SequenceAnalysis analysis) {
}
