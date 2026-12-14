package com.nuclera.backend.experiment.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.nuclera.backend.experiment.CursorPage;
import com.nuclera.backend.experiment.Experiment;
import com.nuclera.backend.experiment.ExperimentNotFoundException;
import com.nuclera.backend.experiment.ExperimentService;
import com.nuclera.backend.experiment.SequenceDesignRejectedException;
import com.nuclera.backend.experiment.domain.SequenceAnalysis;
import com.nuclera.backend.experiment.domain.Violation;
import com.nuclera.backend.experiment.domain.ViolationCode;

/** The HTTP layer only: the service is a mock, so these tests check status codes and JSON shapes. */
@WebMvcTest(ExperimentController.class)
class ExperimentControllerTest {

	private static final List<String> SEQUENCES = Collections.nCopies(20, "MKTAYIAVRNDQGSKLEA");

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private ExperimentService service;

	private static String body(String name, int sequenceCount) {
		String sequences = String.join(",", Collections.nCopies(sequenceCount, "\"MKTAYIAVRNDQGSKLEA\""));
		return "{\"name\":\"%s\",\"sequences\":[%s]}".formatted(name, sequences);
	}

	@Test
	void createReturns201WithLocation() throws Exception {
		given(service.create(anyString(), anyList()))
				.willReturn(new Experiment(7, "Screen", SEQUENCES, Instant.parse("2026-12-13T10:00:00Z")));

		mvc.perform(post("/api/experiments").contentType(MediaType.APPLICATION_JSON).content(body("Screen", 20)))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/experiments/7"))
				.andExpect(jsonPath("$.id").value(7))
				.andExpect(jsonPath("$.name").value("Screen"))
				.andExpect(jsonPath("$.createdAt").value("2026-12-13T10:00:00Z"))
				.andExpect(jsonPath("$.analysis.sequences.length()").value(20));
	}

	@Test
	void createReturns400ForInvalidFieldsWithoutCallingTheService() throws Exception {
		mvc.perform(post("/api/experiments").contentType(MediaType.APPLICATION_JSON).content(body(" ", 19)))
				.andExpect(status().isBadRequest())
				.andExpect(header().string("Content-Type", "application/problem+json"))
				.andExpect(jsonPath("$.errors[?(@.field == 'name')].message").value("must not be blank"))
				.andExpect(jsonPath("$.errors[?(@.field == 'sequences')].message")
						.value("must contain exactly 20 sequences"));

		then(service).should(never()).create(any(), any());
	}

	@Test
	void createReturns400ForMalformedJson() throws Exception {
		mvc.perform(post("/api/experiments").contentType(MediaType.APPLICATION_JSON).content("{nope"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void createReturns422WithViolationsWhenTheDesignIsRejected() throws Exception {
		Violation violation = new Violation(ViolationCode.PREFIX_TOO_SHORT, "too short", null);
		SequenceAnalysis analysis = new SequenceAnalysis("MAEG", "RTPVNDK", List.of(), List.of(violation));
		given(service.create(anyString(), anyList())).willThrow(new SequenceDesignRejectedException(analysis));

		mvc.perform(post("/api/experiments").contentType(MediaType.APPLICATION_JSON).content(body("Screen", 20)))
				.andExpect(status().isUnprocessableContent())
				.andExpect(header().string("Content-Type", "application/problem+json"))
				.andExpect(jsonPath("$.status").value(422))
				.andExpect(jsonPath("$.title").value("Sequence design rejected"))
				.andExpect(jsonPath("$.violations[0].code").value("PREFIX_TOO_SHORT"))
				.andExpect(jsonPath("$.analysis.commonPrefix").value("MAEG"))
				.andExpect(jsonPath("$.analysis.accepted").value(false));
	}

	@Test
	void getReturns404ForAnUnknownId() throws Exception {
		given(service.get(99)).willThrow(new ExperimentNotFoundException(99));

		mvc.perform(get("/api/experiments/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Experiment 99 does not exist."));
	}

	@Test
	void listPassesCursorAndLimitAndReturnsTheNextCursor() throws Exception {
		Experiment experiment = new Experiment(5, "Screen", SEQUENCES, Instant.parse("2026-12-13T10:00:00Z"));
		given(service.list(6L, 1)).willReturn(new CursorPage<>(List.of(experiment), 5L));

		mvc.perform(get("/api/experiments").param("cursor", "6").param("limit", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].id").value(5))
				.andExpect(jsonPath("$.items[0].commonPrefix").value("MKTAYIAVRNDQGSKLEA"))
				.andExpect(jsonPath("$.nextCursor").value(5));
	}

	@Test
	void listRejectsALimitAbove100() throws Exception {
		mvc.perform(get("/api/experiments").param("limit", "101"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors[0].field").value("limit"));
	}

	@Test
	void deleteReturns204() throws Exception {
		mvc.perform(delete("/api/experiments/3")).andExpect(status().isNoContent());

		then(service).should().delete(3);
	}

	@Test
	void deleteReturns404ForAnUnknownId() throws Exception {
		willThrow(new ExperimentNotFoundException(3)).given(service).delete(3);

		mvc.perform(delete("/api/experiments/3")).andExpect(status().isNotFound());
	}
}
