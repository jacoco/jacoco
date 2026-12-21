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

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.runner.options.TimeValue;

/**
 * Benchmark for {@link OutputStreamWriter}.
 *
 * Demonstrates benefits of using {@link #bufferedWriter}
 * ({@link BufferedWriter} over raw {@link OutputStreamWriter}).
 *
 * Quoting Javadoc of {@link OutputStreamWriter}
 *
 * <blockquote> For top efficiency, consider wrapping an OutputStreamWriter
 * within a BufferedWriter so as to avoid frequent converter invocations.
 * </blockquote>
 */
@State(Scope.Thread)
public class OutputStreamWriterBenchmark {

	@Param({ "true", "false" })
	public boolean bufferedWriter;

	@Param("4")
	public int stringSize;

	@Param("8192")
	public int count;

	private String[] strings;

	private Writer writer;

	@Setup
	public void setup(final Blackhole blackhole) {
		writer = new OutputStreamWriter(new BlackholeOutputStream(blackhole),
				Charset.forName("UTF-8"));
		if (bufferedWriter) {
			writer = new BufferedWriter(writer);
		}
		final Random random = new Random(42);
		strings = new String[count];
		for (int i = 0; i < strings.length; i++) {
			final StringBuilder sb = new StringBuilder(stringSize);
			for (int j = 0; j < stringSize; j++) {
				final char c = (char) (' ' + random.nextInt('z' - ' ' + 1));
				sb.append(c);
			}
			strings[i] = sb.toString();
		}
	}

	/**
	 * @see org.jacoco.report.internal.xml.XMLElement#text(String)
	 * @see org.jacoco.report.internal.xml.XMLElement#attr(String, String)
	 */
	@Benchmark
	public void benchmark() throws IOException {
		for (final String string : strings) {
			for (int i = 0; i < string.length(); i++) {
				writer.write(string.charAt(i));
			}
		}
		writer.flush();
	}

	public static void main(final String[] args) throws RunnerException {
		new Runner(new OptionsBuilder() //
				.include(OutputStreamWriterBenchmark.class.getName()) //
				.timeUnit(TimeUnit.MICROSECONDS) //
				.mode(Mode.AverageTime) //
				.forks(1) //
				.warmupIterations(3) //
				.warmupTime(TimeValue.seconds(5)) //
				.measurementIterations(5) //
				.measurementTime(TimeValue.seconds(5)) //
				.build()).run();
	}

}
