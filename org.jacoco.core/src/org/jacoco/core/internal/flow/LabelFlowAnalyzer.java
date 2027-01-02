/*******************************************************************************
 * Copyright (c) 2009, 2026 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Marc R. Hoffmann - initial API and implementation
 *
 *******************************************************************************/
package org.jacoco.core.internal.flow;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.jacoco.core.internal.instr.InstrSupport;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LocalVariableAnnotationNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TryCatchBlockNode;

/**
 * Method visitor to collect flow related information about the {@link Label}s
 * within a class. It calculates the properties "multitarget" and "successor"
 * that can afterwards be obtained via {@link LabelInfo}.
 */
public final class LabelFlowAnalyzer extends MethodVisitor {

	/**
	 * Marks all labels of the method with control flow information.
	 *
	 * @param method
	 *            Method to mark labels
	 */
	public static void markLabels(final MethodNode method) {
		mergeLabelsAtSameInstruction(method);
		// We do not use the accept() method as ASM resets labels after every
		// call to accept()
		final MethodVisitor lfa = new LabelFlowAnalyzer();
		for (int i = method.tryCatchBlocks.size(); --i >= 0;) {
			method.tryCatchBlocks.get(i).accept(lfa);
		}
		method.instructions.accept(lfa);
	}

	/**
	 * Merges labels that point to the same instruction. Such labels can be
	 * produced by JSR inlining or by compilers.
	 */
	private static void mergeLabelsAtSameInstruction(final MethodNode method) {
		final Map<LabelNode, LabelNode> merged = new IdentityHashMap<LabelNode, LabelNode>();
		LabelNode first = null;
		for (AbstractInsnNode i = method.instructions
				.getFirst(); i != null; i = i.getNext()) {
			switch (i.getType()) {
			case AbstractInsnNode.LABEL:
				final LabelNode label = (LabelNode) i;
				if (first == null) {
					first = label;
				} else {
					merged.put(label, first);
				}
				break;
			case AbstractInsnNode.FRAME:
			case AbstractInsnNode.LINE:
				break;
			default:
				first = null;
				break;
			}
		}
		if (merged.isEmpty()) {
			return;
		}
		for (Iterator<AbstractInsnNode> it = method.instructions.iterator(); it
				.hasNext();) {
			final AbstractInsnNode i = it.next();
			switch (i.getType()) {
			case AbstractInsnNode.LABEL:
				if (merged.containsKey(i)) {
					it.remove();
				}
				break;
			case AbstractInsnNode.LINE:
				final LineNumberNode line = (LineNumberNode) i;
				line.start = map(merged, line.start);
				break;
			case AbstractInsnNode.JUMP_INSN:
				((JumpInsnNode) i).label = map(merged,
						((JumpInsnNode) i).label);
				break;
			case AbstractInsnNode.TABLESWITCH_INSN:
				final TableSwitchInsnNode tableSwitch = (TableSwitchInsnNode) i;
				tableSwitch.dflt = map(merged, tableSwitch.dflt);
				tableSwitch.labels = map(merged, tableSwitch.labels);
				break;
			case AbstractInsnNode.LOOKUPSWITCH_INSN:
				final LookupSwitchInsnNode lookupSwitch = (LookupSwitchInsnNode) i;
				lookupSwitch.dflt = map(merged, lookupSwitch.dflt);
				lookupSwitch.labels = map(merged, lookupSwitch.labels);
				break;
			default:
				break;
			}
		}
		if (method.tryCatchBlocks != null) {
			for (final TryCatchBlockNode t : method.tryCatchBlocks) {
				t.start = map(merged, t.start);
				t.end = map(merged, t.end);
				t.handler = map(merged, t.handler);
			}
		}
		if (method.localVariables != null) {
			for (final LocalVariableNode v : method.localVariables) {
				v.start = map(merged, v.start);
				v.end = map(merged, v.end);
			}
		}
		if (method.visibleLocalVariableAnnotations != null) {
			for (final LocalVariableAnnotationNode a : method.visibleLocalVariableAnnotations) {
				a.start = map(merged, a.start);
				a.end = map(merged, a.end);
			}
		}
		if (method.invisibleLocalVariableAnnotations != null) {
			for (final LocalVariableAnnotationNode a : method.invisibleLocalVariableAnnotations) {
				a.start = map(merged, a.start);
				a.end = map(merged, a.end);
			}
		}
	}

	private static LabelNode map(final Map<LabelNode, LabelNode> merged,
			final LabelNode label) {
		final LabelNode result = merged.get(label);
		return result != null ? result : label;
	}

