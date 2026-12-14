/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.payload;

import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import org.springframework.restdocs.payload.JsonFieldProcessor.ExtractedField;
import org.springframework.util.Assert;

/**
 * {@code JsonFieldPaths} provides support for extracting fields paths from JSON
 * structures and identifying uncommon paths.
 *
 * @author Andy Wilkinson
 */
final class JsonFieldPaths {

	private final Set<String> uncommonFieldPaths;

	private JsonFieldPaths(Set<String> uncommonFieldPaths) {
		this.uncommonFieldPaths = uncommonFieldPaths;
	}

	Set<String> getUncommon() {
		return this.uncommonFieldPaths;
	}

	static JsonFieldPaths from(Collection<?> items) {
		Set<Set<String>> itemsFieldPaths = new HashSet<>();
		Set<String> allFieldPaths = new HashSet<>();
		for (Object item : items) {
			Set<String> paths = new LinkedHashSet<>();
			from(paths, "", item);
			itemsFieldPaths.add(paths);
			allFieldPaths.addAll(paths);
		}
		Set<String> uncommonFieldPaths = new HashSet<>();
		for (Set<String> itemFieldPaths : itemsFieldPaths) {
			Set<String> uncommonForItem = new HashSet<>(allFieldPaths);
			uncommonForItem.removeAll(itemFieldPaths);
			uncommonFieldPaths.addAll(uncommonForItem);
		}
		return new JsonFieldPaths(uncommonFieldPaths);
	}

	@SuppressWarnings("unchecked")
	private static void from(Set<String> paths, String parent, @Nullable Object object) {
		if (object instanceof List) {
			String path = append(parent, "[]");
			paths.add(path);
			from(paths, path, (List<?>) object);
		}
		else if (object instanceof Map) {
			from(paths, parent, (Map<String, ?>) object);
		}
		else if (ExtractedField.ABSENT.equals(object)) {
			paths.add(parent);
		}
	}

	private static void from(Set<String> paths, String parent, List<?> items) {
		for (Object item : items) {
			from(paths, parent, item);
		}
	}

	private static void from(Set<String> paths, String parent, Map<String, ?> map) {
		for (Entry<?, ?> entry : map.entrySet()) {
			Object key = entry.getKey();
			Assert.notNull(key, "Unexpected null key in JSON-originated map");
			String path = append(parent, key);
			paths.add(path);
			from(paths, path, entry.getValue());
		}
	}

	private static String append(String path, Object suffix) {
		return (path.length() == 0) ? ("" + suffix) : (path + "." + suffix);
	}

}
