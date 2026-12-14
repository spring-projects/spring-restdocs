/*
 * Copyright and licensing information for this source code can be found in
 * the NOTICE and LICENSE files distributed with this project.
 */

package org.springframework.restdocs.asciidoctor;

import java.util.ArrayList;
import java.util.List;

import org.asciidoctor.log.LogHandler;
import org.asciidoctor.log.LogRecord;

public class CapturingLogHandler implements LogHandler {

	private static final List<LogRecord> logRecords = new ArrayList<LogRecord>();

	@Override
	public void log(LogRecord logRecord) {
		logRecords.add(logRecord);
	}

	static List<LogRecord> getLogRecords() {
		return logRecords;
	}

	static void clear() {
		logRecords.clear();
	}

}
