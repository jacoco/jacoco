/*******************************************************************************
 * Copyright (c) 2009, 2026 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Varun Niraj Agarwal - initial API and implementation
 *
 *******************************************************************************/
package org.jacoco.agent.rt.internal;

import java.lang.management.ManagementFactory;
import java.util.List;

/**
 * Detects whether the JVM is recording an AOT cache.
 */
final class AotRecording {

	private AotRecording() {
		// no instances
	}

	static boolean isRecording() {
		try {
			return isRecording(
					ManagementFactory.getRuntimeMXBean().getInputArguments());
		} catch (final Throwable e) {
			// java.lang.management may be unavailable
			return false;
		}
	}

	static boolean isRecording(final List<String> arguments) {
		for (final String argument : arguments) {
			if ("-XX:AOTMode=record".equals(argument)
					|| "-XX:+AOTRecordTraining".equals(argument)) {
				return true;
			}
		}
		return false;
	}

}
