/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.mockmvc;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.Iterator;

import jakarta.servlet.http.Part;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.mock.web.MockServletContext;
import org.springframework.restdocs.operation.OperationRequest;
import org.springframework.restdocs.operation.OperationRequestPart;
import org.springframework.restdocs.operation.RequestCookie;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

/**
 * Tests for {@link MockMvcRequestConverter}.
 *
 * @author Andy Wilkinson
 */
class MockMvcRequestConverterTests {

	private final MockMvcRequestConverter factory = new MockMvcRequestConverter();

	@Test
	void httpRequest() {
		OperationRequest request = createOperationRequest(MockMvcRequestBuilders.get("/foo"));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
	}

	@Test
	void httpRequestWithCustomPort() {
		MockHttpServletRequest mockRequest = MockMvcRequestBuilders.get("/foo").buildRequest(new MockServletContext());
		mockRequest.setServerPort(8080);
		OperationRequest request = this.factory.convert(mockRequest);
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost:8080/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
	}

	@Test
	void requestWithContextPath() {
		OperationRequest request = createOperationRequest(MockMvcRequestBuilders.get("/foo/bar").contextPath("/foo"));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo/bar"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
	}

	@Test
	void requestWithHeaders() {
		OperationRequest request = createOperationRequest(
				MockMvcRequestBuilders.get("/foo").header("a", "alpha", "apple").header("b", "bravo"));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
		assertThat(request.getHeaders().headerSet()).contains(entry("a", Arrays.asList("alpha", "apple")),
				entry("b", Arrays.asList("bravo")));
	}

	@Test
	void requestWithCookies() {
		OperationRequest request = createOperationRequest(MockMvcRequestBuilders.get("/foo")
			.cookie(new jakarta.servlet.http.Cookie("cookieName1", "cookieVal1"),
					new jakarta.servlet.http.Cookie("cookieName2", "cookieVal2")));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
		assertThat(request.getCookies().size()).isEqualTo(2);

		Iterator<RequestCookie> cookieIterator = request.getCookies().iterator();

		RequestCookie cookie1 = cookieIterator.next();
		assertThat(cookie1.getName()).isEqualTo("cookieName1");
		assertThat(cookie1.getValue()).isEqualTo("cookieVal1");

		RequestCookie cookie2 = cookieIterator.next();
		assertThat(cookie2.getName()).isEqualTo("cookieName2");
		assertThat(cookie2.getValue()).isEqualTo("cookieVal2");
	}

