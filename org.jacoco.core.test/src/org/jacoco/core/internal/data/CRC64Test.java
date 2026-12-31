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
package org.jacoco.core.internal.data;

import static org.junit.Assert.assertEquals;

import java.io.UnsupportedEncodingException;
import java.util.Random;

import org.jacoco.core.data.ExecutionDataWriter;
import org.junit.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

/**
 * Unit tests for {@link CRC64}.
 */
public class CRC64Test {

	private static final long[] REFERENCE_TABLE = new long[0x100];

	static {
		for (int i = 0; i < 0x100; i++) {
			long v = i;
			for (int j = 0; j < 8; j++) {
				v = (v & 1) == 1 ? (v >>> 1) ^ 0xd800000000000000L : v >>> 1;
			}
			REFERENCE_TABLE[i] = v;
		}
	}

	@Test
	public void except_java_9_checksums_should_be_different_for_different_bytecode_versions() {
		assertEquals(0x589E9080A572741EL,
				CRC64.classId(createClass(Opcodes.V10)));

		// should remove workaround for Java 9
		// during change of exec file version
		assertEquals(0x1007, ExecutionDataWriter.FORMAT_VERSION);

		assertEquals(0xB5284860A572741CL,
				CRC64.classId(createClass(Opcodes.V9)));

		assertEquals(0xB5284860A572741CL,
				CRC64.classId(createClass(Opcodes.V1_8)));

		assertEquals(0x45284D30A572741AL,
				CRC64.classId(createClass(Opcodes.V1_7)));
	}

	private static byte[] createClass(final int version) {
		final ClassWriter cw = new ClassWriter(0);
		cw.visit(version, 0, "Foo", null, "java/lang/Object", null);
		cw.visitEnd();
		cw.toByteArray();
		return cw.toByteArray();
	}

	@Test
	public void test0() {
		final long sum = CRC64.classId(new byte[0]);
		assertEquals(0L, sum);
	}

	/**
	 * Example taken from http://swissknife.sourceforge.net/docs/CRC64.html
	 *
	 * @throws UnsupportedEncodingException
	 */
	@Test
	public void test1() throws UnsupportedEncodingException {
		final long sum = CRC64.classId("IHATEMATH".getBytes("ASCII"));
		assertEquals(0xE3DCADD69B01ADD1L, sum);
	}

	/**
	 * Example generated with http://fsumfe.sourceforge.net/
	 *
	 * @throws UnsupportedEncodingException
	 */
	@Test
	public void test2() {
		final long sum = CRC64.classId(
				new byte[] { (byte) 0xff, (byte) 0xff, (byte) 0xff, (byte) 0xff,
						(byte) 0xff, (byte) 0xff, (byte) 0xff, (byte) 0xff });
		assertEquals(0x5300000000000000L, sum);
	}

	/**
	 * Example generated with http://fsumfe.sourceforge.net/
	 *
	 * @throws UnsupportedEncodingException
	 */
	@Test
	public void test3() throws UnsupportedEncodingException {
		final long sum = CRC64
				.classId("JACOCO_JACOCO_JACOCO_JACOCO".getBytes("ASCII"));
		assertEquals(0xD8016B38AAD48308L, sum);
	}

	@Test
	public void should_match_bytewise_reference_for_all_lengths() {
		final Random random = new Random(42);
		for (int length = 0; length <= 100; length++) {
			final byte[] bytes = new byte[length];
			random.nextBytes(bytes);
			assertEquals("length " + length, referenceClassId(bytes),
					CRC64.classId(bytes));
		}
	}

	@Test
	public void should_match_bytewise_reference_for_large_input() {
		final byte[] bytes = new byte[100003];
		new Random(42).nextBytes(bytes);
		assertEquals(referenceClassId(bytes), CRC64.classId(bytes));
	}

	@Test
	public void should_match_bytewise_reference_for_java_9_class_files() {
		final Random random = new Random(42);
		for (int length = 8; length <= 100; length++) {
			final byte[] bytes = new byte[length];
			random.nextBytes(bytes);
			bytes[6] = 0x00;
			bytes[7] = (byte) Opcodes.V9;
			assertEquals("length " + length, referenceClassId(bytes),
					CRC64.classId(bytes));
		}
	}

	/**
	 * Straightforward byte-at-a-time implementation, including the Java 9
	 * workaround of {@link CRC64#classId(byte[])}.
	 */
	private static long referenceClassId(final byte[] bytes) {
		long sum = 0;
		for (int i = 0; i < bytes.length; i++) {
			byte b = bytes[i];
			if (i == 7 && bytes[6] == 0x00 && b == Opcodes.V9) {
				b = (byte) Opcodes.V1_8;
			}
			sum = (sum >>> 8) ^ REFERENCE_TABLE[((int) sum ^ b) & 0xff];
		}
		return sum;
	}

}
