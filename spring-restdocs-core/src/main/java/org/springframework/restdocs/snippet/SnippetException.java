/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.snippet;

/**
 * A {@link RuntimeException} thrown to indicate a problem with the generation of a
 * documentation snippet.
 *
 * @author Andy Wilkinson
 */
@SuppressWarnings("serial")
public class SnippetException extends RuntimeException {

	/**
	 * Creates a new {@code SnippetException} described by the given {@code message}.
	 * @param message the message that describes the problem
	 */
	public SnippetException(String message) {
		super(message);
	}

}
