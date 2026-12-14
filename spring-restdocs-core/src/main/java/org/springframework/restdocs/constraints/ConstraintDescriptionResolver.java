/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

/**
 * Resolves a description for a {@link Constraint}.
 *
 * @author Andy Wilkinson
 */
public interface ConstraintDescriptionResolver {

	/**
	 * Resolves the description for the given {@code constraint}.
	 * @param constraint the constraint
	 * @return the description
	 */
	String resolveDescription(Constraint constraint);

}
