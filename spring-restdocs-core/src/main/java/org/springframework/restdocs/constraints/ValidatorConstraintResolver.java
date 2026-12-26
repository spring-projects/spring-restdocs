/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.metadata.BeanDescriptor;
import jakarta.validation.metadata.ConstraintDescriptor;
import jakarta.validation.metadata.PropertyDescriptor;

import org.springframework.util.Assert;

/**
 * A {@link ConstraintResolver} that uses a Bean Validation {@link Validator} to resolve
 * constraints. The name of the constraint is the fully-qualified class name of the
 * constraint annotation. For example, a {@link NotNull} constraint will be named
 * {@code jakarta.validation.constraints.NotNull}.
 * <p>
 * By default, all of a property's constraints are resolved, irrespective of their
 * validation groups. Use {@link #withConstraints(ValidatorConstraintLookup)} to control
 * which constraints are resolved, for example with
 * {@link ValidatorConstraintLookup#inGroups} to resolve only the constraints in
 * particular validation groups.
 *
 * @author Andy Wilkinson
 *
 */
public class ValidatorConstraintResolver implements ConstraintResolver {

	private final Validator validator;

	private final ValidatorConstraintLookup lookup;

	/**
	 * Creates a new {@code ValidatorConstraintResolver} that will use a {@link Validator}
	 * in its default configuration to resolve constraints.
	 *
	 * @see Validation#buildDefaultValidatorFactory()
	 * @see ValidatorFactory#getValidator()
	 */
	public ValidatorConstraintResolver() {
		this(Validation.buildDefaultValidatorFactory().getValidator());
	}

	/**
	 * Creates a new {@code ValidatorConstraintResolver} that will use the given
	 * {@code Validator} to resolve constraints.
	 * @param validator the validator
	 */
	public ValidatorConstraintResolver(Validator validator) {
		this(validator, ValidatorConstraintLookup.all());
	}

	private ValidatorConstraintResolver(Validator validator, ValidatorConstraintLookup lookup) {
		this.validator = validator;
		this.lookup = lookup;
	}

	/**
	 * Returns a new {@code ValidatorConstraintResolver} that uses the same
	 * {@link Validator} as this resolver and the given {@link ValidatorConstraintLookup}
	 * to find a property's constraints. The lookup replaces any lookup that this resolver
	 * was configured with.
	 * @param lookup the constraint lookup
	 * @return the new resolver
	 * @since 4.2.0
	 * @see ValidatorConstraintLookup#all()
	 * @see ValidatorConstraintLookup#inGroups(Class...)
	 */
	public ValidatorConstraintResolver withConstraints(ValidatorConstraintLookup lookup) {
		Assert.notNull(lookup, "'lookup' must not be null");
		return new ValidatorConstraintResolver(this.validator, lookup);
	}

	@Override
	public List<Constraint> resolveForProperty(String property, Class<?> clazz) {
		List<Constraint> constraints = new ArrayList<>();
		BeanDescriptor beanDescriptor = this.validator.getConstraintsForClass(clazz);
		PropertyDescriptor propertyDescriptor = beanDescriptor.getConstraintsForProperty(property);
		if (propertyDescriptor != null) {
			for (ConstraintDescriptor<?> constraintDescriptor : this.lookup.lookup(propertyDescriptor)) {
				constraints.add(new Constraint(constraintDescriptor.getAnnotation().annotationType().getName(),
						constraintDescriptor.getAttributes()));
			}
		}
		return constraints;
	}

}
