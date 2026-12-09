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
package org.jacoco.core.test.validation.kotlin;

import org.jacoco.core.test.validation.kotlin.targets.KotlinBridgeTarget;
import org.junit.Test;

/**
 * Test of code coverage in {@link KotlinBridgeTarget}.
 */
public class KotlinBridgeTest extends KotlinValidationTestBase {

	public KotlinBridgeTest() {
		super(KotlinBridgeTarget.class);
	}

	@Test
	public void bytecodeSnapshots() throws Exception {
		assertSnapshot(KotlinBridgeTarget.C.class, "m\\(\\)Ljava/lang/Object;",
				"bridge.txt", //
				KOTLIN_1_5, KOTLIN_1_4);
	}

}
