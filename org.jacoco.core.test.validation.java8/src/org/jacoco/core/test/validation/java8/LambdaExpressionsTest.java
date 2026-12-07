/*******************************************************************************
 * Copyright (c) 2009, 2026 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Marc R. Hoffmann - initial API and implementation
 *
 *******************************************************************************/
package org.jacoco.core.test.validation.java8;

import org.jacoco.core.test.validation.ValidationTestBase;
import org.jacoco.core.test.validation.java8.targets.LambdaExpressionsTarget;
import org.junit.Test;

/**
 * Tests for different lambda expressions.
 */
public class LambdaExpressionsTest extends ValidationTestBase {

	public LambdaExpressionsTest() {
		super(LambdaExpressionsTarget.class);
	}

	@Test
	public void bytecodeSnapshots() throws Exception {
		final String version = !isJDKCompiler ? "ecj" : "";
		assertSnapshot(LambdaExpressionsTarget.class, "main",
				version + "/callsite.txt");
		assertSnapshot(LambdaExpressionsTarget.class, "lambda(\\$main)?\\$0",
				"body.txt");
	}

}
