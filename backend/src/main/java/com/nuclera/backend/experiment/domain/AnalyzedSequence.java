package com.nuclera.backend.experiment.domain;

/**
 * A sequence split into common prefix, middle and common postfix.
 */
public record AnalyzedSequence(String sequence, String prefix, String middle, String postfix) {
}
