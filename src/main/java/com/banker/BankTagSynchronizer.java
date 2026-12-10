/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.plugins.banktags.tabs.TabManager;
import net.runelite.client.plugins.banktags.tabs.TagTab;

/**
 * Mirrors Banker categories into RuneLite's Bank Tags tab system.
 *
 * Only tabs with our private prefix are managed. Existing player-created
 * Bank Tags are never renamed or removed.
 */
@Singleton
class BankTagSynchronizer
{
	private static final String TAG_PREFIX = "Ironman: ";

	private final TagManager tagManager;
	private final TabManager tabManager;
	private final ItemManager itemManager;

	@Inject
	BankTagSynchronizer(TagManager tagManager, TabManager tabManager, ItemManager itemManager)
	{
		this.tagManager = tagManager;
		this.tabManager = tabManager;
		this.itemManager = itemManager;
	}

	void synchronize(List<Category> categories, boolean enabled)
	{
		if (!enabled)
		{
			removeManagedTabs();
			return;
		}

		Set<String> desired = new HashSet<>();
		for (Category category : categories)
		{
			if (category.isMainTab() || category.isNewItems())
			{
				continue;
			}

			String tagName = tagName(category);
			desired.add(tagName);
		}

		// Remove only stale tabs created by this plugin.
		for (TagTab existing : new ArrayList<>(tabManager.getTabs()))
		{
			String tagName = existing.getTag();
			if (tagName != null && tagName.startsWith(TAG_PREFIX) && !desired.contains(tagName))
			{
				tabManager.remove(tagName);
				tagManager.unregisterTag(tagName);
			}
		}

		for (Category category : categories)
		{
			if (category.isMainTab() || category.isNewItems())
			{
				continue;
			}

			String tagName = tagName(category);
			tagManager.registerTag(tagName, new CategoryBankTag(category, itemManager));

			TagTab tab = tabManager.find(tagName);
			if (tab == null)
			{
				tab = new TagTab();
				tab.setTag(tagName);
				tabManager.add(tab);
			}

			int iconItemId = category.getIconItemId();
			tab.setIconItemId(iconItemId > 0 ? iconItemId : ItemID.COINS);
		}
		tabManager.save();
	}

	void removeManagedTabs()
	{
		for (TagTab existing : new ArrayList<>(tabManager.getTabs()))
		{
			String tagName = existing.getTag();
			if (tagName != null && tagName.startsWith(TAG_PREFIX))
			{
				tabManager.remove(tagName);
				tagManager.unregisterTag(tagName);
			}
		}
		tabManager.save();
	}

	private static String tagName(Category category)
	{
		return TAG_PREFIX + category.getName();
	}
}
