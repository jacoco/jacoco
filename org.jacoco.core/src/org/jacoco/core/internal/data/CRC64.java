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

import org.objectweb.asm.Opcodes;

/**
 * CRC64 checksum calculator based on the polynom specified in ISO 3309. The
 * implementation is based on the following publications:
 *
 * <ul>
 * <li>http://en.wikipedia.org/wiki/Cyclic_redundancy_check</li>
 * <li>http://www.geocities.com/SiliconValley/Pines/8659/crc.htm</li>
 * </ul>
 */
public final class CRC64 {

	private static final long POLY64REV = 0xd800000000000000L;

	/**
	 * Lookup tables for "slicing-by-8": {@code T0} is the classic byte-wise
	 * table, {@code Tk} advances a byte through k further zero bytes, so eight
	 * input bytes can be folded in per step. They are separate constants rather
	 * than a two-dimensional array so that the JIT compiler knows their length
	 * and can drop the array bounds checks.
	 */
	private static final long[] T0 = new long[0x100];
	private static final long[] T1 = new long[0x100];
	private static final long[] T2 = new long[0x100];
	private static final long[] T3 = new long[0x100];
	private static final long[] T4 = new long[0x100];
	private static final long[] T5 = new long[0x100];
	private static final long[] T6 = new long[0x100];
	private static final long[] T7 = new long[0x100];

	static {
		for (int i = 0; i < 0x100; i++) {
			long v = i;
			for (int j = 0; j < 8; j++) {
				if ((v & 1) == 1) {
					v = (v >>> 1) ^ POLY64REV;
				} else {
					v = (v >>> 1);
				}
			}
			T0[i] = v;
		}
		next(T0, T1);
		next(T1, T2);
		next(T2, T3);
		next(T3, T4);
		next(T4, T5);
		next(T5, T6);
		next(T6, T7);
	}

	private static void next(final long[] previous, final long[] table) {
		for (int i = 0; i < 0x100; i++) {
			final long v = previous[i];
			table[i] = (v >>> 8) ^ T0[(int) v & 0xff];
		}
	}

	/**
	 * Updates given checksum by given byte.
	 *
	 * @param sum
	 *            initial checksum value
	 * @param b
	 *            byte to update the checksum with
	 * @return updated checksum value
	 */
	private static long update(final long sum, final byte b) {
		final int lookupidx = ((int) sum ^ b) & 0xff;
		return (sum >>> 8) ^ T0[lookupidx];
	}

	/**
	 * Updates given checksum by bytes from given array.
	 *
	 * @param sum
	 *            initial checksum value
	 * @param bytes
	 *            byte array to update the checksum with
	 * @param fromIndexInclusive
	 *            start index in array, inclusive
	 * @param toIndexExclusive
	 *            end index in array, exclusive
	 * @return updated checksum value
	 */
	private static long update(long sum, final byte[] bytes,
			final int fromIndexInclusive, final int toIndexExclusive) {
		int i = fromIndexInclusive;
		for (; i <= toIndexExclusive - 8; i += 8) {
			final long x = sum ^ ((bytes[i] & 0xffL)
					| (bytes[i + 1] & 0xffL) << 8 | (bytes[i + 2] & 0xffL) << 16
					| (bytes[i + 3] & 0xffL) << 24
					| (bytes[i + 4] & 0xffL) << 32
					| (bytes[i + 5] & 0xffL) << 40
					| (bytes[i + 6] & 0xffL) << 48
					| (bytes[i + 7] & 0xffL) << 56);
			sum = T7[(int) x & 0xff] ^ T6[(int) (x >>> 8) & 0xff]
					^ T5[(int) (x >>> 16) & 0xff] ^ T4[(int) (x >>> 24) & 0xff]
					^ T3[(int) (x >>> 32) & 0xff] ^ T2[(int) (x >>> 40) & 0xff]
					^ T1[(int) (x >>> 48) & 0xff] ^ T0[(int) (x >>> 56)];
		}
		for (; i < toIndexExclusive; i++) {
			sum = update(sum, bytes[i]);
		}
		return sum;
	}

	/**
	 * Calculates class identifier for the given class bytes.
	 *
	 * @param bytes
	 *            class bytes
	 * @return class identifier
	 */
	public static long classId(final byte[] bytes) {
		if (bytes.length > 7 && bytes[6] == 0x00 && bytes[7] == Opcodes.V9) {
			// To support early versions of Java 9 we did a trick - change of
			// Java 9 class files version on Java 8. Unfortunately this also
			// affected class identifiers.
			long sum = update(0, bytes, 0, 7);
			sum = update(sum, (byte) Opcodes.V1_8);
			return update(sum, bytes, 8, bytes.length);
		}
		return update(0, bytes, 0, bytes.length);
	}

	private CRC64() {
	}

}
