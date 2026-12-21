/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.webtestclient;

import java.io.ByteArrayOutputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import reactor.core.publisher.Flux;

import org.springframework.core.ResolvableType;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.core.io.buffer.DefaultDataBuffer;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ReactiveHttpInputMessage;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.http.codec.multipart.DefaultPartHttpMessageReader;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.http.codec.multipart.MultipartHttpMessageReader;
import org.springframework.http.codec.multipart.Part;
import org.springframework.restdocs.operation.OperationRequest;
import org.springframework.restdocs.operation.OperationRequestFactory;
import org.springframework.restdocs.operation.OperationRequestPart;
import org.springframework.restdocs.operation.OperationRequestPartFactory;
import org.springframework.restdocs.operation.RequestConverter;
import org.springframework.restdocs.operation.RequestCookie;
import org.springframework.test.web.reactive.server.ExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.util.LinkedMultiValueMap;

/**
 * A {@link RequestConverter} for creating an {@link OperationRequest} derived from an
 * {@link ExchangeResult}.
 *
 * @author Andy Wilkinson
 */
class WebTestClientRequestConverter implements RequestConverter<ExchangeResult> {

	@Override
	public OperationRequest convert(ExchangeResult result) {
		HttpHeaders headers = extractRequestHeaders(result);
		List<OperationRequestPart> parts = extractRequestParts(result);
		byte[] content = result.getRequestBodyContent();
		if (parts != null && !parts.isEmpty()) {
			// Describe the request by its parts, as MockMvcRequestConverter does. The
			// boundary belongs to the raw body so it's removed along with it.
			content = new byte[0];
			removeBoundary(headers);
		}
		return new OperationRequestFactory().create(result.getUrl(), result.getMethod(), content, headers, parts,
				extractCookies(headers));
	}

	private void removeBoundary(HttpHeaders headers) {
		MediaType contentType = headers.getContentType();
		if (contentType != null) {
			Map<String, String> parameters = new LinkedHashMap<>(contentType.getParameters());
			if (parameters.keySet().removeIf("boundary"::equalsIgnoreCase)) {
				headers.setContentType(new MediaType(contentType, parameters));
			}
		}
	}

	private HttpHeaders extractRequestHeaders(ExchangeResult result) {
		HttpHeaders extracted = new HttpHeaders();
		extracted.putAll(result.getRequestHeaders());
		extracted.remove(WebTestClient.WEBTESTCLIENT_REQUEST_ID);
		return extracted;
	}

	private @Nullable List<OperationRequestPart> extractRequestParts(ExchangeResult result) {
		HttpMessageReader<Part> partHttpMessageReader = new DefaultPartHttpMessageReader();
		return new MultipartHttpMessageReader(partHttpMessageReader)
			.readMono(ResolvableType.forClass(Part.class), new ExchangeResultReactiveHttpInputMessage(result),
					Collections.emptyMap())
			.onErrorReturn(new LinkedMultiValueMap<>())
			.map((partsMap) -> partsMap.values()
				.stream()
				.flatMap((parts) -> parts.stream().map(this::createOperationRequestPart))
				.collect(Collectors.toList()))
			.block();
	}

	private OperationRequestPart createOperationRequestPart(Part part) {
		ByteArrayOutputStream content = readPartBodyContent(part);
		return new OperationRequestPartFactory().create(part.name(),
				(part instanceof FilePart) ? ((FilePart) part).filename() : null, content.toByteArray(),
				part.headers());
	}

	private ByteArrayOutputStream readPartBodyContent(Part part) {
		ByteArrayOutputStream contentStream = new ByteArrayOutputStream();
		DataBufferUtils.write(part.content(), contentStream).blockFirst();
		return contentStream;
	}

	private Collection<RequestCookie> extractCookies(HttpHeaders headers) {
		List<String> cookieHeaders = headers.get(HttpHeaders.COOKIE);
		if (cookieHeaders == null) {
			return Collections.emptyList();
		}
		headers.remove(HttpHeaders.COOKIE);
		return cookieHeaders.stream()
			.flatMap((header) -> Stream.of(header.split("; ")))
			.map(this::createRequestCookie)
			.collect(Collectors.toList());
	}

	private RequestCookie createRequestCookie(String cookie) {
		int separator = cookie.indexOf('=');
		if (separator == -1) {
			return new RequestCookie(cookie, "");
		}
		return new RequestCookie(cookie.substring(0, separator), cookie.substring(separator + 1));
	}

	private final class ExchangeResultReactiveHttpInputMessage implements ReactiveHttpInputMessage {

		private final ExchangeResult result;

		private ExchangeResultReactiveHttpInputMessage(ExchangeResult result) {
			this.result = result;
		}

		@Override
		public HttpHeaders getHeaders() {
			return this.result.getRequestHeaders();
		}

		@Override
		public Flux<DataBuffer> getBody() {
			byte[] requestBodyContent = this.result.getRequestBodyContent();
			if (requestBodyContent == null) {
				requestBodyContent = new byte[0];
			}
			DefaultDataBuffer buffer = new DefaultDataBufferFactory().allocateBuffer(requestBodyContent.length);
			buffer.write(requestBodyContent);
			return Flux.fromArray(new DataBuffer[] { buffer });
		}

	}

}
