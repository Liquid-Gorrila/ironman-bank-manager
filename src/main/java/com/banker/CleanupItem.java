/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

/** Snapshot of one bank item for the cleanup dashboard. */
final class CleanupItem
{
	private final int itemId;
	private final String name;
	private final int quantity;
	private final String categoryName;
	private final JunkAssessment assessment;
	private final boolean unassigned;
	private final boolean misplaced;

	CleanupItem(int itemId, String name, int quantity, String categoryName,
		JunkAssessment assessment, boolean unassigned, boolean misplaced)
	{
		this.itemId = itemId;
		this.name = name;
		this.quantity = quantity;
		this.categoryName = categoryName;
		this.assessment = assessment;
		this.unassigned = unassigned;
		this.misplaced = misplaced;
	}

	int getItemId() { return itemId; }
	String getName() { return name; }
	int getQuantity() { return quantity; }
	String getCategoryName() { return categoryName; }
	JunkAssessment getAssessment() { return assessment; }
	boolean isUnassigned() { return unassigned; }
	boolean isMisplaced() { return misplaced; }
}
