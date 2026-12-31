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
package org.jacoco.core.test.validation.scala;

import org.jacoco.core.test.validation.ValidationTestBase;
import org.jacoco.core.test.validation.scala.targets.ScalaAnonymousFunctionTarget;
import org.junit.Test;

/**
 * Test of anonymous functions.
 */
public class ScalaAnonymousFunctionTest extends ValidationTestBase {

	public ScalaAnonymousFunctionTest() {
		super(ScalaAnonymousFunctionTarget.class);
	}

	@Test
	public void bytecodeSnapshots() throws Exception {
		assertSnapshot(
				Class.forName(
						ScalaAnonymousFunctionTarget.class.getName() + "$"),
				"main", "callsite.txt");
		assertSnapshot(
				Class.forName(
						ScalaAnonymousFunctionTarget.class.getName() + "$"),
				"\\$anonfun\\$main\\$1", "anonfun.txt");
	}

}
