/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.operation.preprocess;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * A {@link HeaderFilter} that excludes a header if its name is an exact match.
 *
 * @author Andy Wilkinson
 */
class ExactMatchHeaderFilter implements HeaderFilter {

	private final Set<String> headersToExclude;

	ExactMatchHeaderFilter(String... headersToExclude) {
		this.headersToExclude = new HashSet<>(Arrays.asList(headersToExclude));
	}

	@Override
	public boolean excludeHeader(String name) {
		return this.headersToExclude.contains(name);
	}

}
