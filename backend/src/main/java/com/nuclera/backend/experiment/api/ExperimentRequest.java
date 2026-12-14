package com.nuclera.backend.experiment.api;

import java.util.List;

import com.nuclera.backend.experiment.Experiment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ExperimentRequest(
		@NotBlank @Size(max = 100) String name,
		@NotNull
		@Size(min = Experiment.SEQUENCE_COUNT, max = Experiment.SEQUENCE_COUNT,
				message = "must contain exactly " + Experiment.SEQUENCE_COUNT + " sequences")
		List<@NotBlank @Size(max = 1000) String> sequences) {
}
