/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.payload;

/**
 * Thrown to indicate that a failure has occurred during payload handling.
 *
 * @author Andy Wilkinson
 *
 */
@SuppressWarnings("serial")
class PayloadHandlingException extends RuntimeException {

	/**
	 * Creates a new {@code PayloadHandlingException} with the given {@code message}.
	 * @param message the message
	 * @since 1.2.0
	 */
	PayloadHandlingException(String message) {
		super(message);
	}

	/**
	 * Creates a new {@code PayloadHandlingException} with the given {@code cause}.
	 * @param cause the cause of the failure
	 */
	PayloadHandlingException(Throwable cause) {
		super(cause);
	}

}
