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
package org.jacoco.core.analysis;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.jacoco.core.ClassBytes;
import org.jacoco.core.data.ExecutionDataStore;
import org.jacoco.core.internal.instr.InstrSupport;
import org.objectweb.asm.ClassReader;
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
 * Benchmark for {@link Analyzer}.
 */
@State(Scope.Thread)
public class AnalyzerBenchmark {

	@Param("target/classes")
	public String path;

	private List<ClassBytes> classBytesList;

	private ExecutionDataStore executionData;
	private ICoverageVisitor coverageVisitor;

	@Setup
	public void setup(final Blackhole blackhole) throws IOException {
		classBytesList = ClassBytes.collect(path);
		executionData = new ExecutionDataStore();
		coverageVisitor = new ICoverageVisitor() {
			public void visitCoverage(final IClassCoverage coverage) {
				blackhole.consume(coverage);
			}
		};
	}

	@Benchmark
	public void analyze() throws IOException {
		final Analyzer analyzer = new Analyzer(executionData, coverageVisitor);
		for (final ClassBytes classBytes : classBytesList) {
			analyzer.analyzeClass(classBytes.bytes, classBytes.location);
		}
	}

	@Benchmark
	public void parse(final Blackhole blackhole) {
		for (final ClassBytes classBytes : classBytesList) {
			final ClassReader classReader = InstrSupport
					.classReaderFor(classBytes.bytes);
			final ClassNode classNode = new ClassNode();
			classReader.accept(classNode, 0);
			blackhole.consume(classNode);
		}
	}

	public static void main(final String[] args)
			throws RunnerException, IOException {
		final String path = System.getenv("JAVA_HOME");
		ClassBytes.printSize(path);
		new Runner(new OptionsBuilder() //
				.include(AnalyzerBenchmark.class.getName()) //
				.param("path", path) //
				.timeUnit(TimeUnit.MILLISECONDS) //
				.mode(Mode.SingleShotTime) //
				.warmupIterations(0) //
				.measurementIterations(1) //
				.forks(5) //
				.build()).run();
	}

}
