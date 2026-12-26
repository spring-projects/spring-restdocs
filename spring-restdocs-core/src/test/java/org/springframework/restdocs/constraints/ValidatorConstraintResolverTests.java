/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.constraints;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.validation.GroupSequence;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import org.assertj.core.api.Condition;
import org.assertj.core.description.TextDescription;
import org.hibernate.validator.constraints.CompositionType;
import org.hibernate.validator.constraints.ConstraintComposition;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/**
 * Tests for {@link ValidatorConstraintResolver}.
 *
 * @author Andy Wilkinson
 */
class ValidatorConstraintResolverTests {

	private final ValidatorConstraintResolver resolver = new ValidatorConstraintResolver();

	@Test
	void singleFieldConstraint() {
		List<Constraint> constraints = this.resolver.resolveForProperty("single", ConstrainedFields.class);
		assertThat(constraints).hasSize(1);
		assertThat(constraints.get(0).getName()).isEqualTo(NotNull.class.getName());
	}

	@Test
	void multipleFieldConstraints() {
		List<Constraint> constraints = this.resolver.resolveForProperty("multiple", ConstrainedFields.class);
		assertThat(constraints).hasSize(2);
		assertThat(constraints.get(0)).is(constraint(NotNull.class));
		assertThat(constraints.get(1)).is(constraint(Size.class).config("min", 8).config("max", 16));
	}

	@Test
	void noFieldConstraints() {
		List<Constraint> constraints = this.resolver.resolveForProperty("none", ConstrainedFields.class);
		assertThat(constraints).hasSize(0);
	}

	@Test
	void compositeConstraint() {
		List<Constraint> constraints = this.resolver.resolveForProperty("composite", ConstrainedFields.class);
		assertThat(constraints).hasSize(1);
	}

	@Test
	void constraintsIrrespectiveOfGroups() {
		assertThat(this.resolver.resolveForProperty("id", GroupedFields.class)).hasSize(2)
			.haveExactly(1, constraint(NotNull.class))
			.haveExactly(1, constraint(Null.class));
	}

	@Test
	void constraintsWithAllLookup() {
		ValidatorConstraintResolver resolver = this.resolver.withConstraints(ValidatorConstraintLookup.all());
		assertThat(resolver.resolveForProperty("id", GroupedFields.class)).hasSize(2)
			.haveExactly(1, constraint(NotNull.class))
			.haveExactly(1, constraint(Null.class));
	}

