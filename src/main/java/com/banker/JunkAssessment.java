/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

/** Immutable explanation for an item's cleanup classification. */
final class JunkAssessment
{
	private final JunkDisposition disposition;
	private final String reason;

	JunkAssessment(JunkDisposition disposition, String reason)
	{
		this.disposition = disposition;
		this.reason = reason;
	}

	JunkDisposition getDisposition() { return disposition; }
	String getReason() { return reason; }
}
