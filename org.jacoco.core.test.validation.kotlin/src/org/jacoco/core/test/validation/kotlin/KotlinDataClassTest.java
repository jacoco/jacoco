/*******************************************************************************
 * Copyright (c) 2009, 2026 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Fabian Mastenbroek - initial API and implementation
 *
 *******************************************************************************/
package org.jacoco.core.test.validation.kotlin;

import org.jacoco.core.test.validation.kotlin.targets.KotlinDataClassTarget;
import org.junit.Test;

/**
 * Test of <code>data class</code>es.
 */
public class KotlinDataClassTest extends KotlinValidationTestBase {

	public KotlinDataClassTest() {
		super(KotlinDataClassTarget.class);
	}

	/** Starting from {@link #KOTLIN_2_0} */
	@Test
	public void bytecodeSnapshots() throws Exception {
		assertSnapshot(KotlinDataClassTarget.DataClass.class, "hashCode",
				"hashCode.txt", KOTLIN_2_0);
	}

}
