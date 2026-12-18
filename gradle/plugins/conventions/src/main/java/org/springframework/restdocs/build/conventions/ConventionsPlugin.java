/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.build.conventions;

import org.gradle.api.Plugin;
import org.gradle.api.Project;

import io.spring.gradle.conventions.legal.LegalConventionsPlugin;
import io.spring.gradle.conventions.pom.PomConventionsPlugin;

/**
 * A {@link Plugin} that applies the Spring REST Docs project's Gradle build conventions.
 *
 * @author Andy Wilkinson
 */
public class ConventionsPlugin implements Plugin<Project> {

	@Override
	public void apply(Project project) {
		new JavaBasePluginConventions(project).apply();
		new MavenPublishPluginConventions(project).apply();
		new JavaTestFixturesPluginConventions(project).apply();
		new NoHttpConventions(project).apply();
		project.getPlugins().apply(LegalConventionsPlugin.class);
		project.getPlugins().apply(PomConventionsPlugin.class);
	}

}