	private static List<LabelNode> map(final Map<LabelNode, LabelNode> merged,
			final List<LabelNode> labels) {
		for (int i = 0; i < labels.size(); i++) {
			labels.set(i, map(merged, labels.get(i)));
		}
		return labels;
	}

	/**
	 * <code>true</code> if the current instruction is a potential successor of
	 * the previous instruction. Accessible for testing.
	 */
	boolean successor = false;

	/**
	 * <code>true</code> for the very first instruction only. Accessible for
	 * testing.
	 */
	boolean first = true;

	/**
	 * Label instance of the last line start.
	 */
	Label lineStart = null;

	/**
	 * Create new instance.
	 */
	public LabelFlowAnalyzer() {
		super(InstrSupport.ASM_API_VERSION);
	}

	@Override
	public void visitTryCatchBlock(final Label start, final Label end,
			final Label handler, final String type) {
		// Enforce probe at the beginning of the block. Assuming the start of
		// the block already is successor of some other code, adding a target
		// makes the start a multitarget. However, if the start of the block
		// also is the start of the method, no probe will be added.
		LabelInfo.setTarget(start);

		// Mark exception handler as possible target of the block
		LabelInfo.setTarget(handler);
	}

	@Override
	public void visitJumpInsn(final int opcode, final Label label) {
		LabelInfo.setTarget(label);
		if (opcode == Opcodes.JSR) {
			throw new AssertionError("Subroutines not supported.");
		}
		successor = opcode != Opcodes.GOTO;
		first = false;
	}

	@Override
	public void visitLabel(final Label label) {
		if (first) {
			LabelInfo.setTarget(label);
		}
		if (successor) {
			LabelInfo.setSuccessor(label);
		}
	}

	@Override
	public void visitLineNumber(final int line, final Label start) {
		lineStart = start;
	}

	@Override
	public void visitTableSwitchInsn(final int min, final int max,
			final Label dflt, final Label... labels) {
		visitSwitchInsn(dflt, labels);
	}

	@Override
	public void visitLookupSwitchInsn(final Label dflt, final int[] keys,
			final Label[] labels) {
		visitSwitchInsn(dflt, labels);
	}

	private void visitSwitchInsn(final Label dflt, final Label[] labels) {
		LabelInfo.resetDone(dflt);
		LabelInfo.resetDone(labels);
		setTargetIfNotDone(dflt);
		for (final Label l : labels) {
			setTargetIfNotDone(l);
		}
		successor = false;
		first = false;
	}

	private static void setTargetIfNotDone(final Label label) {
		if (!LabelInfo.isDone(label)) {
			LabelInfo.setTarget(label);
			LabelInfo.setDone(label);
		}
	}

	@Override
	public void visitInsn(final int opcode) {
		switch (opcode) {
		case Opcodes.IRETURN:
		case Opcodes.LRETURN:
		case Opcodes.FRETURN:
		case Opcodes.DRETURN:
		case Opcodes.ARETURN:
		case Opcodes.RETURN:
		case Opcodes.ATHROW:
			successor = false;
			break;
		default:
			successor = true;
			break;
		}
		first = false;
	}

	@Override
	public void visitIntInsn(final int opcode, final int operand) {
		successor = true;
		first = false;
	}

	@Override
	public void visitVarInsn(final int opcode, final int var) {
		if (Opcodes.RET == opcode) {
			throw new AssertionError("Subroutines not supported.");
		}
		successor = true;
		first = false;
	}

	@Override
	public void visitTypeInsn(final int opcode, final String type) {
		successor = true;
		first = false;
	}

	@Override
	public void visitFieldInsn(final int opcode, final String owner,
			final String name, final String desc) {
		successor = true;
		first = false;
	}

	@Override
	public void visitMethodInsn(final int opcode, final String owner,
			final String name, final String desc, final boolean itf) {
		successor = true;
		first = false;
		markMethodInvocationLine();
	}

	@Override
	public void visitInvokeDynamicInsn(final String name, final String desc,
			final Handle bsm, final Object... bsmArgs) {
		successor = true;
		first = false;
		markMethodInvocationLine();
	}

	private void markMethodInvocationLine() {
		if (lineStart != null) {
			LabelInfo.setMethodInvocationLine(lineStart);
		}
	}

	@Override
	public void visitLdcInsn(final Object cst) {
		successor = true;
		first = false;
	}

	@Override
	public void visitIincInsn(final int var, final int increment) {
		successor = true;
		first = false;
	}

	@Override
	public void visitMultiANewArrayInsn(final String desc, final int dims) {
		successor = true;
		first = false;
	}

}
