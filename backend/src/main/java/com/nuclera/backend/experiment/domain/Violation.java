package com.nuclera.backend.experiment.domain;

/**
 * One broken design rule.
 *
 * @param sequenceIndex zero-based index of the offending sequence, or null when
 *                      the rule applies to the whole set (prefix, postfix)
 */
public record Violation(
		ViolationCode code,
		String message,
		Integer sequenceIndex) {
}
