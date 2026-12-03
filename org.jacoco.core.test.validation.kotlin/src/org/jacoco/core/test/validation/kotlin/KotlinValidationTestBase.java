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

import static org.junit.Assert.fail;

import org.jacoco.core.test.validation.ValidationTestBase;

public abstract class KotlinValidationTestBase extends ValidationTestBase {

	public static class KotlinVersion {
		private final int major;
		private final int minor;
		private final int patch;

		public KotlinVersion(final int major, final int minor) {
			this(major, minor, 0);
		}

		public KotlinVersion(final int major, final int minor,
				final int patch) {
			this.major = major;
			this.minor = minor;
			this.patch = patch;
		}

		public boolean isBeforeOrEqualCurrent() {
			return kotlin.KotlinVersion.CURRENT.isAtLeast(major, minor, patch);
		}

		public String name() {
			return major + "." + minor + (patch != 0 ? "." + patch : "");
		}
	}

	protected static final KotlinVersion KOTLIN_1_2 = new KotlinVersion(1, 2);
	protected static final KotlinVersion KOTLIN_1_3 = new KotlinVersion(1, 3);
	protected static final KotlinVersion KOTLIN_1_3_30 = new KotlinVersion(1, 3,
			30);
	protected static final KotlinVersion KOTLIN_1_3_40 = new KotlinVersion(1, 3,
			40);
	protected static final KotlinVersion KOTLIN_1_3_60 = new KotlinVersion(1, 3,
			60);
	protected static final KotlinVersion KOTLIN_1_3_70 = new KotlinVersion(1, 3,
			70);
	protected static final KotlinVersion KOTLIN_1_4 = new KotlinVersion(1, 4);
	protected static final KotlinVersion KOTLIN_1_5 = new KotlinVersion(1, 5);
	protected static final KotlinVersion KOTLIN_1_5_30 = new KotlinVersion(1, 5,
			30);
	protected static final KotlinVersion KOTLIN_1_6 = new KotlinVersion(1, 6);
	protected static final KotlinVersion KOTLIN_1_6_20 = new KotlinVersion(1, 6,
			20);
	protected static final KotlinVersion KOTLIN_1_7 = new KotlinVersion(1, 7);
	protected static final KotlinVersion KOTLIN_1_7_20 = new KotlinVersion(1, 7,
			20);
	protected static final KotlinVersion KOTLIN_2_0 = new KotlinVersion(2, 0);
	protected static final KotlinVersion KOTLIN_2_1 = new KotlinVersion(2, 1);
	protected static final KotlinVersion KOTLIN_2_2 = new KotlinVersion(2, 2);
	protected static final KotlinVersion KOTLIN_2_3 = new KotlinVersion(2, 3);
	protected static final KotlinVersion KOTLIN_2_4 = new KotlinVersion(2, 4);
	protected static final KotlinVersion KOTLIN_2_4_20 = new KotlinVersion(2, 4,
			20);
	protected static final KotlinVersion KOTLIN_2_5 = new KotlinVersion(2, 5);

	protected KotlinValidationTestBase(final Class<?> target) {
		super(target);
	}

	/**
	 * @param kotlinVersions
	 *            Kotlin compiler versions where changes were observed, in
	 *            descending order till the version used for the first snapshot
	 */
	protected void assertSnapshot(final Class<?> targetClass,
			final String targetMethod, final String baseName,
			final KotlinVersion... kotlinVersions) throws Exception {
		for (final KotlinVersion kotlinVersion : kotlinVersions) {
			if (kotlinVersion.isBeforeOrEqualCurrent()) {
				assertSnapshot(targetClass, targetMethod,
						kotlinVersion.name() + "/" + baseName);
				return;
			}
		}
		fail();
	}

}
