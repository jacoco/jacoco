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
package org.jacoco.core.instr;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.jacoco.core.ClassBytes;
import org.jacoco.core.internal.instr.InstrSupport;
import org.jacoco.core.runtime.InjectedClassRuntime;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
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

/**
 * Benchmark for {@link Instrumenter}.
 */
@State(Scope.Thread)
public class InstrumenterBenchmark {

	@Param("target/classes")
	public String path;

	private List<ClassBytes> classBytesList;

	@Setup
	public void setup() throws IOException {
		classBytesList = ClassBytes.collect(path);
	}

	@Benchmark
	public void instrument(final Blackhole blackhole) throws IOException {
		final Instrumenter instrumenter = new Instrumenter(
				new InjectedClassRuntime(Object.class, "$JaCoCo"));
		for (final ClassBytes classBytes : classBytesList) {
			final byte[] instrumented = instrumenter
					.instrument(classBytes.bytes, classBytes.location);
			blackhole.consume(instrumented);
		}
	}

	@Benchmark
	public void readWrite(final Blackhole blackhole) {
		for (final ClassBytes classBytes : classBytesList) {
			final ClassReader classReader = InstrSupport
					.classReaderFor(classBytes.bytes);
			final ClassNode classNode = new ClassNode();
			classReader.accept(classNode, 0);
			final ClassWriter classWriter = new ClassWriter(classReader, 0);
			classNode.accept(classWriter);
			final byte[] result = classWriter.toByteArray();
			blackhole.consume(result);
		}
	}

	public static void main(final String[] args)
			throws RunnerException, IOException {
		final String path = System.getenv("JAVA_HOME");
		ClassBytes.printSize(path);
		new Runner(new OptionsBuilder() //
				.include(InstrumenterBenchmark.class.getName()) //
				.param("path", path).timeUnit(TimeUnit.MILLISECONDS) //
				.mode(Mode.SingleShotTime) //
				.warmupIterations(0) //
				.measurementIterations(1) //
				.forks(5) //
				.build()).run();
	}

}
