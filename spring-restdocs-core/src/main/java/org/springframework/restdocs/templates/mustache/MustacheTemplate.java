/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.templates.mustache;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.restdocs.templates.Template;

/**
 * An adapter that exposes a compiled <a href="https://mustache.github.io">Mustache</a>
 * template as a {@link Template}.
 *
 * @author Andy Wilkinson
 */
public class MustacheTemplate implements Template {

	private final com.samskivert.mustache.Template delegate;

	private final Map<String, Object> context;

	/**
	 * Creates a new {@code MustacheTemplate} that adapts the given {@code delegate}.
	 * @param delegate the delegate to adapt
	 * @since 4.0.0
	 */
	public MustacheTemplate(com.samskivert.mustache.Template delegate) {
		this(delegate, Collections.<String, Object>emptyMap());
	}

	/**
	 * Creates a new {@code MustacheTemplate} that adapts the given {@code delegate}.
	 * During rendering, the given {@code context} and the context passed into
	 * {@link #render(Map)} will be combined and then passed to the delegate when it is
	 * {@link com.samskivert.mustache.Template#execute executed}.
	 * @param delegate the delegate to adapt
	 * @param context the context
	 * @since 4.0.0
	 */
	public MustacheTemplate(com.samskivert.mustache.Template delegate, Map<String, Object> context) {
		this.delegate = delegate;
		this.context = context;
	}

	@Override
	public String render(Map<String, Object> context) {
		Map<String, Object> combinedContext = new HashMap<>(this.context);
		combinedContext.putAll(context);
		return this.delegate.execute(combinedContext);
	}

}
