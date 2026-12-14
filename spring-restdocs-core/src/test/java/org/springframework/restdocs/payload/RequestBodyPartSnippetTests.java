/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.payload;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.restdocs.testfixtures.jupiter.AssertableSnippets;
import org.springframework.restdocs.testfixtures.jupiter.OperationBuilder;
import org.springframework.restdocs.testfixtures.jupiter.RenderedSnippetTest;
import org.springframework.restdocs.testfixtures.jupiter.SnippetTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.restdocs.payload.PayloadDocumentation.beneathPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestPartBody;
import static org.springframework.restdocs.snippet.Attributes.attributes;
import static org.springframework.restdocs.snippet.Attributes.key;

/**
 * Tests for {@link RequestPartBodySnippet}.
 *
 * @author Andy Wilkinson
 */
class RequestBodyPartSnippetTests {

	@RenderedSnippetTest
	void requestPartWithBody(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		requestPartBody("one")
			.document(operationBuilder.request("http://localhost").part("one", "some content".getBytes()).build());
		assertThat(snippets.requestPartBody("one"))
			.isCodeBlock((codeBlock) -> codeBlock.withOptions("nowrap").content("some content"));
	}

	@RenderedSnippetTest
	void requestPartWithNoBody(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		requestPartBody("one").document(operationBuilder.request("http://localhost").part("one", new byte[0]).build());
		assertThat(snippets.requestPartBody("one"))
			.isCodeBlock((codeBlock) -> codeBlock.withOptions("nowrap").content(""));
	}

	@RenderedSnippetTest
	void requestPartWithJsonMediaType(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		requestPartBody("one").document(operationBuilder.request("http://localhost")
			.part("one", "".getBytes())
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
			.build());
		assertThat(snippets.requestPartBody("one"))
			.isCodeBlock((codeBlock) -> codeBlock.withLanguageAndOptions("json", "nowrap").content(""));
	}

	@RenderedSnippetTest
	void requestPartWithJsonSubtypeMediaType(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		requestPartBody("one").document(operationBuilder.request("http://localhost")
			.part("one", "".getBytes())
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PROBLEM_JSON_VALUE)
			.build());
		assertThat(snippets.requestPartBody("one"))
			.isCodeBlock((codeBlock) -> codeBlock.withLanguageAndOptions("json", "nowrap").content(""));
	}

	@RenderedSnippetTest
	void requestPartWithXmlMediaType(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		requestPartBody("one").document(operationBuilder.request("http://localhost")
			.part("one", "".getBytes())
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_XML_VALUE)
			.build());
		assertThat(snippets.requestPartBody("one"))
			.isCodeBlock((codeBlock) -> codeBlock.withLanguageAndOptions("xml", "nowrap").content(""));
	}

	@RenderedSnippetTest
	void requestPartWithXmlSubtypeMediaType(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		requestPartBody("one").document(operationBuilder.request("http://localhost")
			.part("one", "".getBytes())
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_ATOM_XML_VALUE)
			.build());
		assertThat(snippets.requestPartBody("one"))
			.isCodeBlock((codeBlock) -> codeBlock.withLanguageAndOptions("xml", "nowrap").content(""));
	}

	@RenderedSnippetTest
	void subsectionOfRequestPartBody(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		requestPartBody("one", beneathPath("a.b")).document(operationBuilder.request("http://localhost")
			.part("one", "{\"a\":{\"b\":{\"c\":5}}}".getBytes())
			.build());
		assertThat(snippets.requestPartBody("one", "beneath-a.b"))
			.isCodeBlock((codeBlock) -> codeBlock.withOptions("nowrap").content("{\"c\":5}"));
	}

	@RenderedSnippetTest
	@SnippetTemplate(snippet = "request-part-body", template = "request-part-body-with-language")
	void customSnippetAttributes(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		requestPartBody("one", attributes(key("language").value("json")))
			.document(operationBuilder.request("http://localhost").part("one", "{\"a\":\"alpha\"}".getBytes()).build());
		assertThat(snippets.requestPartBody("one")).isCodeBlock(
				(codeBlock) -> codeBlock.withLanguageAndOptions("json", "nowrap").content("{\"a\":\"alpha\"}"));
	}

}
