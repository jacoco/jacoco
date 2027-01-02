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
package org.jacoco.core.test.validation.kotlin.targets

import org.jacoco.core.test.validation.targets.Stubs.nop

object EmptyObject // assertFullyCovered()

object ObjectWithInit { // assertFullyCovered()
    init {
        nop() // assertFullyCovered()
    } // assertFullyCovered()
} // assertEmpty()

fun main(args: Array<String>) {
    EmptyObject.toString()
    ObjectWithInit.toString()
}
