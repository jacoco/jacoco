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
import org.jacoco.core.test.validation.kotlin.targets.KotlinSerializableObjectTarget;
import org.junit.Test;

/**
 * Test of code coverage in {@link KotlinSerializableObjectTarget}.
 */
public class KotlinSerializableObjectTest extends ValidationTestBase {

	public KotlinSerializableObjectTest() {
		super(KotlinSerializableObjectTarget.class);
	}

	@Test
	public void test_method_count() {
		assertMethodCount(/* main + static initializer */2);
	}

	@Test
	public void bytecodeSnapshots() throws Exception {
		assertSnapshot(KotlinSerializableObjectTarget.Example.class,
				"_init_\\$_anonymous_", //
				"init.txt");
		assertSnapshot(KotlinSerializableObjectTarget.Example.class,
				"serializer", //
				"serializer.txt");
		assertSnapshot(KotlinSerializableObjectTarget.Example.class,
				"get\\$cachedSerializer", //
				"cached_serializer.txt");
	}

}
