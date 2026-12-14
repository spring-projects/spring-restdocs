/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.snippet;

import org.springframework.restdocs.RestDocumentationContext;
import org.springframework.util.PropertyPlaceholderHelper.PlaceholderResolver;

/**
 * A {@link PlaceholderResolverFactory} that creates
 * {@link RestDocumentationContextPlaceholderResolver} instances.
 *
 * @author Andy Wilkinson
 * @since 1.1.0
 */
public final class RestDocumentationContextPlaceholderResolverFactory implements PlaceholderResolverFactory {

	@Override
	public PlaceholderResolver create(RestDocumentationContext context) {
		return new RestDocumentationContextPlaceholderResolver(context);
	}

}
