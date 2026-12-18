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
package org.jacoco.report;

import java.io.OutputStream;

import org.openjdk.jmh.infra.Blackhole;

public final class BlackholeOutputStream extends OutputStream {

	private final Blackhole blackhole;

	public BlackholeOutputStream(final Blackhole blackhole) {
		this.blackhole = blackhole;
	}

	public void write(final int b) {
		throw new IllegalStateException();
	}

	@Override
	public void write(final byte[] b, final int off, final int len) {
		blackhole.consume(b);
		blackhole.consume(off);
		blackhole.consume(len);
	}

}
