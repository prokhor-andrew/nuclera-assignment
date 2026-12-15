package com.nuclera.backend.experiment.domain;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * One broken design rule.
 *
 * @param sequenceIndex zero-based index of the offending sequence, or null when
 *                      the rule applies to the whole set (prefix, postfix)
 */
public record Violation(
		ViolationCode code,
		String message,
		@Schema(types = { "integer", "null" }, format = "int32") Integer sequenceIndex) {
}
