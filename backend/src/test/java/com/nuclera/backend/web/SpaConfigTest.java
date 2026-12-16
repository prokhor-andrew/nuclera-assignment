package com.nuclera.backend.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Uses the stand-in index.html from src/test/resources/static. */
@SpringBootTest
@AutoConfigureMockMvc
class SpaConfigTest {

	@Autowired
	private MockMvc mvc;

	/** Spring Boot's welcome page forwards "/" to index.html; MockMvc records the forward instead of following it. */
	@Test
	void servesTheAppAtTheRoot() throws Exception {
		mvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(forwardedUrl("index.html"));
	}

	@Test
	void servesTheAppForClientSideRoutes() throws Exception {
		mvc.perform(get("/experiments/7"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("test app")));
	}

	@Test
	void doesNotServeTheAppForMissingFiles() throws Exception {
		mvc.perform(get("/assets/missing.js")).andExpect(status().isNotFound());
	}

	@Test
	void doesNotServeTheAppForUnknownApiPaths() throws Exception {
		mvc.perform(get("/api/nope"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void keepsTheApiDocsReachable() throws Exception {
		mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
	}
}
