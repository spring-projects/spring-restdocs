/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.headers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import org.springframework.restdocs.operation.Operation;
import org.springframework.restdocs.snippet.Snippet;

/**
 * A {@link Snippet} that documents the headers in a response.
 *
 * @author Andreas Evers
 * @author Andy Wilkinson
 * @see HeaderDocumentation#responseHeaders(HeaderDescriptor...)
 * @see HeaderDocumentation#responseHeaders(Map, HeaderDescriptor...)
 */
public class ResponseHeadersSnippet extends AbstractHeadersSnippet {

	/**
	 * Creates a new {@code ResponseHeadersSnippet} that will document the headers in the
	 * response using the given {@code descriptors}.
	 * @param descriptors the descriptors
	 */
	protected ResponseHeadersSnippet(List<HeaderDescriptor> descriptors) {
		this(descriptors, null);
	}

	/**
	 * Creates a new {@code ResponseHeadersSnippet} that will document the headers in the
	 * response using the given {@code descriptors}. The given {@code attributes} will be
	 * included in the model during template rendering.
	 * @param descriptors the descriptors
	 * @param attributes the additional attributes
	 */
	protected ResponseHeadersSnippet(List<HeaderDescriptor> descriptors, @Nullable Map<String, Object> attributes) {
		super("response", descriptors, attributes);
	}

	@Override
	protected Set<String> extractActualHeaders(Operation operation) {
		return operation.getResponse().getHeaders().headerNames();
	}

	/**
	 * Returns a new {@code ResponseHeadersSnippet} configured with this snippet's
	 * attributes and its descriptors combined with the given
	 * {@code additionalDescriptors}.
	 * @param additionalDescriptors the additional descriptors
	 * @return the new snippet
	 */
	public final ResponseHeadersSnippet and(HeaderDescriptor... additionalDescriptors) {
		return and(Arrays.asList(additionalDescriptors));
	}

	/**
	 * Returns a new {@code ResponseHeadersSnippet} configured with this snippet's
	 * attributes and its descriptors combined with the given
	 * {@code additionalDescriptors}.
	 * @param additionalDescriptors the additional descriptors
	 * @return the new snippet
	 */
	public final ResponseHeadersSnippet and(List<HeaderDescriptor> additionalDescriptors) {
		List<HeaderDescriptor> combinedDescriptors = new ArrayList<>(this.getHeaderDescriptors());
		combinedDescriptors.addAll(additionalDescriptors);
		return new ResponseHeadersSnippet(combinedDescriptors, getAttributes());
	}

}
