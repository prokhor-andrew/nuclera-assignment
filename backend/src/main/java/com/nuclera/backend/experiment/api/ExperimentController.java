package com.nuclera.backend.experiment.api;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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

	@Operation(summary = "List experiments, newest first")
	@GetMapping
	public CursorPage<ExperimentSummary> list(
			@RequestParam(required = false) @Positive Long cursor,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int limit) {
		return service.list(cursor, limit).map(ExperimentSummary::from);
	}

	@Operation(summary = "Get one experiment")
	@ApiResponse(responseCode = "200")
	@ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@GetMapping("/{id}")
	public ExperimentResponse get(@PathVariable long id) {
		return ExperimentResponse.from(service.get(id));
	}

	@Operation(summary = "Create an experiment if its sequences meet the design criteria")
	@ApiResponse(responseCode = "201")
	@ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@ApiResponse(responseCode = "422", content = @Content(schema = @Schema(implementation = DesignRejectedProblem.class)))
	@PostMapping
	public ResponseEntity<ExperimentResponse> create(@Valid @RequestBody ExperimentRequest request) {
		Experiment experiment = service.create(request.name(), request.sequences());
		return ResponseEntity.created(URI.create("/api/experiments/" + experiment.id()))
				.body(ExperimentResponse.from(experiment));
	}

	@Operation(summary = "Check sequences against the design criteria without creating anything")
	@ApiResponse(responseCode = "200")
	@ApiResponse(responseCode = "400", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@PostMapping("/validate")
	public SequenceAnalysis validate(@Valid @RequestBody SequencesRequest request) {
		return service.validate(request.sequences());
	}

	@Operation(summary = "Delete an experiment")
	@ApiResponse(responseCode = "204")
	@ApiResponse(responseCode = "404", content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable long id) {
		service.delete(id);
	}
}
