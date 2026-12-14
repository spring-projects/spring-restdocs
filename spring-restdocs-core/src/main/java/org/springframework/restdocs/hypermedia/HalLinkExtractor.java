/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.hypermedia;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.jspecify.annotations.Nullable;

import org.springframework.http.MediaType;

/**
 * {@link LinkExtractor} that extracts links in Hypermedia Application Language (HAL)
 * format.
 *
 * @author Andy Wilkinson
 * @author Oliver Drotbohm
 */
class HalLinkExtractor extends AbstractJsonLinkExtractor {

	static final MediaType HAL_MEDIA_TYPE = new MediaType("application", "hal+json");

	static final MediaType VND_HAL_MEDIA_TYPE = new MediaType("application", "vnd.hal+json");

	static final MediaType HAL_FORMS_MEDIA_TYPE = new MediaType("application", "prs.hal-forms+json");

	@Override
	public Map<String, List<Link>> extractLinks(Map<String, Object> json) {
		Map<String, List<Link>> extractedLinks = new LinkedHashMap<>();
		Object possibleLinks = json.get("_links");
		if (possibleLinks instanceof Map) {
			@SuppressWarnings("unchecked")
			Map<String, Object> links = (Map<String, Object>) possibleLinks;
			for (Entry<String, Object> entry : links.entrySet()) {
				String rel = entry.getKey();
				extractedLinks.put(rel, convertToLinks(entry.getValue(), rel));
			}
		}
		return extractedLinks;
	}

	private static List<Link> convertToLinks(Object object, String rel) {
		List<Link> links = new ArrayList<>();
		if (object instanceof Collection) {
			@SuppressWarnings("unchecked")
			Collection<Object> possibleLinkObjects = (Collection<Object>) object;
			for (Object possibleLinkObject : possibleLinkObjects) {
				maybeAddLink(maybeCreateLink(rel, possibleLinkObject), links);
			}
		}
		else {
			maybeAddLink(maybeCreateLink(rel, object), links);
		}
		return links;
	}

	private static @Nullable Link maybeCreateLink(String rel, Object possibleLinkObject) {
		if (possibleLinkObject instanceof Map) {
			Map<?, ?> possibleLinkMap = (Map<?, ?>) possibleLinkObject;
			Object hrefObject = possibleLinkMap.get("href");
			if (hrefObject instanceof String) {
				Object titleObject = possibleLinkMap.get("title");
				return new Link(rel, (String) hrefObject,
						(titleObject instanceof String) ? (String) titleObject : null);
			}
		}
		return null;
	}

	private static void maybeAddLink(@Nullable Link possibleLink, List<Link> links) {
		if (possibleLink != null) {
			links.add(possibleLink);
		}
	}

}
