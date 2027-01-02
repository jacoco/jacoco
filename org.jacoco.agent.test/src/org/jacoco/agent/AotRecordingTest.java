/*******************************************************************************
 * Copyright (c) 2009, 2026 Mountainminds GmbH & Co. KG and Contributors
 * This program and the accompanying materials are made available under
 * the terms of the Eclipse Public License 2.0 which is available at
 * https://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *    Varun Niraj Agarwal - initial API and implementation
 *
 *******************************************************************************/
package org.jacoco.agent;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;

import org.junit.Assume;
import org.junit.Test;

/**
 * Test that the agent does not cause classes to be skipped during AOT
 * recording.
 */
public class AotRecordingTest {

	@Test
	public void should_not_skip_classes_during_aot_recording()
			throws Exception {
		Assume.assumeTrue(isAotRecordingSupported());

		final File agent = File.createTempFile("jacocoagent", ".jar");
		AgentJar.extractTo(agent);
		final File configuration = File.createTempFile("jacoco-aot",
				".aotconf");
		final File exec = File.createTempFile("jacoco-aot", ".exec");
		final File target = createJar(AotRecordingTarget.class);

		final Process process = new ProcessBuilder(
				javaExecutable().getAbsolutePath(), "-XX:AOTMode=record",
				"-XX:AOTConfiguration=" + configuration.getAbsolutePath(),
				"-Xlog:aot=warning",
				"-javaagent:" + agent.getAbsolutePath() + "=destfile="
						+ exec.getAbsolutePath(),
				"-cp", target.getAbsolutePath(),
				AotRecordingTarget.class.getName()).redirectErrorStream(true)
				.start();
		final String output = read(process.getInputStream());
		assertEquals(output, 0, process.waitFor());
		assertFalse(output, output.contains("From ClassFileLoadHook"));

		agent.delete();
		configuration.delete();
		exec.delete();
		target.delete();
	}

	private static boolean isAotRecordingSupported() {
		try {
			return Integer.parseInt(
					System.getProperty("java.specification.version")) >= 25;
		} catch (final NumberFormatException e) {
			return false;
		}
	}

	private static File javaExecutable() {
		final String name = System.getProperty("os.name").startsWith("Windows")
				? "java.exe"
				: "java";
		return new File(new File(System.getProperty("java.home"), "bin"), name);
	}

	private static File createJar(final Class<?> target) throws IOException {
		final File jar = File.createTempFile("jacoco-aot", ".jar");
		final String entry = target.getName().replace('.', '/') + ".class";
		final JarOutputStream out = new JarOutputStream(
				new FileOutputStream(jar));
		out.putNextEntry(new ZipEntry(entry));
		final InputStream in = target.getClassLoader()
				.getResourceAsStream(entry);
		try {
			final byte[] buffer = new byte[8192];
			int n;
			while ((n = in.read(buffer)) != -1) {
				out.write(buffer, 0, n);
			}
		} finally {
			in.close();
			out.closeEntry();
			out.close();
		}
		return jar;
	}

	private static String read(final InputStream in) throws IOException {
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		final byte[] buffer = new byte[8192];
		int n;
		while ((n = in.read(buffer)) != -1) {
			out.write(buffer, 0, n);
		}
		in.close();
		return new String(out.toByteArray(), "UTF-8");
	}

}
