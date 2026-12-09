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
 * Unit tests for {@link BridgeFilter}.
 */
public class BridgeFilterTest extends FilterTestBase {

	private final BridgeFilter filter = new BridgeFilter();

	/**
	 * @see SyntheticFilterTest#should_filter_synthetic_bridges()
	 */
	@Test
	public void should_filter_bridge_methods() {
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
	public void should_not_filter_non_bridge_methods() {
		final MethodNode m = new MethodNode(InstrSupport.ASM_API_VERSION, 0,
				"m", "()Ljava/lang/Object;", null, null);
		m.visitInsn(Opcodes.NOP);

		filter.filter(m, context, output);

		assertIgnored(m);
	}

}
