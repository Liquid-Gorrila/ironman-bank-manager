/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.util.Text;

/**
 * Mirrors Banker categories into RuneLite's Bank Tags tab configuration.
 *
 * Bank Tags exposes TagManager as a public plugin service, but its TabManager
 * is private to that plugin's injector. Tabs are therefore persisted through
 * Bank Tags' documented configuration keys and reloaded through bank init.
 * Only names with our reserved prefix are modified.
 */
@Singleton
class BankTagSynchronizer
{
	private static final String CONFIG_GROUP = "banktags";
	private static final String TABS_KEY = "tagtabs";
	private static final String ICON_PREFIX = "icon_";
	private static final String TAG_PREFIX = "ironman - ";

	private final TagManager tagManager;
	private final ConfigManager configManager;
	private final Client client;
	private final ItemManager itemManager;

	@Inject
	BankTagSynchronizer(TagManager tagManager, ConfigManager configManager,
		Client client, ItemManager itemManager)
	{
		this.tagManager = tagManager;
		this.configManager = configManager;
		this.client = client;
		this.itemManager = itemManager;
	}

	void synchronize(List<Category> categories, boolean enabled)
	{
		Set<String> desired = new LinkedHashSet<>();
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

		List<String> configured = readConfiguredTabs();
		List<String> updated = new ArrayList<>();
		for (String tag : configured)
		{
			if (!isManagedTag(tag) && !updated.contains(tag))
			{
				updated.add(tag);
			}
		}

		for (String tag : desired)
		{
			if (!updated.contains(tag))
			{
				updated.add(tag);
			}
		}

		boolean changed = !configured.equals(updated);
		for (String oldTag : configured)
		{
			if (isManagedTag(oldTag) && !desired.contains(oldTag))
			{
				tagManager.unregisterTag(oldTag);
				configManager.unsetConfiguration(CONFIG_GROUP, ICON_PREFIX + oldTag);
				changed = true;
			}
		}

		for (Category category : categories)
		{
			if (category.isMainTab() || category.isNewItems())
			{
				continue;
			}

			String tag = tagName(category);
			tagManager.registerTag(tag, new CategoryBankTag(category, itemManager));
			int iconItemId = category.getIconItemId() > 0 ? category.getIconItemId() : ItemID.COINS;
			String iconKey = ICON_PREFIX + tag;
			String savedIcon = configManager.getConfiguration(CONFIG_GROUP, iconKey);
			if (!String.valueOf(iconItemId).equals(savedIcon))
			{
				configManager.setConfiguration(CONFIG_GROUP, iconKey, iconItemId);
				changed = true;
			}
		}

		if (changed)
		{
			configManager.setConfiguration(CONFIG_GROUP, TABS_KEY, String.join(",", updated));
			refreshBankTabs();
		}
	}

	void removeManagedTabs()
	{
		List<String> configured = readConfiguredTabs();
		List<String> retained = new ArrayList<>();
		boolean changed = false;

		for (String tag : configured)
		{
			if (isManagedTag(tag))
			{
				tagManager.unregisterTag(tag);
				configManager.unsetConfiguration(CONFIG_GROUP, ICON_PREFIX + tag);
				changed = true;
			}
			else
			{
				retained.add(tag);
			}
		}

		if (changed)
		{
			configManager.setConfiguration(CONFIG_GROUP, TABS_KEY, String.join(",", retained));
			refreshBankTabs();
		}
	}

	private List<String> readConfiguredTabs()
	{
		String saved = configManager.getConfiguration(CONFIG_GROUP, TABS_KEY);
		List<String> tags = new ArrayList<>();
		if (saved != null && !saved.trim().isEmpty())
		{
			for (String tag : saved.split(","))
			{
				String normalized = Text.standardize(tag);
				if (!normalized.isEmpty())
				{
					tags.add(normalized);
				}
			}
		}
		return tags;
	}

	private static String tagName(Category category)
	{
		return Text.standardize(TAG_PREFIX + category.getName());
	}

	private static boolean isManagedTag(String tag)
	{
		return tag != null && tag.startsWith(TAG_PREFIX);
	}

	private void refreshBankTabs()
	{
		Widget bank = client.getWidget(InterfaceID.Bankmain.UNIVERSE);
		if (bank == null)
		{
			return; // the next bank open will read the updated tab configuration
		}

		// Bank Tags reloads its tab list only when its tab interface transitions
		// between enabled and disabled. Temporarily toggle its config while the
		// bank is open, then restore the player's exact previous setting.
		Boolean savedSetting = configManager.getConfiguration(CONFIG_GROUP, "useTabs", Boolean.class);
		if (Boolean.FALSE.equals(savedSetting))
		{
			return; // respect a player who has disabled Bank Tag tabs
		}

		configManager.setConfiguration(CONFIG_GROUP, "useTabs", false);
		runBankInit(bank);
		if (savedSetting == null)
		{
			configManager.unsetConfiguration(CONFIG_GROUP, "useTabs");
		}
		else
		{
			configManager.setConfiguration(CONFIG_GROUP, "useTabs", savedSetting);
		}
		runBankInit(bank);
	}

	private void runBankInit(Widget bank)
	{
		client.createScriptEventBuilder(bank.getOnLoadListener())
			.setSource(bank)
			.build()
			.run();
	}
}
