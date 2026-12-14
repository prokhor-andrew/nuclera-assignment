package com.nuclera.backend.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.nuclera.backend.experiment.ExperimentNotFoundException;
import com.nuclera.backend.experiment.SequenceDesignRejectedException;
import com.nuclera.backend.experiment.api.DesignRejectedProblem;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Turns exceptions into RFC 9457 problem responses. The parent class already
 * covers Spring's own errors (malformed JSON, wrong parameter types, ...).
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler
	ResponseEntity<ProblemDetail> handleNotFound(ExperimentNotFoundException exception) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
		problem.setTitle("Experiment not found");
		return ResponseEntity.status(HttpStatus.NOT_FOUND).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
	}

	@ExceptionHandler
	ResponseEntity<DesignRejectedProblem> handleRejected(SequenceDesignRejectedException exception,
			HttpServletRequest request) {
		HttpStatus status = HttpStatus.UNPROCESSABLE_CONTENT;
		DesignRejectedProblem problem = new DesignRejectedProblem("about:blank", "Sequence design rejected",
				status.value(), exception.getMessage(), request.getRequestURI(),
				exception.analysis().violations(), exception.analysis());
		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(problem);
	}
}
