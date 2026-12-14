/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.build.conventions;

import javax.inject.Inject;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileSystemOperations;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;

/**
 * Task to sync legal resources for inclusion in published jars.
 *
 * @author Andy Wilkinson
 */
public abstract class SyncLegalResources extends DefaultTask {

	private final FileSystemOperations fileSystemOperations;

	@Inject
	public SyncLegalResources(FileSystemOperations fileSystemOperations) {
		this.fileSystemOperations = fileSystemOperations;
		getNotice().convention(getProject().getRootProject().getLayout().getProjectDirectory().file("NOTICE"));
		getLicense().convention(getProject().getRootProject().getLayout().getProjectDirectory().file("LICENSE"));
		getDestinationDirectory().convention(getProject().getLayout().getBuildDirectory().dir(getName()));
	}

	@OutputDirectory
	public abstract DirectoryProperty getDestinationDirectory();

	@InputFile
	@PathSensitive(PathSensitivity.NAME_ONLY)
	public abstract RegularFileProperty getNotice();

	@InputFile
	@PathSensitive(PathSensitivity.NAME_ONLY)
	public abstract RegularFileProperty getLicense();

	@TaskAction
	void syncLegalResources() {
		this.fileSystemOperations.sync((spec) -> {
			spec.into(getDestinationDirectory());
			spec.from(getNotice(), getLicense());
		});
	}

}
