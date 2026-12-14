/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.asciidoctor;

import org.asciidoctor.ast.Document;
import org.asciidoctor.extension.Preprocessor;
import org.asciidoctor.extension.PreprocessorReader;
import org.asciidoctor.extension.Reader;

/**
 * {@link Preprocessor} that sets defaults for REST Docs-related {@link Document}
 * attributes.
 *
 * @author Andy Wilkinson
 */
final class DefaultAttributesPreprocessor extends Preprocessor {

	private final SnippetsDirectoryResolver snippetsDirectoryResolver = new SnippetsDirectoryResolver();

	@Override
	public Reader process(Document document, PreprocessorReader reader) {
		document.setAttribute("snippets", this.snippetsDirectoryResolver.getSnippetsDirectory(document.getAttributes()),
				false);
		return reader;
	}

}
