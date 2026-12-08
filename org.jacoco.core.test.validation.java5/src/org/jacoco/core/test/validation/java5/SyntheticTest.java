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
package org.jacoco.core.test.validation.java5;

import java.io.IOException;

import org.jacoco.core.internal.instr.InstrSupport;
import org.jacoco.core.test.TargetLoader;
import org.jacoco.core.test.validation.ValidationTestBase;
import org.jacoco.core.test.validation.java5.targets.SyntheticTarget;
import org.junit.Test;
import org.objectweb.asm.Opcodes;

/**
 * Test of filtering of synthetic methods.
 */
public class SyntheticTest extends ValidationTestBase {

	public SyntheticTest() {
		super(SyntheticTarget.class);
	}

	@Test
	public void test_method_count() {
		assertMethodCount(5);
	}

	private static int bytecodeVersion() throws IOException {
		return InstrSupport.getMajorVersion(
				TargetLoader.getClassDataAsBytes(SyntheticTarget.class));
	}

	@Test
	public void bytecodeSnapshots() throws Exception {
		final String version = !isJDKCompiler ? "ecj" : "";
		final Class<?> innerClass = Class
				.forName(SyntheticTarget.class.getName() + "$Inner");
		if (bytecodeVersion() < Opcodes.V11) {
			// prior to https://openjdk.org/jeps/181 Nest-Based Access Control
			assertSnapshot(SyntheticTarget.class, "access\\$(100|1)",
					version + "/field_getter.txt");
			assertSnapshot(SyntheticTarget.class, "access\\$(102|2)",
					version + "/field_setter.txt");
			assertSnapshot(innerClass, "access\\$(200|1)",
					"method_accessor.txt");
			assertSnapshot(innerClass, "inc", //
					version + "/access.txt");
		} else {
			assertSnapshot(innerClass, "inc", //
					"nestmate.txt");
		}
		assertSnapshot(innerClass, "get\\(\\)Ljava/lang/Object;",
				version + "/bridge.txt");
	}

}
