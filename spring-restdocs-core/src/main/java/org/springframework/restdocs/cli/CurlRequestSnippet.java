/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.cli;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.jspecify.annotations.Nullable;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.restdocs.operation.Operation;
import org.springframework.restdocs.operation.OperationRequest;
import org.springframework.restdocs.operation.OperationRequestPart;
import org.springframework.restdocs.operation.RequestCookie;
import org.springframework.restdocs.snippet.Snippet;
import org.springframework.restdocs.snippet.TemplatedSnippet;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * A {@link Snippet} that documents the curl command for a request.
 *
 * @author Andy Wilkinson
 * @author Paul-Christian Volkmer
 * @author Tomasz Kopczynski
 * @since 1.1.0
 * @see CliDocumentation#curlRequest()
 * @see CliDocumentation#curlRequest(CommandFormatter)
 * @see CliDocumentation#curlRequest(Map)
 */
public class CurlRequestSnippet extends TemplatedSnippet {

	private final CommandFormatter commandFormatter;

	/**
	 * Creates a new {@code CurlRequestSnippet} that will use the given
	 * {@code commandFormatter} to format the curl command.
	 * @param commandFormatter the formatter
	 */
	protected CurlRequestSnippet(CommandFormatter commandFormatter) {
		this(null, commandFormatter);
	}

	/**
	 * Creates a new {@code CurlRequestSnippet} with the given additional
	 * {@code attributes} that will be included in the model during template rendering.
	 * The given {@code commandFormatter} will be used to format the curl command.
	 * @param attributes the additional attributes
	 * @param commandFormatter the formatter for generating the snippet
	 */
	protected CurlRequestSnippet(@Nullable Map<String, Object> attributes, CommandFormatter commandFormatter) {
		super("curl-request", attributes);
		Assert.notNull(commandFormatter, "Command formatter must not be null");
		this.commandFormatter = commandFormatter;
	}

	@Override
	protected Map<String, Object> createModel(Operation operation) {
		Map<String, Object> model = new HashMap<>();
		model.put("url", getUrl(operation));
		model.put("options", getOptions(operation));
		return model;
	}

	private String getUrl(Operation operation) {
		OperationRequest request = operation.getRequest();
		return String.format("'%s'", escapeSingleQuotes(request.getUri().toString()));
	}

	private String getOptions(Operation operation) {
		StringBuilder builder = new StringBuilder();
		writeIncludeHeadersInOutputOption(operation.getRequest(), builder);

		CliOperationRequest request = new CliOperationRequest(operation.getRequest());
		writeUserOptionIfNecessary(request, builder);
		writeHttpMethod(request, builder);

		List<String> additionalLines = new ArrayList<>();
		writeHeaders(request, additionalLines);
		writeCookies(request, additionalLines);
		writePartsIfNecessary(request, additionalLines);
		writeContent(request, additionalLines);

		builder.append(this.commandFormatter.format(additionalLines));

		return builder.toString();
	}

	private void writeCookies(CliOperationRequest request, List<String> lines) {
		if (!CollectionUtils.isEmpty(request.getCookies())) {
			StringBuilder cookiesBuilder = new StringBuilder();
			for (RequestCookie cookie : request.getCookies()) {
				if (cookiesBuilder.length() > 0) {
					cookiesBuilder.append(";");
				}
				cookiesBuilder.append(String.format("%s=%s", cookie.getName(), cookie.getValue()));
			}
			lines.add(String.format("--cookie '%s'", escapeSingleQuotes(cookiesBuilder.toString())));
		}
	}

	private void writeIncludeHeadersInOutputOption(OperationRequest request, StringBuilder builder) {
		builder.append(isHeadRequest(request) ? "-I" : "-i");
	}

	private void writeUserOptionIfNecessary(CliOperationRequest request, StringBuilder builder) {
		String credentials = request.getBasicAuthCredentials();
		if (credentials != null) {
			builder.append(String.format(" -u '%s'", escapeSingleQuotes(credentials)));
		}
	}

	private void writeHttpMethod(OperationRequest request, StringBuilder builder) {
		if (!isHeadRequest(request)) {
			builder.append(String.format(" -X %s", request.getMethod()));
		}
	}

	private boolean isHeadRequest(OperationRequest request) {
		return HttpMethod.HEAD.equals(request.getMethod());
	}

	private void writeHeaders(CliOperationRequest request, List<String> lines) {
		for (Entry<String, List<String>> entry : request.getHeaders().headerSet()) {
			for (String header : entry.getValue()) {
				if (StringUtils.hasText(request.getContentAsString()) && HttpHeaders.CONTENT_TYPE.equals(entry.getKey())
						&& MediaType.APPLICATION_FORM_URLENCODED.equals(request.getHeaders().getContentType())) {
					continue;
				}
				lines.add(String.format("-H '%s: %s'", entry.getKey(), escapeSingleQuotes(header)));
			}
		}
	}

	private void writePartsIfNecessary(OperationRequest request, List<String> lines) {
		for (OperationRequestPart part : request.getParts()) {
			StringBuilder oneLine = new StringBuilder();
			oneLine.append(String.format("-F '%s=", part.getName()));
			if (!StringUtils.hasText(part.getSubmittedFileName())) {
				oneLine.append(escapeSingleQuotes(quoteFormValueIfNecessary(part.getContentAsString())));
			}
			else {
				oneLine.append(String.format("@%s", escapeSingleQuotes(part.getSubmittedFileName())));
			}
			if (part.getHeaders().getContentType() != null) {
				oneLine.append(";type=");
				oneLine.append(part.getHeaders().getContentType().toString());
			}
			oneLine.append("'");
			lines.add(oneLine.toString());
		}
	}

	private void writeContent(CliOperationRequest request, List<String> lines) {
		String content = request.getContentAsString();
		if (StringUtils.hasText(content)) {
			String option = content.startsWith("@") ? "--data-raw" : "-d";
			lines.add(String.format("%s '%s'", option, escapeSingleQuotes(content)));
		}
	}

	private static String quoteFormValueIfNecessary(String value) {
		if (value.startsWith("@") || value.startsWith("<") || value.startsWith("(") || value.startsWith("\"")
				|| value.contains(";")) {
			return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
		}
		return value;
	}

	private static String escapeSingleQuotes(String input) {
		return input.replace("'", "'\\''");
	}

}
