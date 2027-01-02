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
package org.jacoco.agent.rt.internal;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

/**
 * Unit tests for {@link AotRecording}.
 */
public class AotRecordingTest {

	@Test
	public void should_detect_aot_record_mode() {
		assertTrue(
				AotRecording.isRecording(Arrays.asList("-XX:AOTMode=record")));
	}

	@Test
	public void should_detect_aot_record_training_flag() {
		assertTrue(AotRecording
				.isRecording(Arrays.asList("-XX:+AOTRecordTraining")));
	}

	@Test
	public void should_not_detect_other_modes() {
		assertFalse(AotRecording.isRecording(Collections.<String> emptyList()));
		assertFalse(
				AotRecording.isRecording(Arrays.asList("-XX:AOTMode=create")));
		assertFalse(AotRecording.isRecording(Arrays.asList("-XX:AOTMode=on")));
	}

}
