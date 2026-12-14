/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.operation.preprocess;

import org.springframework.restdocs.operation.OperationRequest;

/**
 * An {@code OperationRequestPreprocessor} is used to modify an {@code OperationRequest}
 * prior to it being documented.
 *
 * @author Andy Wilkinson
 */
public interface OperationRequestPreprocessor {

	/**
	 * Processes and potentially modifies the given {@code request} before it is
	 * documented.
	 * @param request the request
	 * @return the modified request
	 */
	OperationRequest preprocess(OperationRequest request);

}
