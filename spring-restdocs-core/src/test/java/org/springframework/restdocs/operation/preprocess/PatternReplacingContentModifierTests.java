/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.operation.preprocess;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link PatternReplacingContentModifier}.
 *
 * @author Andy Wilkinson
 */
class PatternReplacingContentModifierTests {

	@Test
	void patternsAreReplaced() {
		Pattern pattern = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}",
				Pattern.CASE_INSENSITIVE);
		PatternReplacingContentModifier contentModifier = new PatternReplacingContentModifier(pattern, "<<uuid>>");
		assertThat(
				contentModifier.modifyContent("{\"id\" : \"CA761232-ED42-11CE-BACD-00AA0057B223\"}".getBytes(), null))
			.isEqualTo("{\"id\" : \"<<uuid>>\"}".getBytes());
	}

	@Test
	void contentThatDoesNotMatchIsUnchanged() {
		Pattern pattern = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}",
				Pattern.CASE_INSENSITIVE);
		PatternReplacingContentModifier contentModifier = new PatternReplacingContentModifier(pattern, "<<uuid>>");
		assertThat(contentModifier.modifyContent("{\"id\" : \"CA76-ED42-11CE-BACD\"}".getBytes(), null))
			.isEqualTo("{\"id\" : \"CA76-ED42-11CE-BACD\"}".getBytes());
	}

	@Test
	void whenPatternHasAGroupOnlyTheFirstGroupIsReplaced() {
		Pattern pattern = Pattern.compile("\"id\":\"([^\"]+)\"");
		PatternReplacingContentModifier contentModifier = new PatternReplacingContentModifier(pattern, "<<id>>");
		assertThat(contentModifier.modifyContent("{\"id\":\"abc\",\"name\":\"alpha\"}".getBytes(), null))
			.isEqualTo("{\"id\":\"<<id>>\",\"name\":\"alpha\"}".getBytes());
	}

	@Test
	void matchInWhichTheFirstGroupDoesNotParticipateIsUnchanged() {
		Pattern pattern = Pattern.compile("\"id\":\"([^\"]+)\"|\"created\":\"[^\"]+\"");
		PatternReplacingContentModifier contentModifier = new PatternReplacingContentModifier(pattern, "<<masked>>");
		assertThat(contentModifier.modifyContent("{\"created\":\"2026-10-16\",\"id\":\"abc\"}".getBytes(), null))
			.isEqualTo("{\"created\":\"2026-10-16\",\"id\":\"<<masked>>\"}".getBytes());
	}

	@Test
	void matchInWhichAnOptionalFirstGroupIsAbsentIsUnchanged() {
		Pattern pattern = Pattern.compile("[0-9]+(-SNAPSHOT)?");
		PatternReplacingContentModifier contentModifier = new PatternReplacingContentModifier(pattern, "-RELEASE");
		assertThat(contentModifier.modifyContent("1.0 2.0-SNAPSHOT".getBytes(), null))
			.isEqualTo("1.0 2.0-RELEASE".getBytes());
	}

	@Test
	void encodingIsPreservedUsingCharsetFromContentType() {
		String japaneseContent = "\u30b3\u30f3\u30c6\u30f3\u30c4";
		Pattern pattern = Pattern.compile("[0-9]+");
		PatternReplacingContentModifier contentModifier = new PatternReplacingContentModifier(pattern, "<<number>>");
		assertThat(contentModifier.modifyContent((japaneseContent + " 123").getBytes(),
				new MediaType("text", "plain", Charset.forName("UTF-8"))))
			.isEqualTo((japaneseContent + " <<number>>").getBytes());
	}

	@Test
	void encodingIsPreservedUsingFallbackCharset() {
		String japaneseContent = "\u30b3\u30f3\u30c6\u30f3\u30c4";
		Pattern pattern = Pattern.compile("[0-9]+");
		PatternReplacingContentModifier contentModifier = new PatternReplacingContentModifier(pattern, "<<number>>",
				StandardCharsets.UTF_8);
		assertThat(contentModifier.modifyContent((japaneseContent + " 123").getBytes(), new MediaType("text", "plain")))
			.isEqualTo((japaneseContent + " <<number>>").getBytes());
	}

}
