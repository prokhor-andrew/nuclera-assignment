package com.nuclera.backend.web;

import java.io.IOException;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Serves the React app that the Docker build copies into {@code static/}.
 *
 * <p>Files that exist (JS, CSS, icons) are served as they are. Any other path
 * that isn't an API call or a file, like {@code /experiments/7}, gets
 * {@code index.html}, so React Router can show that page even when the
 * browser loads or refreshes it directly.
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {

	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler("/**")
				.addResourceLocations("classpath:/static/")
				.resourceChain(true)
				.addResolver(new PathResourceResolver() {
					@Override
					protected Resource getResource(String resourcePath, Resource location) throws IOException {
						if (!resourcePath.isEmpty()) {
							Resource requested = location.createRelative(resourcePath);
							if (requested.exists() && requested.isReadable()) {
								return requested;
							}
						}
						if (resourcePath.startsWith("api/") || resourcePath.contains(".")) {
							return null;
						}
						Resource index = location.createRelative("index.html");
						return index.exists() && index.isReadable() ? index : null;
					}
				});
	}
}
