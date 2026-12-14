/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.config;

import org.springframework.restdocs.templates.TemplateFormat;

/**
 * An encapsulation of the configuration for documentation snippets.
 *
 * @author Andy Wilkinson
 * @since 1.1.0
 */
class SnippetConfiguration {

	private final String encoding;

	private final TemplateFormat format;

	SnippetConfiguration(String encoding, TemplateFormat templateFormat) {
		this.encoding = encoding;
		this.format = templateFormat;
	}

	String getEncoding() {
		return this.encoding;
	}

	TemplateFormat getTemplateFormat() {
		return this.format;
	}

}
