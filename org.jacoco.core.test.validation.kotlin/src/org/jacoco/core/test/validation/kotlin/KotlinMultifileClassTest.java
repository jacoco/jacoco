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
package org.jacoco.core.test.validation.kotlin;

import java.lang.reflect.Method;

/**
 * Test of code coverage in synthetic Kotlin multifile class part.
 */
public class KotlinMultifileClassTest extends KotlinValidationTestBase {

	public KotlinMultifileClassTest() throws ClassNotFoundException {
		super(Class.forName(
				"org.jacoco.core.test.validation.kotlin.targets.KotlinMultifileClassTarget__KotlinMultifileClassTargetKt"));
	}

	@Override
	protected void run(final Class<?> targetClass) throws Exception {
		final Method main = targetClass.getMethod("main", String[].class);
		main.setAccessible(true);
		main.invoke(null, (Object) new String[0]);
	}

}
