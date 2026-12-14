/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.operation;

/**
 * A {@code ResponseConverter} is used to convert an implementation-specific response into
 * an {@link OperationResponse}.
 *
 * @param <R> the implementation-specific response type
 * @author Andy Wilkinson
 * @since 1.1.0
 */
public interface ResponseConverter<R> {

	/**
	 * Converts the given {@code response} into an {@code OperationResponse}.
	 * @param response the response
	 * @return the operation response
	 * @throws ConversionException if the conversion fails
	 */
	OperationResponse convert(R response);

}
