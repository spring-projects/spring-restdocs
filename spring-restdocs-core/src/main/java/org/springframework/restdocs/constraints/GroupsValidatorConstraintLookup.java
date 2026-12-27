/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.util.Set;

import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.validation.metadata.ElementDescriptor;
import jakarta.validation.metadata.ElementDescriptor.ConstraintFinder;

import org.springframework.util.Assert;

/**
 * A {@link ValidatorConstraintLookup} that finds an element's constraints that match any
 * of a set of validation groups, using
 * {@link ConstraintFinder#unorderedAndMatchingGroups(Class...)}.
 *
 * @author Dmytro Nosan
 * @see ValidatorConstraintLookup#inGroups(Class...)
 */
final class GroupsValidatorConstraintLookup implements ValidatorConstraintLookup {

	private final Class<?>[] groups;

	GroupsValidatorConstraintLookup(Class<?>... groups) {
		Assert.notEmpty(groups, "'groups' must not be empty");
		Assert.noNullElements(groups, "'groups' must not contain null elements");
		this.groups = groups;
	}

	@Override
	public Set<ConstraintDescriptor<?>> lookup(ElementDescriptor descriptor) {
		return descriptor.findConstraints().unorderedAndMatchingGroups(this.groups).getConstraintDescriptors();
	}

}
