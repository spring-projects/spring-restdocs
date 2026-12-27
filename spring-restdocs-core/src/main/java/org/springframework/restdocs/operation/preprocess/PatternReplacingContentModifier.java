/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.operation.preprocess;

import java.nio.charset.Charset;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

import org.springframework.http.MediaType;

/**
 * A {@link ContentModifier} that modifies the content by replacing occurrences of a
 * regular expression {@link Pattern}.
 *
 * @author Andy Wilkinson
 * @author Dewet Diener
 */
class PatternReplacingContentModifier implements ContentModifier {

	private final Pattern pattern;

	private final String replacement;

	private final Charset fallbackCharset;

	/**
	 * Creates a new {@link PatternReplacingContentModifier} that will replace occurrences
	 * of the given {@code pattern} with the given {@code replacement}. The content is
	 * handled using the charset from its content type. When no content type is specified
	 * the JVM's {@link Charset#defaultCharset() default charset is used}.
	 * @param pattern the pattern
	 * @param replacement the replacement
	 */
	PatternReplacingContentModifier(Pattern pattern, String replacement) {
		this(pattern, replacement, Charset.defaultCharset());
	}

	/**
	 * Creates a new {@link PatternReplacingContentModifier} that will replace occurrences
	 * of the given {@code pattern} with the given {@code replacement}. The content is
	 * handled using the charset from its content type. When no content type is specified
	 * the given {@code fallbackCharset} is used.
	 * @param pattern the pattern
	 * @param replacement the replacement
	 * @param fallbackCharset the charset to use as a fallback
	 */
	PatternReplacingContentModifier(Pattern pattern, String replacement, Charset fallbackCharset) {
		this.pattern = pattern;
		this.replacement = replacement;
		this.fallbackCharset = fallbackCharset;
	}

	@Override
	public byte[] modifyContent(byte[] content, @Nullable MediaType contentType) {
		Charset charset = (contentType != null && contentType.getCharset() != null) ? contentType.getCharset()
				: this.fallbackCharset;
		String original = new String(content, charset);
		Matcher matcher = this.pattern.matcher(original);
		StringBuilder builder = new StringBuilder();
		int previous = 0;
		while (matcher.find()) {
			String prefix;
			if (matcher.groupCount() > 0) {
				if (matcher.start(1) == -1) {
					continue;
				}
				prefix = original.substring(previous, matcher.start(1));
				previous = matcher.end(1);
			}
			else {
				prefix = original.substring(previous, matcher.start());
				previous = matcher.end();
			}
			builder.append(prefix);
			builder.append(this.replacement);
		}
		if (previous < original.length()) {
			builder.append(original.substring(previous));
		}
		return builder.toString().getBytes(charset);
	}

}
