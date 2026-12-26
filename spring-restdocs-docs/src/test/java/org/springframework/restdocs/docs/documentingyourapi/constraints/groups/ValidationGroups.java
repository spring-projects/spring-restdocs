/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.docs.documentingyourapi.constraints.groups;

import java.util.List;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import org.junit.jupiter.api.Test;

import org.springframework.restdocs.constraints.ConstraintDescriptions;
import org.springframework.restdocs.constraints.ValidatorConstraintLookup;
import org.springframework.restdocs.constraints.ValidatorConstraintResolver;

import static org.assertj.core.api.Assertions.assertThat;

public class ValidationGroups {

	@Test
	void test() {
		ValidatorConstraintResolver onCreate = new ValidatorConstraintResolver()
			.withConstraints(ValidatorConstraintLookup.inGroups(OnCreate.class)); // <1>
		ConstraintDescriptions userConstraints = new ConstraintDescriptions(UserInput.class, onCreate); // <2>
		List<String> descriptions = userConstraints.descriptionsForProperty("id"); // <3>
		assertThat(descriptions).containsExactly("Must be null");
	}

	static class UserInput {

		@Null(groups = OnCreate.class)
		@NotNull(groups = OnUpdate.class)
		Long id;

	}

	interface OnCreate {

	}

	interface OnUpdate {

	}

}
