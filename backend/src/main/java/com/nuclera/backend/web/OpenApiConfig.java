package com.nuclera.backend.web;

import java.util.ArrayList;

import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	/**
	 * Our records always serialize every field (null included), so every
	 * property is required. Without this the generated TypeScript types would
	 * mark every field optional. ProblemDetail is Spring's class, left as is.
	 */
	@Bean
	OpenApiCustomizer requireAllProperties() {
		return openApi -> {
			openApi.info(new Info().title("Experiments API").version("1.0"));
			openApi.getComponents().getSchemas().forEach((name, schema) -> {
				if (!name.equals("ProblemDetail") && schema.getProperties() != null) {
					schema.setRequired(new ArrayList<>(schema.getProperties().keySet()));
				}
			});
		};
	}
}