	@Test
	void httpsRequest() {
		MockHttpServletRequest mockRequest = MockMvcRequestBuilders.get("/foo").buildRequest(new MockServletContext());
		mockRequest.setScheme("https");
		mockRequest.setServerPort(443);
		OperationRequest request = this.factory.convert(mockRequest);
		assertThat(request.getUri()).isEqualTo(URI.create("https://localhost/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
	}

	@Test
	void httpsRequestWithCustomPort() {
		MockHttpServletRequest mockRequest = MockMvcRequestBuilders.get("/foo").buildRequest(new MockServletContext());
		mockRequest.setScheme("https");
		mockRequest.setServerPort(8443);
		OperationRequest request = this.factory.convert(mockRequest);
		assertThat(request.getUri()).isEqualTo(URI.create("https://localhost:8443/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
	}

	@Test
	void getRequestWithParametersProducesUriWithQueryString() {
		OperationRequest request = createOperationRequest(
				MockMvcRequestBuilders.get("/foo").param("a", "alpha", "apple").param("b", "br&vo"));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo?a=alpha&a=apple&b=br%26vo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
	}

	@Test
	void getRequestWithQueryString() {
		MockHttpServletRequestBuilder builder = MockMvcRequestBuilders.get("/foo?a=alpha&b=bravo");
		OperationRequest request = createOperationRequest(builder);
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo?a=alpha&b=bravo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.GET);
	}

	@Test
	void postRequestWithParametersCreatesFormUrlEncodedContent() {
		OperationRequest request = createOperationRequest(
				MockMvcRequestBuilders.post("/foo").param("a", "alpha", "apple").param("b", "br&vo"));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
		assertThat(request.getContentAsString()).isEqualTo("a=alpha&a=apple&b=br%26vo");
		assertThat(request.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_FORM_URLENCODED);
	}

	@Test
	void postRequestWithParametersAndQueryStringCreatesFormUrlEncodedContentWithoutDuplication() {
		OperationRequest request = createOperationRequest(
				MockMvcRequestBuilders.post("/foo?a=alpha").param("a", "apple").param("b", "br&vo"));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo?a=alpha"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
		assertThat(request.getContentAsString()).isEqualTo("a=apple&b=br%26vo");
		assertThat(request.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_FORM_URLENCODED);
	}

	@Test
	void postRequestWithNonAsciiParametersAndQueryStringCreatesFormUrlEncodedContentWithoutDuplication() {
		OperationRequest request = createOperationRequest(MockMvcRequestBuilders.post("/foo?name=\uD64D\uAE38\uB3D9")
			.param("name", "\uD64D\uAE38\uB3D9")
			.param("other", "\uD64D\uAE38\uB3D9"));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo?name=%ED%99%8D%EA%B8%B8%EB%8F%99"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
		assertThat(request.getContentAsString()).isEqualTo("other=%ED%99%8D%EA%B8%B8%EB%8F%99");
		assertThat(request.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_FORM_URLENCODED);
	}

	@Test
	void postRequestWithQueryStringParameterWithValueContainingEquals() {
		OperationRequest request = createOperationRequest(
				MockMvcRequestBuilders.post(URI.create("/foo?filter=name==bob")));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo?filter=name==bob"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
		assertThat(request.getContentAsString()).isEmpty();
	}

	@Test
	void postRequestWithQueryStringParameterWithValueEndingWithEqualsDoesNotDuplicateItInContent() {
		OperationRequest request = createOperationRequest(
				MockMvcRequestBuilders.post(URI.create("/foo?cursor=YWJj==")));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo?cursor=YWJj=="));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
		assertThat(request.getContentAsString()).isEmpty();
	}

	@Test
	void mockMultipartFileUpload() {
		OperationRequest request = createOperationRequest(MockMvcRequestBuilders.multipart("/foo")
			.file(new MockMultipartFile("file", new byte[] { 1, 2, 3, 4 })));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
		assertThat(request.getParts().size()).isEqualTo(1);
		OperationRequestPart part = request.getParts().iterator().next();
		assertThat(part.getName()).isEqualTo("file");
		assertThat(part.getSubmittedFileName()).isNull();
		assertThat(part.getHeaders().size()).isEqualTo(1);
		assertThat(part.getHeaders().getContentLength()).isEqualTo(4L);
		assertThat(part.getContent()).isEqualTo(new byte[] { 1, 2, 3, 4 });
	}

	@Test
	void mockMultipartFileUploadWithContentType() {
		OperationRequest request = createOperationRequest(MockMvcRequestBuilders.multipart("/foo")
			.file(new MockMultipartFile("file", "original", "image/png", new byte[] { 1, 2, 3, 4 })));
		assertThat(request.getUri()).isEqualTo(URI.create("http://localhost/foo"));
		assertThat(request.getMethod()).isEqualTo(HttpMethod.POST);
		assertThat(request.getParts().size()).isEqualTo(1);
		OperationRequestPart part = request.getParts().iterator().next();
		assertThat(part.getName()).isEqualTo("file");
		assertThat(part.getSubmittedFileName()).isEqualTo("original");
		assertThat(part.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
		assertThat(part.getContent()).isEqualTo(new byte[] { 1, 2, 3, 4 });
	}

	@Test
	void requestWithPart() throws IOException {
		MockHttpServletRequest mockRequest = MockMvcRequestBuilders.get("/foo").buildRequest(new MockServletContext());
		Part mockPart = mock(Part.class);
		given(mockPart.getHeaderNames()).willReturn(Arrays.asList("a", "b"));
		given(mockPart.getHeaders("a")).willReturn(Arrays.asList("alpha"));
		given(mockPart.getHeaders("b")).willReturn(Arrays.asList("bravo", "banana"));
		given(mockPart.getInputStream()).willReturn(new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 }));
		given(mockPart.getName()).willReturn("part-name");
		given(mockPart.getSubmittedFileName()).willReturn("submitted.txt");
		mockRequest.addPart(mockPart);
		OperationRequest request = this.factory.convert(mockRequest);
		assertThat(request.getParts().size()).isEqualTo(1);
		OperationRequestPart part = request.getParts().iterator().next();
		assertThat(part.getName()).isEqualTo("part-name");
		assertThat(part.getSubmittedFileName()).isEqualTo("submitted.txt");
		assertThat(part.getHeaders().getContentType()).isNull();
		assertThat(part.getHeaders().get("a")).containsExactly("alpha");
		assertThat(part.getHeaders().get("b")).containsExactly("bravo", "banana");
		assertThat(part.getContent()).isEqualTo(new byte[] { 1, 2, 3, 4 });
	}

	@Test
	void requestWithPartWithContentType() throws IOException {
		MockHttpServletRequest mockRequest = MockMvcRequestBuilders.get("/foo").buildRequest(new MockServletContext());
		Part mockPart = mock(Part.class);
		given(mockPart.getHeaderNames()).willReturn(Arrays.asList("a", "b"));
		given(mockPart.getHeaders("a")).willReturn(Arrays.asList("alpha"));
		given(mockPart.getHeaders("b")).willReturn(Arrays.asList("bravo", "banana"));
		given(mockPart.getInputStream()).willReturn(new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 }));
		given(mockPart.getName()).willReturn("part-name");
		given(mockPart.getSubmittedFileName()).willReturn("submitted.png");
		given(mockPart.getContentType()).willReturn("image/png");
		mockRequest.addPart(mockPart);
		OperationRequest request = this.factory.convert(mockRequest);
		assertThat(request.getParts().size()).isEqualTo(1);
		OperationRequestPart part = request.getParts().iterator().next();
		assertThat(part.getName()).isEqualTo("part-name");
		assertThat(part.getSubmittedFileName()).isEqualTo("submitted.png");
		assertThat(part.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
		assertThat(part.getHeaders().get("a")).containsExactly("alpha");
		assertThat(part.getHeaders().get("b")).containsExactly("bravo", "banana");
		assertThat(part.getContent()).isEqualTo(new byte[] { 1, 2, 3, 4 });
	}

	private OperationRequest createOperationRequest(AbstractMockHttpServletRequestBuilder<?> builder) {
		return this.factory.convert(builder.buildRequest(new MockServletContext()));
	}

}
