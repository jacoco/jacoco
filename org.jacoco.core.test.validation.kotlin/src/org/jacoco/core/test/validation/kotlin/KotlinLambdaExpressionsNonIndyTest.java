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

import org.jacoco.core.test.validation.kotlin.targets.KotlinLambdaExpressionsNonIndyTarget;
import org.junit.Test;

/**
 * Test of code coverage in {@link KotlinLambdaExpressionsNonIndyTarget}.
 */
public class KotlinLambdaExpressionsNonIndyTest
		extends KotlinValidationTestBase {

	public KotlinLambdaExpressionsNonIndyTest() {
		super(KotlinLambdaExpressionsNonIndyTarget.class);
	}

	@Test
	public void bytecodeSnapshots() throws Exception {
		assertSnapshot(KotlinLambdaExpressionsNonIndyTarget.class, "main",
				"callsite.txt", //
				KOTLIN_2_0);
		final Class<?> lambdaClass = Class
				.forName(KotlinLambdaExpressionsNonIndyTarget.class.getName()
						+ "$main$1");
		assertSnapshot(lambdaClass, "run", "body.txt", //
				KOTLIN_2_0);
		assertSnapshot(lambdaClass, "<clinit>", "clinit.txt", //
				KOTLIN_2_0);
		assertSnapshot(lambdaClass, "<init>", "init.txt", //
				KOTLIN_2_0);
	}

}
