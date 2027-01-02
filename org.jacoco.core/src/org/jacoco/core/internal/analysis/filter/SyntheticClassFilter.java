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

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.MethodNode;

/**
 * Filters synthetic classes.
 */
final class SyntheticClassFilter implements IFilter {

	/**
	 * Kind of {@code kotlin.Metadata} annotation for a file facade.
	 */
	private static final int KOTLIN_METADATA_KIND_FILE_FACADE = 2;

	/**
	 * Kind of {@code kotlin.Metadata} annotation for a multifile class part.
	 */
	private static final int KOTLIN_METADATA_KIND_MULTIFILE_CLASS_PART = 5;

	public void filter(final MethodNode methodNode,
			final IFilterContext context, final IFilterOutput output) {
		if ((context.getClassAccess() & Opcodes.ACC_SYNTHETIC) == 0) {
			return;
		}
		if (isKotlinFileFacadeOrMultifileClassPart(context)) {
			return;
		}
		output.ignore(methodNode.instructions.getFirst(),
				methodNode.instructions.getLast());
	}

	private static boolean isKotlinFileFacadeOrMultifileClassPart(
			final IFilterContext context) {
		if (!context.getClassAnnotations()
				.contains(Filters.KOTLIN_METADATA_DESC)) {
			return false;
		}
		final int kind = context.getKotlinMetadataKind();
		return kind == KOTLIN_METADATA_KIND_FILE_FACADE
				|| kind == KOTLIN_METADATA_KIND_MULTIFILE_CLASS_PART;
	}

}
