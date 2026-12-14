/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.mockmvc;

import java.util.Collections;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.restdocs.operation.OperationResponse;
import org.springframework.restdocs.operation.ResponseCookie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

/**
 * Tests for {@link MockMvcResponseConverter}.
 *
 * @author Tomasz Kopczynski
 */
class MockMvcResponseConverterTests {

	private final MockMvcResponseConverter factory = new MockMvcResponseConverter();

	@Test
	void basicResponse() {
		MockHttpServletResponse response = new MockHttpServletResponse();
		response.setStatus(HttpServletResponse.SC_OK);
		OperationResponse operationResponse = this.factory.convert(response);
		assertThat(operationResponse.getStatus()).isEqualTo(HttpStatus.OK);
	}

	@Test
	void responseWithCookie() {
		MockHttpServletResponse response = new MockHttpServletResponse();
		response.setStatus(HttpServletResponse.SC_OK);
		Cookie cookie = new Cookie("name", "value");
		cookie.setDomain("localhost");
		cookie.setHttpOnly(true);
		response.addCookie(cookie);
		OperationResponse operationResponse = this.factory.convert(response);
		assertThat(operationResponse.getHeaders().headerSet()).containsOnly(
				entry(HttpHeaders.SET_COOKIE, Collections.singletonList("name=value; Domain=localhost; HttpOnly")));
		assertThat(operationResponse.getCookies()).hasSize(1);
		assertThat(operationResponse.getCookies()).first().extracting(ResponseCookie::getName).isEqualTo("name");
		assertThat(operationResponse.getCookies()).first().extracting(ResponseCookie::getValue).isEqualTo("value");
	}

	@Test
	void responseWithCustomStatus() {
		MockHttpServletResponse response = new MockHttpServletResponse();
		response.setStatus(600);
		OperationResponse operationResponse = this.factory.convert(response);
		assertThat(operationResponse.getStatus()).isEqualTo(HttpStatusCode.valueOf(600));
	}

}
