/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.util.Set;

import jakarta.validation.groups.Default;
import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.validation.metadata.ElementDescriptor;
import jakarta.validation.metadata.ElementDescriptor.ConstraintFinder;
import jakarta.validation.metadata.PropertyDescriptor;

/**
 * A strategy used by {@link ValidatorConstraintResolver} to look up an element's
 * constraints from its Bean Validation {@link ElementDescriptor}, for example a
 * {@link PropertyDescriptor}.
 *
 * @author Dmytro Nosan
 * @since 4.2.0
 * @see ValidatorConstraintResolver#withConstraints(ValidatorConstraintLookup)
 */
@FunctionalInterface
public interface ValidatorConstraintLookup {

	/**
	 * Looks up and returns the constraints of the element described by the given
	 * {@code descriptor}.
	 * @param descriptor the element descriptor
	 * @return the constraint descriptors, never {@code null}
	 */
	Set<ConstraintDescriptor<?>> lookup(ElementDescriptor descriptor);

	/**
	 * Returns a {@code ValidatorConstraintLookup} that finds all of an element's
	 * constraints, irrespective of their validation groups.
	 * @return the lookup
	 */
	static ValidatorConstraintLookup all() {
		return ElementDescriptor::getConstraintDescriptors;
	}

	/**
	 * Returns a {@code ValidatorConstraintLookup} that finds an element's constraints
	 * that match any of the given validation groups, as determined by
	 * {@link ConstraintFinder#unorderedAndMatchingGroups(Class...)}.
	 * <p>
	 * When no groups are specified, Bean Validation validates the constraints in the
	 * {@link Default} group. To find only those constraints, use
	 * {@code inGroups(Default.class)}.
	 * @param groups the groups, at least one
	 * @return the lookup
	 * @see Default
	 * @see ElementDescriptor#findConstraints()
	 */
	static ValidatorConstraintLookup inGroups(Class<?>... groups) {
		return new GroupsValidatorConstraintLookup(groups);
	}

}
