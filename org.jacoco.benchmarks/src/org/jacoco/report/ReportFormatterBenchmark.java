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

import java.io.IOException;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.jacoco.core.ClassBytes;
import org.jacoco.core.analysis.Analyzer;
import org.jacoco.core.analysis.CoverageBuilder;
import org.jacoco.core.analysis.IBundleCoverage;
import org.jacoco.core.analysis.IClassCoverage;
import org.jacoco.core.data.ExecutionData;
import org.jacoco.core.data.ExecutionDataStore;
import org.jacoco.core.data.SessionInfo;
import org.jacoco.report.csv.CSVFormatter;
import org.jacoco.report.html.HTMLFormatter;
import org.jacoco.report.xml.XMLFormatter;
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
 * Benchmark for {@link HTMLFormatter}, {@link XMLFormatter} and
 * {@link CSVFormatter}.
 */
@State(Scope.Thread)
public class ReportFormatterBenchmark {

	public enum Formatter {
		ALL {
			@Override
			IReportVisitor createVisitor(IMultiReportOutput output)
					throws IOException {
				return new MultiReportVisitor(Arrays.asList( //
						HTML.createVisitor(output), //
						XML.createVisitor(output), //
						CSV.createVisitor(output)));
			}
		},
		HTML {
			@Override
			IReportVisitor createVisitor(final IMultiReportOutput output)
					throws IOException {
				return new HTMLFormatter().createVisitor(output);
			}
		},
		XML {
			@Override
			IReportVisitor createVisitor(IMultiReportOutput output)
					throws IOException {
				return new XMLFormatter()
						.createVisitor(output.createFile("report.xml"));
			}
		},
		CSV {
			@Override
			IReportVisitor createVisitor(IMultiReportOutput output)
					throws IOException {
				return new CSVFormatter()
						.createVisitor(output.createFile("report.csv"));
			}
		};

		abstract IReportVisitor createVisitor(IMultiReportOutput output)
				throws IOException;
	}

	@Param({ "ALL", "HTML", "XML", "CSV" })
	public Formatter formatter;

	@Param("target/classes")
	public String path;

	private IMultiReportOutput output;
	private IBundleCoverage bundle;
	private ISourceFileLocator sourceFileLocator;

	@Setup
	public void setup(final Blackhole blackhole) throws IOException {
		final BlackholeOutputStream blackholeOutputStream = new BlackholeOutputStream(
				blackhole);
		output = new IMultiReportOutput() {
			public OutputStream createFile(final String path) {
				return blackholeOutputStream;
			}

			public void close() {
			}
		};
		final CoverageBuilder coverageBuilder = new CoverageBuilder();
		final Analyzer analyzer = new Analyzer(new ExecutionDataStore(),
				coverageBuilder);
		final List<ClassBytes> classBytesList = ClassBytes.collect(path);
		for (final ClassBytes classBytes : classBytesList) {
			analyzer.analyzeClass(classBytes.bytes, classBytes.location);
		}
		bundle = coverageBuilder.getBundle("");
		sourceFileLocator = new MultiSourceFileLocator(4);
	}

	@Benchmark
	public void benchmark() throws IOException {
		final IReportVisitor reportVisitor = formatter.createVisitor(output);
		reportVisitor.visitInfo(Collections.<SessionInfo> emptyList(),
				Collections.<ExecutionData> emptyList());
		reportVisitor.visitBundle(bundle, sourceFileLocator);
		reportVisitor.visitEnd();
	}

	public static void main(String[] args) throws RunnerException {
		final String path = System.getenv("JAVA_HOME") + "/jmods";
		new Runner(new OptionsBuilder() //
				.include(ReportFormatterBenchmark.class.getName()) //
				.param("path", path) //
				.timeUnit(TimeUnit.MILLISECONDS) //
				.mode(Mode.SingleShotTime) //
				.warmupIterations(0) //
				.measurementIterations(1) //
				.forks(5) //
				.build()).run();
	}

}
