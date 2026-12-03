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

import org.junit.Test;

/**
 * Unit tests for {@link KotlinWhenFilter}.
 */
public class KotlinWhenFilterTest extends FilterTestBase {

	private final KotlinWhenFilter filter = new KotlinWhenFilter();

	@Test
	public void should_filter_implicit_else() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/expression.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.0/expression.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.4.20-indy/expression.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenSealedTarget/2.5/expression.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenSealedTarget/2.5-indy/expression.txt");
	}

	@Test
	public void should_not_filter_redundant_else() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/expression_with_redundant_else.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.4.20-indy/expression_with_redundant_else.txt");
	}

	@Test
	public void should_not_filter_non_redundant_else_prior_to_1_5() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/expression_with_non_redundant_else.txt");
	}

	@Test
	public void should_filter_non_redundant_else_starting_from_1_5() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.5/expression_with_non_redundant_else.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.4.20-indy/expression_with_non_redundant_else.txt");
	}

	@Test
	public void should_not_filter_non_sealed_when() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/non_sealed_when.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.5/non_sealed_when.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.4.20-indy/non_sealed_when.txt");
	}

	@Test
	public void should_not_filter_non_sealed_if() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/non_sealed_if.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.4.20-indy/non_sealed_if.txt");
	}

	@Test
	public void should_filter_single_case() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/single_case.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.6/single_case.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenSealedTarget/2.5/single_case.txt");
	}

	@Test
	public void should_filter_single_else_with_explicit_exception() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/indistinguishable_single_case.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.5/indistinguishable_single_case.txt");
	}

	@Test
	public void should_not_filter_statement_prior_to_2_0() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/statement.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.5/statement.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenSealedTarget/2.5/statement.txt");
	}

	@Test
	public void should_filter_statement_starting_from_2_0() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.0/statement.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.4.20-indy/statement.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenSealedTarget/2.5-indy/statement.txt");
	}

	@Test
	public void should_filter_series_of_else_terminated_by_explicit_exception() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.4/indistinguishable.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/1.5/indistinguishable.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenSealedTarget/2.4.20-indy/indistinguishable.txt");
	}

	@Test
	public void should_filter_when_with_guard() {
		assertSnapshot(filter, "snapshots/KotlinWhenGuardTarget/2.2/guard.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenGuardTarget/2.5/guard.txt");
	}

	@Test
	public void should_filter_implicit_default() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenEnumTarget/1.6/without_else.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenEnumTarget/2.0/without_else.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenEnumTarget/2.5/without_else.txt");
	}

	@Test
	public void should_filter_when_by_nullable_enum_with_null_case_and_without_else() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenEnumTarget/1.6/nullable_case_without_else.txt");
		assertSnapshot(filter,
				"snapshots/KotlinWhenEnumTarget/2.0/nullable_case_without_else.txt");
		assertSnapshot(filter,
				// https://github.com/JetBrains/kotlin/commit/d3fba8aebfc39eea10ceba72eac85faee5abd7d0
				// https://github.com/JetBrains/kotlin/commit/0562bdb90c6e0beb87a2bdcd90d2072ed8929ccb
				"snapshots/KotlinWhenEnumTarget/2.5/nullable_case_without_else.txt");
	}

	@Test
	public void should_filter_when_by_nullable_enum_without_null_case_and_with_else() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenEnumTarget/1.6/nullable_else.txt");
	}

	@Test
	public void should_filter_when_by_nullable_enum_with_null_and_else_cases() {
		assertSnapshot(filter,
				"snapshots/KotlinWhenEnumTarget/1.6/nullable_case_with_else.txt");
	}

}
