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

import org.jacoco.core.test.validation.ValidationTestBase;
import org.jacoco.core.test.validation.kotlin.targets.KotlinSerializableEnumTarget;
import org.junit.Test;

/**
 * Test of code coverage in {@link KotlinSerializableEnumTarget}.
 */
public class KotlinSerializableEnumTest extends ValidationTestBase {

	public KotlinSerializableEnumTest() {
		super(KotlinSerializableEnumTarget.class);
	}

	@Test
	public void test_method_count() {
		assertMethodCount(/* main + static initializer */2);
	}

	@Test
	public void bytecodeSnapshots() throws Exception {
		assertSnapshot(KotlinSerializableEnumTarget.E.class,
				"_init_\\$_anonymous_", //
				"init.txt");
		assertSnapshot(KotlinSerializableEnumTarget.E.Companion.class,
				"serializer", //
				"serializer.txt");
		assertSnapshot(KotlinSerializableEnumTarget.E.Companion.class,
				"get\\$cachedSerializer", //
				"cached_serializer.txt");
	}

}
