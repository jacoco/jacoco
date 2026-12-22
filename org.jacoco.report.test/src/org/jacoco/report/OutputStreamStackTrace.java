/*******************************************************************************
 * Copyright (c) 2009, 2026 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Evgeny Mandrikov - initial API and implementation
 *
 *******************************************************************************/
package org.jacoco.report;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public final class OutputStreamStackTrace extends FilterOutputStream {

	public final List<String> stack = new ArrayList<String>();

	private final Class<?> testClass;

	public OutputStreamStackTrace(final Class<?> testClass,
			final OutputStream out) {
		super(out);
		this.testClass = testClass;
	}

	@Override
	public void close() throws IOException {
		super.close();
		for (final StackTraceElement stackTraceElement : Thread.currentThread()
				.getStackTrace()) {
			String className = stackTraceElement.getClassName();
			final int i = className.indexOf('$');
			if (i > 0) {
				className = className.substring(0, i);
			}
			if (className.equals(testClass.getName())) {
				break;
			} else if (stack.isEmpty() || !className.equals(
					/* JDK 21: stack.getLast */ stack.get(stack.size() - 1))) {
				stack.add(className);
			}
		}
	}

}
