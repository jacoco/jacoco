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

/**
 * Test of code coverage in synthetic Kotlin file facade.
 */
public class KotlinJvmSyntheticFileTest extends KotlinValidationTestBase {

	public KotlinJvmSyntheticFileTest() throws ClassNotFoundException {
		super(Class.forName(
				"org.jacoco.core.test.validation.kotlin.targets.KotlinJvmSyntheticFileTarget"));
	}

}
