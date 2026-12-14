package com.nuclera.backend.experiment.api;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.nuclera.backend.experiment.CursorPage;
import com.nuclera.backend.experiment.Experiment;
import com.nuclera.backend.experiment.ExperimentService;
import com.nuclera.backend.experiment.domain.SequenceAnalysis;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/experiments")
public class ExperimentController {

	private final ExperimentService service;

	public ExperimentController(ExperimentService service) {
		this.service = service;
	}

	@GetMapping
	public CursorPage<ExperimentSummary> list(
			@RequestParam(required = false) @Positive Long cursor,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
		return service.list(cursor, limit).map(ExperimentSummary::from);
	}

	@GetMapping("/{id}")
	public ExperimentResponse get(@PathVariable long id) {
		return ExperimentResponse.from(service.get(id));
	}

	@PostMapping
	public ResponseEntity<ExperimentResponse> create(@Valid @RequestBody ExperimentRequest request) {
		Experiment experiment = service.create(request.name(), request.sequences());
		return ResponseEntity.created(URI.create("/api/experiments/" + experiment.id()))
				.body(ExperimentResponse.from(experiment));
	}

	@PostMapping("/validate")
	public SequenceAnalysis validate(@Valid @RequestBody SequencesRequest request) {
		return service.validate(request.sequences());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable long id) {
		service.delete(id);
	}
}
