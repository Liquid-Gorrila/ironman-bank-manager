/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.config.ConfigManager;

/** Persists explicit per-item cleanup overrides for the current RuneScape profile. */
@Slf4j
@Singleton
class ItemRuleManager
{
	private static final String RULES_KEY = "junkOverrides";

	private final ConfigManager configManager;
	private final Gson gson;
	private final Map<Integer, JunkDisposition> overrides = new ConcurrentHashMap<>();

	@Inject
	ItemRuleManager(ConfigManager configManager, Gson gson)
	{
		this.configManager = configManager;
		this.gson = gson;
	}

	void load()
	{
		overrides.clear();
		String saved = configManager.getRSProfileConfiguration(BankerConfig.GROUP, RULES_KEY);
		if (Strings.isNullOrEmpty(saved))
		{
			return;
		}

		try
		{
			Map<?, ?> loaded = gson.fromJson(saved, Map.class);
			if (loaded != null)
			{
				for (Map.Entry<?, ?> entry : loaded.entrySet())
				{
					try
					{
						int id = Integer.parseInt(String.valueOf(entry.getKey()));
						JunkDisposition disposition = JunkDisposition.valueOf(String.valueOf(entry.getValue()));
						if (id > 0)
						{
							overrides.put(id, disposition);
						}
					}
					catch (IllegalArgumentException ignored)
					{
						log.debug("Skipping invalid saved cleanup rule: {}", entry.getKey());
					}
				}
			}
		}
		catch (RuntimeException e)
		{
			log.warn("Unable to load Ironman Bank Manager item rules", e);
		}
	}

	JunkDisposition getOverride(int itemId)
	{
		return overrides.get(itemId);
	}

	Map<Integer, JunkDisposition> getOverrides()
	{
		return Collections.unmodifiableMap(new HashMap<>(overrides));
	}

	void setOverride(int itemId, JunkDisposition disposition)
	{
		if (itemId <= 0 || disposition == null)
		{
			return;
		}
		overrides.put(itemId, disposition);
		save();
	}

	void clearOverride(int itemId)
	{
		if (overrides.remove(itemId) != null)
		{
			save();
		}
	}

	private void save()
	{
		Map<String, String> serializable = new HashMap<>();
		overrides.forEach((id, disposition) -> serializable.put(String.valueOf(id), disposition.name()));
		configManager.setRSProfileConfiguration(BankerConfig.GROUP, RULES_KEY, gson.toJson(serializable));
	}
}
