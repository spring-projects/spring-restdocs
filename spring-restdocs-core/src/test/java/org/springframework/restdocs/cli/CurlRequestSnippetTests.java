/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.cli;

import java.io.IOException;
import java.util.Base64;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.restdocs.testfixtures.jupiter.AssertableSnippets;
import org.springframework.restdocs.testfixtures.jupiter.OperationBuilder;
import org.springframework.restdocs.testfixtures.jupiter.RenderedSnippetTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link CurlRequestSnippet}.
 *
 * @author Andy Wilkinson
 * @author Yann Le Guern
 * @author Dmitriy Mayboroda
 * @author Jonathan Pearlin
 * @author Paul-Christian Volkmer
 * @author Tomasz Kopczynski
 */
class CurlRequestSnippetTests {

	private CommandFormatter commandFormatter = CliDocumentation.singleLineFormat();

	@RenderedSnippetTest
	void getRequest(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").build());
		assertThat(snippets.curlRequest()).isCodeBlock(
				(codeBlock) -> codeBlock.withLanguage("bash").content("$ curl 'http://localhost/foo' -i -X GET"));
	}

	@RenderedSnippetTest
	void nonGetRequest(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("POST").build());
		assertThat(snippets.curlRequest()).isCodeBlock(
				(codeBlock) -> codeBlock.withLanguage("bash").content("$ curl 'http://localhost/foo' -i -X POST"));
	}

	@RenderedSnippetTest
	void headRequest(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("HEAD").build());
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content("$ curl 'http://localhost/foo' -I"));
	}

	@RenderedSnippetTest
	void headRequestWithHeadersAndBasicAuth(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.method("HEAD")
			.header(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.header(HttpHeaders.AUTHORIZATION, "Basic " + Base64.getEncoder().encodeToString("user:secret".getBytes()))
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -I -u 'user:secret' -H 'Accept: application/json'"));
	}

	@RenderedSnippetTest
	void requestWithContent(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").content("content").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X GET -d 'content'"));
	}

	@RenderedSnippetTest
	void requestWithContentStartingWithAt(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("POST").content("@alice").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X POST --data-raw '@alice'"));
	}

	@RenderedSnippetTest
	void getRequestWithQueryString(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo?param=value").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo?param=value' -i -X GET"));
	}

	@RenderedSnippetTest
	void getRequestWithQueryStringWithNoValue(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo?param").build());
		assertThat(snippets.curlRequest()).isCodeBlock(
				(codeBlock) -> codeBlock.withLanguage("bash").content("$ curl 'http://localhost/foo?param' -i -X GET"));
	}

	@RenderedSnippetTest
	void postRequestWithQueryString(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo?param=value").method("POST").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo?param=value' -i -X POST"));
	}

	@RenderedSnippetTest
	void postRequestWithQueryStringWithNoValue(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo?param").method("POST").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo?param' -i -X POST"));
	}

	@RenderedSnippetTest
	void postRequestWithOneParameter(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("POST").content("k1=v1").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X POST -d 'k1=v1'"));
	}

	@RenderedSnippetTest
	void postRequestWithOneParameterAndExplicitContentType(OperationBuilder operationBuilder,
			AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_FORM_URLENCODED_VALUE)
			.method("POST")
			.content("k1=v1")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X POST -d 'k1=v1'"));
	}

	@RenderedSnippetTest
	void postRequestWithOneParameterWithNoValue(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("POST").content("k1=").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X POST -d 'k1='"));
	}

	@RenderedSnippetTest
	void postRequestWithMultipleParameters(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.method("POST")
			.content("k1=v1&k1=v1-bis&k2=v2")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X POST" + " -d 'k1=v1&k1=v1-bis&k2=v2'"));
	}

	@RenderedSnippetTest
	void postRequestWithUrlEncodedParameter(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("POST").content("k1=a%26b").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X POST -d 'k1=a%26b'"));
	}

	@RenderedSnippetTest
	void postRequestWithJsonData(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
			.content("{\"a\":\"alpha\"}")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content(
					"$ curl 'http://localhost/foo' -i -X POST -H 'Content-Type: application/json' -d '{\"a\":\"alpha\"}'"));
	}

	@RenderedSnippetTest
	void putRequestWithOneParameter(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("PUT").content("k1=v1").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X PUT -d 'k1=v1'"));
	}

	@RenderedSnippetTest
	void putRequestWithMultipleParameters(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.method("PUT")
			.content("k1=v1&k1=v1-bis&k2=v2")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X PUT" + " -d 'k1=v1&k1=v1-bis&k2=v2'"));
	}

	@RenderedSnippetTest
	void putRequestWithUrlEncodedParameter(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").method("PUT").content("k1=a%26b").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X PUT -d 'k1=a%26b'"));
	}

	@RenderedSnippetTest
	void requestWithHeaders(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
			.header("a", "alpha")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X GET" + " -H 'Content-Type: application/json' -H 'a: alpha'"));
	}

	@RenderedSnippetTest
	void requestWithHeadersMultiline(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(CliDocumentation.multiLineFormat())
			.document(operationBuilder.request("http://localhost/foo")
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.header("a", "alpha")
				.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content(String.format("$ curl 'http://localhost/foo' -i -X GET \\%n"
					+ "    -H 'Content-Type: application/json' \\%n" + "    -H 'a: alpha'")));
	}

	@RenderedSnippetTest
	void requestWithCustomHeaderWithValueMatchingHostOfUri(OperationBuilder operationBuilder,
			AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").header("X-Forwarded-Host", "localhost").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X GET -H 'X-Forwarded-Host: localhost'"));
	}

	@RenderedSnippetTest
	void requestWithContentContainingSingleQuotes(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.method("POST")
			.content("{\"name\": \"O'Brien\"}")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X POST -d '{\"name\": \"O'\\''Brien\"}'"));
	}

	@RenderedSnippetTest
	void requestWithHeaderContainingSingleQuotes(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo").header("X-Example", "quote'value").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X GET -H 'X-Example: quote'\\''value'"));
	}

	@RenderedSnippetTest
	void requestWithCookies(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.cookie("name1", "value1")
			.cookie("name2", "value2")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X GET" + " --cookie 'name1=value1;name2=value2'"));
	}

	@RenderedSnippetTest
	void multipartPostWithNoSubmittedFileName(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("metadata", "{\"description\": \"foo\"}".getBytes())
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'metadata={\"description\": \"foo\"}'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPostWithNoSubmittedFileNameAndContentContainingSemicolon(OperationBuilder operationBuilder,
			AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("metadata", "{\"description\": \"foo; bar\"}".getBytes())
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'metadata=\"{\\\"description\\\": \\\"foo; bar\\\"}\"'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPostWithNoSubmittedFileNameAndContentStartingWithAt(OperationBuilder operationBuilder,
			AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("mention", "@alice".getBytes())
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'mention=\"@alice\"'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPostWithNoSubmittedFileNameAndContentStartingWithLessThan(OperationBuilder operationBuilder,
			AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("note", "<b>bold</b>".getBytes())
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'note=\"<b>bold</b>\"'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPostWithNoSubmittedFileNameAndContentStartingWithParenthesisAndContentType(
			OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("note", "(optional)".getBytes())
			.header(HttpHeaders.CONTENT_TYPE, MediaType.TEXT_PLAIN_VALUE)
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'note=\"(optional)\";type=text/plain'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPostWithNoSubmittedFileNameAndQuotedContentContainingBackslash(OperationBuilder operationBuilder,
			AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("path", "C:\\temp;D:\\temp".getBytes())
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'path=\"C:\\\\temp;D:\\\\temp\"'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPostWithNoSubmittedFileNameAndContentThatDoesNotNeedQuoting(OperationBuilder operationBuilder,
			AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("note", "say \"hi\" \\o/".getBytes())
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'note=say \"hi\" \\o/'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPostWithContentType(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("image", new byte[0])
			.header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE)
			.submittedFileName("documents/images/example.png")
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'image=@documents/images/example.png;type=image/png'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void multipartPost(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/upload")
			.method("POST")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.MULTIPART_FORM_DATA_VALUE)
			.part("image", new byte[0])
			.submittedFileName("documents/images/example.png")
			.build());
		String expectedContent = "$ curl 'http://localhost/upload' -i -X POST -H "
				+ "'Content-Type: multipart/form-data' -F " + "'image=@documents/images/example.png'";
		assertThat(snippets.curlRequest())
			.isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash").content(expectedContent));
	}

	@RenderedSnippetTest
	void basicAuthCredentialsAreSuppliedUsingUserOption(OperationBuilder operationBuilder, AssertableSnippets snippets)
			throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.header(HttpHeaders.AUTHORIZATION, "Basic " + Base64.getEncoder().encodeToString("user:secret".getBytes()))
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -u 'user:secret' -X GET"));
	}

	@RenderedSnippetTest
	void customAttributes(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter).document(operationBuilder.request("http://localhost/foo")
			.header(HttpHeaders.HOST, "api.example.com")
			.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
			.header("a", "alpha")
			.build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo' -i -X GET -H 'Host: api.example.com'"
					+ " -H 'Content-Type: application/json' -H 'a: alpha'"));
	}

	@RenderedSnippetTest
	void deleteWithQueryString(OperationBuilder operationBuilder, AssertableSnippets snippets) throws IOException {
		new CurlRequestSnippet(this.commandFormatter)
			.document(operationBuilder.request("http://localhost/foo?a=alpha&b=bravo").method("DELETE").build());
		assertThat(snippets.curlRequest()).isCodeBlock((codeBlock) -> codeBlock.withLanguage("bash")
			.content("$ curl 'http://localhost/foo?a=alpha&b=bravo' -i " + "-X DELETE"));
	}

}
