/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.snippet;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.Writer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import org.springframework.restdocs.ManualRestDocumentation;
import org.springframework.restdocs.RestDocumentationContext;
import org.springframework.restdocs.templates.TemplateFormats;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.PropertyPlaceholderHelper.PlaceholderResolver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link StandardWriterResolver}.
 *
 * @author Andy Wilkinson
 */
class StandardWriterResolverTests {

	@TempDir
	File temp;

	private final PlaceholderResolverFactory placeholderResolverFactory = mock(PlaceholderResolverFactory.class);

	private final StandardWriterResolver resolver = new StandardWriterResolver(this.placeholderResolverFactory, "UTF-8",
			TemplateFormats.asciidoctor());

	@Test
	void absoluteInput() {
		String absolutePath = new File("foo").getAbsolutePath();
		assertThat(this.resolver.resolveFile(absolutePath, "bar.txt", createContext(absolutePath)))
			.isEqualTo(new File(absolutePath, "bar.txt"));
	}

	@Test
	void configuredOutputAndRelativeInput() {
		File outputDir = new File("foo").getAbsoluteFile();
		assertThat(this.resolver.resolveFile("bar", "baz.txt", createContext(outputDir.getAbsolutePath())))
			.isEqualTo(new File(outputDir, "bar/baz.txt"));
	}

	@Test
	void configuredOutputAndAbsoluteInput() {
		File outputDir = new File("foo").getAbsoluteFile();
		String absolutePath = new File("bar").getAbsolutePath();
		assertThat(this.resolver.resolveFile(absolutePath, "baz.txt", createContext(outputDir.getAbsolutePath())))
			.isEqualTo(new File(absolutePath, "baz.txt"));
	}

	@Test
	void placeholdersAreResolvedInOperationName() throws IOException {
		File outputDirectory = this.temp;
		RestDocumentationContext context = createContext(outputDirectory.getAbsolutePath());
		PlaceholderResolver resolver = mock(PlaceholderResolver.class);
		given(resolver.resolvePlaceholder("a")).willReturn("alpha");
		given(this.placeholderResolverFactory.create(context)).willReturn(resolver);
		try (Writer writer = this.resolver.resolve("{a}", "bravo", context)) {
			assertSnippetLocation(writer, new File(outputDirectory, "alpha/bravo.adoc"));
		}
	}

	@Test
	void placeholdersAreResolvedInSnippetName() throws IOException {
		File outputDirectory = this.temp;
		RestDocumentationContext context = createContext(outputDirectory.getAbsolutePath());
		PlaceholderResolver resolver = mock(PlaceholderResolver.class);
		given(resolver.resolvePlaceholder("b")).willReturn("bravo");
		given(this.placeholderResolverFactory.create(context)).willReturn(resolver);
		try (Writer writer = this.resolver.resolve("alpha", "{b}", context)) {
			assertSnippetLocation(writer, new File(outputDirectory, "alpha/bravo.adoc"));
		}
	}

	private RestDocumentationContext createContext(String outputDir) {
		ManualRestDocumentation manualRestDocumentation = new ManualRestDocumentation(outputDir);
		manualRestDocumentation.beforeTest(getClass(), "example");
		RestDocumentationContext context = manualRestDocumentation.beforeOperation();
		return context;
	}

	private void assertSnippetLocation(Writer writer, File expectedLocation) throws IOException {
		writer.write("test");
		writer.flush();
		assertThat(expectedLocation).exists();
		assertThat(FileCopyUtils.copyToString(new FileReader(expectedLocation))).isEqualTo("test");
	}

}
