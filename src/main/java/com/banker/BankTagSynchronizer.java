/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.util.Text;

/**
 * Registers category-backed tags with Bank Tags through its public TagManager
 * service. It deliberately does not edit Bank Tags configuration, create tabs,
 * invoke bank scripts, or alter the player's bank UI.
 *
 * RuneLite does not expose a public API for another plugin to create Bank Tags
 * tabs. Players can add these registered tags to their tab list themselves.
 */
@Singleton
class BankTagSynchronizer
{
	private static final String TAG_PREFIX = "ironman - ";

	private final TagManager tagManager;
	private final ItemManager itemManager;
	private final Set<String> registeredTags = new HashSet<>();

	@Inject
	BankTagSynchronizer(TagManager tagManager, ItemManager itemManager)
	{
		this.tagManager = tagManager;
		this.itemManager = itemManager;
	}

	void synchronize(List<Category> categories, boolean enabled)
	{
		Set<String> desired = new HashSet<>();
		if (enabled)
		{
			for (Category category : categories)
			{
				if (!category.isMainTab() && !category.isNewItems())
				{
					desired.add(tagName(category));
				}
			}
		}

		for (String oldTag : new HashSet<>(registeredTags))
		{
			if (!desired.contains(oldTag))
			{
				tagManager.unregisterTag(oldTag);
				registeredTags.remove(oldTag);
			}
		}

		for (Category category : categories)
		{
			if (category.isMainTab() || category.isNewItems())
			{
				continue;
			}

			String tag = tagName(category);
			if (desired.contains(tag))
			{
				tagManager.registerTag(tag, new CategoryBankTag(category, itemManager));
				registeredTags.add(tag);
			}
		}
	}

	void removeManagedTabs()
	{
		for (String tag : new HashSet<>(registeredTags))
		{
			tagManager.unregisterTag(tag);
		}
		registeredTags.clear();
	}

	private static String tagName(Category category)
	{
		return Text.standardize(TAG_PREFIX + category.getName());
	}
}
