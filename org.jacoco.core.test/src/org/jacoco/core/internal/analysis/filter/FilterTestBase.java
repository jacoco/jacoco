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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jacoco.core.test.snapshot.MethodSnapshot;
import org.jacoco.core.test.snapshot.MethodSnapshotCommentsHandler;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Base class for tests of {@link IFilter} implementations.
 */
public abstract class FilterTestBase {

	protected final FilterContextMock context = new FilterContextMock();

	private final List<Range> ignoredRanges = new ArrayList<Range>();

	private final HashMap<AbstractInsnNode, Iterable<Collection<Replacements.InstructionBranch>>> actualReplacements = new HashMap<AbstractInsnNode, Iterable<Collection<Replacements.InstructionBranch>>>();

	protected final IFilterOutput output = new IFilterOutput() {
		public void ignore(final AbstractInsnNode fromInclusive,
				final AbstractInsnNode toInclusive) {
			final Range range = new Range();
			range.fromInclusive = fromInclusive;
			range.toInclusive = toInclusive;
			ignoredRanges.add(range);
		}

		public void merge(final AbstractInsnNode i1,
				final AbstractInsnNode i2) {
			fail();
		}

		public void replaceBranches(AbstractInsnNode source,
				Replacements replacements) {
			actualReplacements.put(source, replacements.values());
		}
	};

	final void assertSnapshot(final IFilter filter, final String snapshotPath) {
		assertSnapshot(filter, /* method name */ null,
				/* method descriptor */ null, snapshotPath);
	}

	/**
	 * @deprecated use
	 *             {@link #assertSnapshot(IFilter, int, String, String, String)}
	 *             instead
	 */
	@Deprecated
	final void assertSnapshot(final IFilter filter, final String methodName,
			final String methodDescriptor, final String snapshotPath) {
		assertSnapshot(filter, 0, methodName, methodDescriptor, snapshotPath);
	}

