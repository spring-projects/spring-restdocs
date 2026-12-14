/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.operation;

import org.springframework.http.HttpHeaders;

/**
 * Base contract for operation requests, request parts, and responses.
 *
 * @author Andy Wilkinson
 */
interface OperationMessage {

	byte[] getContent();

	String getContentAsString();

	HttpHeaders getHeaders();

}
