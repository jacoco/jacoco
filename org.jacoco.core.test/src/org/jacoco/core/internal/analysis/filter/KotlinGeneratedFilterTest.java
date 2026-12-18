/*******************************************************************************
 * Copyright (c) 2009, 2026 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Nikolay Krasko - initial API and implementation
 *
 *******************************************************************************/
package org.jacoco.core.internal.analysis.filter;

import org.jacoco.core.internal.instr.InstrSupport;
import org.junit.Test;
import org.objectweb.asm.Label;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.MethodNode;

/**
 * Unit tests for {@link KotlinGeneratedFilter}.
 */
public class KotlinGeneratedFilterTest extends FilterTestBase {

	private final IFilter filter = new KotlinGeneratedFilter();

	@Test
	public void should_filter_deserializeLambda() {
		assertSnapshot(filter,
				"snapshots/KotlinLambdaSerializableTarget/2.0/deserialize.txt");
	}

	@Test
	public void should_filter_non_indy_lambda_expressions() {
		assertSnapshot(filter,
				"snapshots/KotlinLambdaExpressionsNonIndyTarget/2.0/clinit.txt");
		assertSnapshot(filter,
				"snapshots/KotlinLambdaExpressionsNonIndyTarget/2.0/init.txt");
	}

	/**
	 * @see KotlinJvmOverloadsFilterTest#should_filter_generated_constructors()
	 * @see KotlinJvmOverloadsFilterTest#should_filter_generated_functions()
	 */
	@Test
	public void should_filter_JvmOverloads() {
		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/1.4/constructor0.txt");
		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/1.4/constructor1.txt");

		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/1.5/constructor0.txt");
		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/1.5/constructor1.txt");
		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/1.5/function1.txt");

		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/2.2/constructor0.txt");
		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/2.2/constructor1.txt");
		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/2.2/function0.txt");
		assertSnapshot(filter,
				"snapshots/KotlinJvmOverloadsTarget/2.2/function1.txt");
	}

	@Test
	public void testNoLinesForKotlinWithDebug() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION, 0,
				"hashCode", "()I", null, null);
		m.visitInsn(Opcodes.ICONST_0);
		m.visitInsn(Opcodes.IRETURN);

		filter.filter(m, context, output);

		assertMethodIgnored(m);
	}

	@Test
	public void testWithLinesForKotlinWithDebug() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION, 0,
				"hashCode", "()I", null, null);
		m.visitAnnotation("Lother/Annotation;", false);
		m.visitLineNumber(12, new Label());
		m.visitInsn(Opcodes.ICONST_0);
		m.visitInsn(Opcodes.IRETURN);

		filter.filter(m, context, output);

		assertIgnored(m);
	}

	@Test
	public void testNoLinesForKotlinNoDebug() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION, 0,
				"hashCode", "()I", null, null);
		m.visitInsn(Opcodes.ICONST_0);
		m.visitInsn(Opcodes.IRETURN);
		context.sourceFileName = null;

		filter.filter(m, context, output);

		assertIgnored(m);
	}

	@Test
	public void testWithLinesForKotlinNoDebug() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION, 0,
				"hashCode", "()I", null, null);
		m.visitInsn(Opcodes.ICONST_0);
		m.visitInsn(Opcodes.IRETURN);
		m.visitLineNumber(12, new Label());
		context.sourceFileName = null;

		filter.filter(m, context, output);

		assertIgnored(m);
	}

	/**
	 * <pre>
	 * inline fun f() {
	 * }
	 * </pre>
	 */
	@Test
	public void should_filter_instructions_without_line_numbers() {
		context.sourceFileName = "Example.kt";
		assertSnapshot(filter,
				"snapshots/KotlinInlineTargetKt/1.4/inlined.txt");
		assertSnapshot(filter,
				"snapshots/KotlinInlineTargetKt/1.5/inlined.txt");

		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION, 0,
				"f", "()V", null, null);
		m.visitInsn(Opcodes.ICONST_0);
		final Range range1 = new Range(m.instructions.getLast(),
				m.instructions.getLast());
		m.visitVarInsn(Opcodes.ISTORE, 1);
		final Range range2 = new Range(m.instructions.getLast(),
				m.instructions.getLast());
		m.visitLineNumber(1, new Label());
		m.visitInsn(Opcodes.RETURN);

		filter.filter(m, context, output);

		assertIgnored(m, range1, range2);
	}

}
