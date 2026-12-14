/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.operation.preprocess;

import org.springframework.restdocs.operation.OperationResponse;

/**
 * An {@code OperationResponsePreprocessor} is used to modify an {@code OperationResponse}
 * prior to it being documented.
 *
 * @author Andy Wilkinson
 */
public interface OperationResponsePreprocessor {

	/**
	 * Processes and potentially modifies the given {@code response} before it is
	 * documented.
	 * @param response the response
	 * @return the modified response
	 */
	OperationResponse preprocess(OperationResponse response);

}
