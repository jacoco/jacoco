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
package org.jacoco.core;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.jacoco.core.internal.ContentTypeDetector;
import org.jacoco.core.internal.InputStreams;
import org.jacoco.core.test.TextBlock;

public final class ClassBytes {

	public final byte[] bytes;
	public final String location;

	private ClassBytes(final byte[] bytes, final String location) {
		this.bytes = bytes;
		this.location = location;
	}

	public static void printSize(final String fromPath) throws IOException {
		final List<ClassBytes> classBytesList = collect(fromPath);
		long totalBytes = 0;
		for (ClassBytes classBytes : classBytesList) {
			totalBytes += classBytes.bytes.length;
		}
		System.out.printf(TextBlock.lines(//
				"Classes: %,d", //
				"Bytes: %,d"), //
				classBytesList.size(), totalBytes);
	}

	public static List<ClassBytes> collect(final String fromPath)
			throws IOException {
		final ArrayList<ClassBytes> classBytesList = new ArrayList<ClassBytes>();
		collect(new File(fromPath), classBytesList);
		return classBytesList;
	}

	private static void collect(final File file,
			final List<ClassBytes> classBytesList) throws IOException {
		if (file.isDirectory()) {
			for (final File child : file.listFiles()) {
				collect(child, classBytesList);
			}
		} else {
			final InputStream inputStream = new FileInputStream(file);
			collect(file.getPath(), inputStream, classBytesList);
			inputStream.close();
		}
	}

	private static void collect(final String location,
			final InputStream inputStream,
			final List<ClassBytes> classBytesList) throws IOException {
		final BufferedInputStream bufferedInputStream = new BufferedInputStream(
				inputStream);
		bufferedInputStream.mark(4);
		final int header = bufferedInputStream.read() << 24
				| bufferedInputStream.read() << 16
				| bufferedInputStream.read() << 8 | bufferedInputStream.read();
		switch (header) {
		case ContentTypeDetector.CLASSFILE:
			bufferedInputStream.reset();
			final ClassBytes classBytes = new ClassBytes(
					InputStreams.readFully(bufferedInputStream), location);
			classBytesList.add(classBytes);
			break;
		case ContentTypeDetector.ZIPFILE:
			bufferedInputStream.reset();
			collect(location, new ZipInputStream(bufferedInputStream), "",
					classBytesList);
			break;
		case /* JMOD */ 0x4A4D0100:
			collect(location, new ZipInputStream(bufferedInputStream),
					"classes/", classBytesList);
			break;
		}
	}

	private static void collect(final String location,
			final ZipInputStream zipInputStream, final String include,
			final List<ClassBytes> classBytesList) throws IOException {
		ZipEntry zipEntry;
		while ((zipEntry = zipInputStream.getNextEntry()) != null) {
			if (!zipEntry.getName().startsWith(include)) {
				continue;
			}
			collect(location + "@" + zipEntry.getName(), zipInputStream,
					classBytesList);
		}
	}

}