	final void assertSnapshot(final IFilter filter, final int methodAccess,
			final String methodName, final String methodDescriptor,
			final String snapshotPath) {
		final FileReader reader;
		try {
			reader = new FileReader(snapshotPath);
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}
		assertSnapshot(filter, context, methodAccess, methodName,
				methodDescriptor, reader);
		try {
			reader.close();
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * @deprecated use
	 *             {@link #assertSnapshot(IFilter, IFilterContext, int, String, String, Reader)}
	 *             instead
	 */
	@Deprecated
	static void assertSnapshot(final IFilter filter,
			final IFilterContext context, final String methodName,
			final String methodDescriptor, final Reader snapshot) {
		assertSnapshot(filter, context, 0, methodName, methodDescriptor,
				snapshot);
	}

	static void assertSnapshot(final IFilter filter,
			final IFilterContext context, final int methodAccess,
			final String methodName, final String methodDescriptor,
			final Reader snapshot) {
		final TreeMap<String, Range> rangesByName = new TreeMap<String, Range>();
		final HashMap<String, ArrayList<Replacement>> replacementsByName = new HashMap<String, ArrayList<Replacement>>();
		final HashMap<String, AbstractInsnNode> replacedInstructionsByName = new HashMap<String, AbstractInsnNode>();
		final MethodSnapshotCommentsHandler commentsHandler = new MethodSnapshotCommentsHandler() {
			final Pattern pattern = Pattern
					.compile("// previous instruction (?:" //
							+ "starts ignore range (.++)|" //
							+ "ends ignore range (.++)|" //
							+ "replaced by (.++)|" //
							+ "branch ([0-9]++) creates branch ([0-9]++) for (.++)" //
							+ ")");

			public void onComment(final String comment,
					final AbstractInsnNode precedingInstruction) {
				if (precedingInstruction == null
						|| comment.startsWith("// note:")) {
					return;
				}
				final Matcher matcher = pattern.matcher(comment);
				if (!matcher.matches()) {
					throw new IllegalStateException(
							"Invalid syntax: " + comment);
				}
				final String group1 = matcher.group(1);
				final String group2 = matcher.group(2);
				final String group3 = matcher.group(3);
				if (group1 != null) {
					final Range range = new Range();
					if (rangesByName.containsKey(group1)) {
						throw new IllegalStateException(
								"Duplicate start for range " + group1);
					}
					rangesByName.put(group1, range);
					range.fromInclusive = precedingInstruction;
				} else if (group2 != null) {
					final Range range = rangesByName.get(group2);
					if (range == null) {
						throw new IllegalStateException(
								"Missing start for range " + group2);
					} else if (range.toInclusive != null) {
						throw new IllegalStateException(
								"Duplicate end for range " + group2);
					}
					range.toInclusive = precedingInstruction;
				} else if (group3 != null) {
					replacedInstructionsByName.put(group3,
							precedingInstruction);
				} else {
					final int instructionBranch = Integer
							.parseInt(matcher.group(4));
					final int newBranch = Integer.parseInt(matcher.group(5));
					final String name = matcher.group(6);
					ArrayList<Replacement> r = replacementsByName.get(name);
					if (r == null) {
						r = new ArrayList<Replacement>();
						replacementsByName.put(name, r);
					}
					r.add(new Replacement(newBranch, precedingInstruction,
							instructionBranch));
				}
			}
		};
		final MethodNode methodNode;
		try {
			methodNode = MethodSnapshot.parse(snapshot, commentsHandler);
		} catch (final IOException e) {
			throw new RuntimeException(e);
		}
		methodNode.access = methodAccess;
		methodNode.name = methodName;
		methodNode.desc = methodDescriptor;
		for (final Map.Entry<String, Range> e : rangesByName.entrySet()) {
			if (e.getValue().toInclusive == null) {
				throw new IllegalStateException(
						"Missing end for range " + e.getKey());
			}
		}
		final HashMap<AbstractInsnNode, List<Replacement>> replacements = new HashMap<AbstractInsnNode, List<Replacement>>();
		for (Map.Entry<String, AbstractInsnNode> e : replacedInstructionsByName
				.entrySet()) {
			final ArrayList<Replacement> value = replacementsByName
					.get(e.getKey());
			if (value == null) {
				throw new IllegalStateException(
						"Missing branches for replacement " + e.getKey());
			}
			replacements.put(e.getValue(), value);
		}
		final FilterTestBase output = new FilterTestBase() {
		};
		filter.filter(methodNode, context, output.output);
		output.assertIgnored(methodNode,
				rangesByName.values().toArray(new Range[0]));
		output.assertReplacedBranches(methodNode, replacements);
	}

	final void assertIgnored(final MethodNode methodNode,
			final Range... expected) {
		assertEquals("ignored ranges",
				rangesToString(methodNode, Arrays.asList(expected)),
				rangesToString(methodNode, ignoredRanges));
	}

	private static String rangesToString(final MethodNode m,
			final List<Range> ranges) {
		final StringBuilder stringBuilder = new StringBuilder();
		for (int i = 0; i < ranges.size(); i++) {
			final Range range = ranges.get(i);
			stringBuilder.append("range ").append(i)
					.append(" from instruction ")
					.append(m.instructions.indexOf(range.fromInclusive))
					.append(" to ")
					.append(m.instructions.indexOf(range.toInclusive))
					.append("\n");
		}
		return stringBuilder.toString();
	}

	final void assertMethodIgnored(final MethodNode m) {
		assertIgnored(m,
				new Range(m.instructions.getFirst(), m.instructions.getLast()));
	}

	final void assertNoReplacedBranches() {
		assertTrue(actualReplacements.isEmpty());
	}

	final void assertReplacedBranches(final MethodNode methodNode,
			final AbstractInsnNode source,
			final List<Replacement> expectedReplacements) {
		assertReplacedBranches(methodNode,
				Collections.singletonMap(source, expectedReplacements));
	}

	final void assertReplacedBranches(final MethodNode methodNode,
			final Map<AbstractInsnNode, List<Replacement>> expectedReplacements) {
		assertEquals(expectedReplacements.size(), actualReplacements.size());
		for (final Map.Entry<AbstractInsnNode, List<Replacement>> entry : expectedReplacements
				.entrySet()) {
			final AbstractInsnNode node = entry.getKey();
			final List<Replacement> replacements = entry.getValue();
			assertReplacements(methodNode, node, replacements);
		}
	}

	private void assertReplacements(final MethodNode methodNode,
			final AbstractInsnNode source,
			final List<Replacement> expectedReplacements) {
		final ArrayList<String> expectedStrings = new ArrayList<String>();
		for (final Replacement replacement : expectedReplacements) {
			expectedStrings.add("\n" + replacement.newBranch + " if branch "
					+ replacement.branch + " of instruction "
					+ methodNode.instructions.indexOf(replacement.instruction));
		}
		Collections.sort(expectedStrings);

		final ArrayList<String> actualStrings = new ArrayList<String>();
		int newBranch = 0;
		for (final Collection<Replacements.InstructionBranch> pairs : actualReplacements
				.get(source)) {
			for (Replacements.InstructionBranch pair : pairs) {
				actualStrings.add("\n" + newBranch + " if branch " + pair.branch
						+ " of instruction "
						+ methodNode.instructions.indexOf(pair.instruction));
			}
			newBranch++;
		}
		Collections.sort(actualStrings);

		assertEquals("replacements", expectedStrings.toString(),
				actualStrings.toString());
	}

	static class Replacement {
		final int newBranch;
		final AbstractInsnNode instruction;
		final int branch;

		Replacement(final int newBranch, final AbstractInsnNode instruction,
				final int branch) {
			this.newBranch = newBranch;
			this.instruction = instruction;
			this.branch = branch;
		}
	}

	static class Range {
		AbstractInsnNode fromInclusive;
		AbstractInsnNode toInclusive;

		Range() {
		}

		Range(AbstractInsnNode fromInclusive, AbstractInsnNode toInclusive) {
			this.fromInclusive = fromInclusive;
			this.toInclusive = toInclusive;
		}

		@Override
		public boolean equals(Object obj) {
			if (obj.getClass() == Range.class) {
				final Range other = (Range) obj;
				return this.fromInclusive.equals(other.fromInclusive)
						&& this.toInclusive.equals(other.toInclusive);
			}
			return false;
		}
	}

}
