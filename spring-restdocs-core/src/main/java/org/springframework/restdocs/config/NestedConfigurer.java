/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.config;

/**
 * A configurer that is nested and, therefore, has a parent.
 *
 * @param <PARENT> the parent's type
 * @author Andy Wilkinson
 * @since 1.1.0
 */
interface NestedConfigurer<PARENT> {

	/**
	 * Returns the configurer's parent.
	 * @return the parent
	 */
	PARENT and();

}