	@Test
	void constraintsForEachGroupFromSameResolver() {
		ValidatorConstraintResolver onCreate = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnCreate.class));
		ValidatorConstraintResolver onEdit = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnEdit.class));
		assertThat(onCreate.resolveForProperty("id", GroupedFields.class)).singleElement()
			.is(constraint(NotNull.class));
		assertThat(onEdit.resolveForProperty("id", GroupedFields.class)).singleElement().is(constraint(Null.class));
	}

	@Test
	void constraintsWithDefaultGroup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(Default.class));
		assertThat(resolver.resolveForProperty("name", GroupedFields.class)).singleElement()
			.is(constraint(NotBlank.class));
		assertThat(resolver.resolveForProperty("id", GroupedFields.class)).isEmpty();
	}

	@Test
	void constraintsInMultipleGroups() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnCreate.class, OnEdit.class));
		assertThat(resolver.resolveForProperty("id", GroupedFields.class)).hasSize(2)
			.haveExactly(1, constraint(NotNull.class))
			.haveExactly(1, constraint(Null.class));
	}

	@Test
	void constraintsInGroupThatInheritsFromAnotherGroup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnImport.class));
		assertThat(resolver.resolveForProperty("id", GroupedFields.class)).singleElement()
			.is(constraint(NotNull.class));
	}

	@Test
	void constraintsInGroupDoNotIncludeDefaultGroup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnCreate.class));
		assertThat(resolver.resolveForProperty("code", GroupedFields.class)).singleElement()
			.is(constraint(Size.class).config("min", 2));
	}

	@Test
	void constraintsInGroupAndDefaultGroup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnCreate.class, Default.class));
		assertThat(resolver.resolveForProperty("code", GroupedFields.class)).hasSize(2)
			.haveExactly(1, constraint(NotNull.class))
			.haveExactly(1, constraint(Size.class).config("min", 2));
	}

	@Test
	void constraintsInGroupThatExtendsDefaultGroup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnSave.class));
		assertThat(resolver.resolveForProperty("code", GroupedFields.class)).hasSize(2)
			.haveExactly(1, constraint(NotNull.class))
			.haveExactly(1, constraint(Size.class).config("max", 10));
	}

	@Test
	void constraintsInNoMatchingGroup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnCreate.class));
		assertThat(resolver.resolveForProperty("name", GroupedFields.class)).isEmpty();
	}

	@Test
	void constraintsWithDefaultGroupWhenDefaultGroupIsRedefined() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(Default.class));
		assertThat(resolver.resolveForProperty("name", RedefinedDefaultGroupFields.class)).hasSize(2)
			.haveExactly(1, constraint(NotNull.class))
			.haveExactly(1, constraint(Size.class).config("min", 1));
	}

	@Test
	void withConstraintsReplacesPreviouslyConfiguredLookup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(OnCreate.class))
			.withConstraints(ValidatorConstraintLookup.inGroups(OnEdit.class));
		assertThat(resolver.resolveForProperty("id", GroupedFields.class)).singleElement().is(constraint(Null.class));
	}

	@Test
	void inGroupsWithNoGroupsIsRejected() {
		assertThatIllegalArgumentException().isThrownBy(ValidatorConstraintLookup::inGroups)
			.withMessage("'groups' must not be empty");
	}

	@Test
	void inGroupsWithNullGroupIsRejected() {
		Class<?>[] groups = new Class<?>[] { OnCreate.class, null };
		assertThatIllegalArgumentException().isThrownBy(() -> ValidatorConstraintLookup.inGroups(groups))
			.withMessage("'groups' must not contain null elements");
	}

	@Test
	void constraintsWithCustomLookup() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints((descriptor) -> descriptor.findConstraints()
				.unorderedAndMatchingGroups(OnEdit.class)
				.getConstraintDescriptors());
		assertThat(resolver.resolveForProperty("id", GroupedFields.class)).singleElement().is(constraint(Null.class));
	}

	@Test
	void noConstraintsForUnconstrainedPropertyWithGroups() {
		ValidatorConstraintResolver resolver = this.resolver
			.withConstraints(ValidatorConstraintLookup.inGroups(Default.class));
		assertThat(resolver.resolveForProperty("none", ConstrainedFields.class)).isEmpty();
	}

	private ConstraintCondition constraint(final Class<? extends Annotation> annotation) {
		return new ConstraintCondition(annotation);
	}

	private static final class ConstrainedFields {

		@NotNull
		private @Nullable String single;

		@NotNull
		@Size(min = 8, max = 16)
		private @Nullable String multiple;

		@SuppressWarnings("unused")
		private @Nullable String none;

		@CompositeConstraint
		private @Nullable String composite;

	}

	private static final class GroupedFields {

		@NotNull(groups = OnCreate.class)
		@Null(groups = OnEdit.class)
		private @Nullable Long id;

		@NotBlank
		private @Nullable String name;

		@NotNull
		@Size(min = 2, groups = OnCreate.class)
		@Size(max = 10, groups = OnSave.class)
		private @Nullable String code;

	}

	@GroupSequence({ RedefinedDefaultGroupFields.class, OnCreate.class })
	private static final class RedefinedDefaultGroupFields {

		@NotNull
		@Size(min = 1, groups = OnCreate.class)
		private @Nullable String name;

	}

	interface OnCreate {

	}

	interface OnEdit {

	}

	interface OnImport extends OnCreate {

	}

	interface OnSave extends Default {

	}

	@ConstraintComposition(CompositionType.OR)
	@Null
	@NotBlank
	@Target(ElementType.FIELD)
	@Retention(RetentionPolicy.RUNTIME)
	@jakarta.validation.Constraint(validatedBy = {})
	private @interface CompositeConstraint {

		String message() default "Must be null or not blank";

		Class<?>[] groups() default {};

		Class<? extends Payload>[] payload() default {};

	}

	private static final class ConstraintCondition extends Condition<Constraint> {

		private final Class<?> annotation;

		private final Map<String, Object> configuration = new HashMap<>();

		private ConstraintCondition(Class<?> annotation) {
			this.annotation = annotation;
			as(new TextDescription("Constraint named %s with configuration %s", this.annotation, this.configuration));
		}

		private ConstraintCondition config(String key, Object value) {
			this.configuration.put(key, value);
			return this;
		}

		@Override
		public boolean matches(Constraint constraint) {
			if (!constraint.getName().equals(this.annotation.getName())) {
				return false;
			}
			for (Entry<String, Object> entry : this.configuration.entrySet()) {
				if (!entry.getValue().equals(constraint.getConfiguration().get(entry.getKey()))) {
					return false;
				}
			}
			return true;
		}

	}

}
