package com.nuclera.backend.experiment;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** The whole application, real service and repository, driven over HTTP. */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class ExperimentApiIntegrationTest {

	/** The accepted example from the exercise, typed in lowercase with spaces to check normalization. */
	private static final List<String> ACCEPTED = List.of(
			"mktayia vrndq gskleA", "MKTAYIAFPTLWGSKLEA", "MKTAYIACIMHYGSKLEA", "MKTAYIADNRQEPGSKLEA",
			"MKTAYIATWFGVLGSKLEA", "MKTAYIAYHCKIMGSKLEA", "MKTAYIASAPLTNGSKLEA", "MKTAYIAQVGDRFEGSKLEA",
			"MKTAYIAWMYNPITGSKLEA", "MKTAYIALKHCSAVGSKLEA", "MKTAYIAEDRTQGNGSKLEA", "MKTAYIAGHSTAVCGSKLEA",
			"MKTAYIAFVIYPWMLGSKLEA", "MKTAYIANQTSRHKDGSKLEA", "MKTAYIAAGCLEVPTGSKLEA", "MKTAYIAMWYFQNRIGSKLEA",
			"MKTAYIADEKRHSTNQGSKLEA", "MKTAYIAVLIMFWYPGGSKLEA", "MKTAYIACASTNQGHRGSKLEA", "MKTAYIAPWIFYEDKVGSKLEA");

	private static final List<String> REJECTED = List.of(
			"MAEGQLFSHRTPVNDK", "MAEGWYCITRTPVNDK", "MAEGDNRGVRTPVNDK", "MAEGKMPAERTPVNDK",
			"MAEGGTSLWYRTPVNDK", "MAEGHCFVIMRTPVNDK", "MAEGNEQDKRRTPVNDK", "MAEGPAVTGSRTPVNDK",
			"MAEGYWMFILVRTPVNDK", "MAEGSQNTHGARTPVNDK", "MAEGEDKRPCVRTPVNDK", "MAEGIMYFWNTRTPVNDK",
			"MAEGAVLGSTPCRTPVNDK", "MAEGRKHDENQYRTPVNDK", "MAEGFWMIVLTSRTPVNDK", "MAEGNQGPAHCERTPVNDK",
			"MAEGKRDEHNQSTRTPVNDK", "MAEGMFWYVILPARTPVNDK", "MAEGCGTSNAQHRRTPVNDK", "MAEGVIDEKWGSYPFRTPVNDK");

	@Autowired
	private MockMvc mvc;

	private static String body(String name, List<String> sequences) {
		String json = sequences.stream().map(s -> "\"" + s + "\"").collect(Collectors.joining(","));
		return "{\"name\":\"%s\",\"sequences\":[%s]}".formatted(name, json);
	}

	private void create(String name) throws Exception {
		mvc.perform(post("/api/experiments").contentType(MediaType.APPLICATION_JSON).content(body(name, ACCEPTED)))
				.andExpect(status().isCreated());
	}

	@Test
	void createsAnAcceptedExperimentAndReadsItBack() throws Exception {
		mvc.perform(post("/api/experiments").contentType(MediaType.APPLICATION_JSON)
				.content(body("  Screen A  ", ACCEPTED)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.name").value("Screen A"));

		mvc.perform(get("/api/experiments/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.analysis.accepted").value(true))
				.andExpect(jsonPath("$.analysis.sequences[0].sequence").value("MKTAYIAVRNDQGSKLEA"))
				.andExpect(jsonPath("$.analysis.sequences[0].middle").value("VRNDQ"));
	}

	@Test
	void rejectsTheRejectedExampleAndStoresNothing() throws Exception {
		mvc.perform(post("/api/experiments").contentType(MediaType.APPLICATION_JSON).content(body("B", REJECTED)))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.violations.length()").value(2));

		mvc.perform(get("/api/experiments"))
				.andExpect(jsonPath("$.items.length()").value(0));
	}

	@Test
	void validatesWithoutStoring() throws Exception {
		String json = body("ignored", REJECTED).replaceFirst("\"name\":\"ignored\",", "");
		mvc.perform(post("/api/experiments/validate").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accepted").value(false))
				.andExpect(jsonPath("$.commonPrefix").value("MAEG"));

		mvc.perform(get("/api/experiments"))
				.andExpect(jsonPath("$.items.length()").value(0));
	}

	@Test
	void pagesThroughExperimentsNewestFirst() throws Exception {
		for (int i = 1; i <= 3; i++) {
			create("Experiment " + i);
		}

		mvc.perform(get("/api/experiments").param("limit", "2"))
				.andExpect(jsonPath("$.items[0].name").value("Experiment 3"))
				.andExpect(jsonPath("$.items[1].name").value("Experiment 2"))
				.andExpect(jsonPath("$.nextCursor").value(2));

		mvc.perform(get("/api/experiments").param("limit", "2").param("cursor", "2"))
				.andExpect(jsonPath("$.items.length()").value(1))
				.andExpect(jsonPath("$.items[0].name").value("Experiment 1"))
				.andExpect(jsonPath("$.nextCursor").isEmpty());
	}

	@Test
	void deletesAnExperiment() throws Exception {
		create("Doomed");

		mvc.perform(delete("/api/experiments/1")).andExpect(status().isNoContent());
		mvc.perform(get("/api/experiments/1")).andExpect(status().isNotFound());
		mvc.perform(delete("/api/experiments/1")).andExpect(status().isNotFound());
	}
}
