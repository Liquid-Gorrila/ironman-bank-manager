/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import net.runelite.client.plugins.banktags.BankTag;

/**
 * A live Bank Tags view backed by a Banker category.
 * Membership is evaluated dynamically so category edits are reflected
 * without copying item IDs into a second data store.
 */
final class CategoryBankTag implements BankTag
{
	private final Category category;
	private final net.runelite.client.game.ItemManager itemManager;

	CategoryBankTag(Category category, net.runelite.client.game.ItemManager itemManager)
	{
		this.category = category;
		this.itemManager = itemManager;
	}

	@Override
	public boolean contains(int itemId)
	{
		return category.containsItem(itemManager.canonicalize(itemId));
	}
}
