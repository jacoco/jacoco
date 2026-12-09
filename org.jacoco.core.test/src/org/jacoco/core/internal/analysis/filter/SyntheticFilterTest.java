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
package org.jacoco.core.internal.analysis.filter;

import org.jacoco.core.internal.instr.InstrSupport;
import org.junit.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.MethodNode;

/**
 * Unit tests for {@link SyntheticFilter}.
 */
public class SyntheticFilterTest extends FilterTestBase {

	private final SyntheticFilter filter = new SyntheticFilter();

	@Test
	public void should_not_filter_non_synthetic_methods() {
		assertSnapshot(filter, Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, "inc",
				"()V", "snapshots/SyntheticTarget/access.txt");
	}

	/**
	 * @see BridgeFilterTest#should_filter_bridge_methods()
	 */
	@Test
	public void should_filter_synthetic_bridges() {
		assertSnapshot(filter,
				Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE,
				"get", "()Ljava/lang/Object;",
				"snapshots/SyntheticTarget/bridge.txt");
		assertSnapshot(filter,
				Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE,
				"get", "()Ljava/lang/Object;",
				"snapshots/SyntheticTarget/ecj/bridge.txt");

		assertSnapshot(filter,
				Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE,
				"m", "()Ljava/lang/Object;",
				"snapshots/KotlinBridgeTarget/1.4/bridge.txt");
		assertSnapshot(filter,
				Opcodes.ACC_PUBLIC | Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE,
				"m", "()Ljava/lang/Object;",
				"snapshots/KotlinBridgeTarget/1.5/bridge.txt");
	}

	@Test
	public void should_filter_synthetic_accessors() {
		assertSnapshot(filter, Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
				"inc", "()V", //
				"snapshots/SyntheticTarget/method_accessor.txt");

		assertSnapshot(filter, Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
				"access$100", "()I",
				"snapshots/SyntheticTarget/field_getter.txt");
		assertSnapshot(filter, Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
				"access$1", "()I", //
				"snapshots/SyntheticTarget/ecj/field_getter.txt");

		assertSnapshot(filter, Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
				"access$102", "(I)I",
				"snapshots/SyntheticTarget/field_setter.txt");
		assertSnapshot(filter, Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC,
				"access$2", "(I)V", //
				"snapshots/SyntheticTarget/ecj/field_setter.txt");
	}

	@Test
	public void should_not_filter_lambda_bodies() {
		assertSnapshot(filter,
				Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC
						| Opcodes.ACC_SYNTHETIC,
				"lambda$main$0", "()V",
				"snapshots/LambdaExpressionsTarget/body.txt");
	}

	@Test
	public void should_filter_synthetic_method_with_prefix_anonfun_in_non_Scala_classes() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION,
				Opcodes.ACC_SYNTHETIC, "$anonfun$main$1", "()V", null, null);
		m.visitInsn(Opcodes.RETURN);

		filter.filter(m, context, output);
		assertMethodIgnored(m);
	}

	@Test
	public void should_not_filter_synthetic_method_with_prefix_anonfun_in_Scala_classes() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION,
				Opcodes.ACC_SYNTHETIC, "$anonfun$main$1", "()V", null, null);
		m.visitInsn(Opcodes.RETURN);

		context.classAttributes.add("ScalaSig");
		filter.filter(m, context, output);
		assertIgnored(m);
	}

	@Test
	public void should_not_filter_synthetic_method_with_prefix_anonfun_in_Scala_inner_classes() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION,
				Opcodes.ACC_SYNTHETIC, "$anonfun$main$1", "()V", null, null);
		m.visitInsn(Opcodes.RETURN);

		context.classAttributes.add("Scala");
		filter.filter(m, context, output);
		assertIgnored(m);
	}

	@Test
	public void should_filter_synthetic_method_with_suffix_default_in_non_kotlin_classes() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION,
				Opcodes.ACC_SYNTHETIC | Opcodes.ACC_BRIDGE, "example$default",
				"(LTarget;Ljava/lang/String;Ijava/lang/Object;)V", null, null);
		m.visitInsn(Opcodes.NOP);

		filter.filter(m, context, output);

		assertMethodIgnored(m);
	}

}
