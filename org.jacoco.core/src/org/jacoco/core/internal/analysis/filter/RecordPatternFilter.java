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

import java.util.ArrayList;
import java.util.List;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TryCatchBlockNode;

/**
 * Filters code that is generated for record patterns.
 */
final class RecordPatternFilter implements IFilter {

	public void filter(final MethodNode methodNode,
			final IFilterContext context, final IFilterOutput output) {
		final Matcher matcher = new Matcher();
		final List<TryCatchBlockNode> recordPatterns = new ArrayList<TryCatchBlockNode>();
		for (final TryCatchBlockNode t : methodNode.tryCatchBlocks) {
			if ("java/lang/Throwable".equals(t.type)
					&& matcher.match(t.handler, output)) {
				recordPatterns.add(t);
			}
		}
		for (final TryCatchBlockNode t : recordPatterns) {
			matcher.matchPrimitiveComponent(t, output);
		}
	}

	private static class Matcher extends AbstractMatcher {
		void matchPrimitiveComponent(final TryCatchBlockNode t,
				final IFilterOutput output) {
			cursor = skipNonOpcodes(t.end);
			int count = 0;
			while (cursor != null && count < 4
					&& isLoadOrStore(cursor.getOpcode())) {
				cursor = skipNonOpcodes(cursor.getNext());
				count++;
			}
			if (cursor == null || cursor.getOpcode() != Opcodes.ICONST_1) {
				return;
			}
			final AbstractInsnNode start = cursor;
			cursor = skipNonOpcodes(cursor.getNext());
			if (cursor != null && cursor.getOpcode() == Opcodes.IFEQ) {
				output.ignore(start, cursor);
			}
		}

		private static boolean isLoadOrStore(final int opcode) {
			return (opcode >= Opcodes.ILOAD && opcode <= Opcodes.ALOAD)
					|| (opcode >= Opcodes.ISTORE && opcode <= Opcodes.ASTORE);
		}

		boolean match(final AbstractInsnNode start,
				final IFilterOutput output) {
			cursor = start;
			nextIsVar(Opcodes.ASTORE, "cause");
			nextIsType(org.objectweb.asm.Opcodes.NEW,
					"java/lang/MatchException");
			nextIs(Opcodes.DUP);
			nextIsVar(Opcodes.ALOAD, "cause");
			nextIsInvoke(Opcodes.INVOKEVIRTUAL, "java/lang/Throwable",
					"toString", "()Ljava/lang/String;");
			nextIsVar(Opcodes.ALOAD, "cause");
			nextIsInvoke(Opcodes.INVOKESPECIAL, "java/lang/MatchException",
					"<init>", "(Ljava/lang/String;Ljava/lang/Throwable;)V");
			nextIs(Opcodes.ATHROW);
			if (cursor == null) {
				return false;
			}
			output.ignore(start, cursor);
			return true;
		}
	}

}
