/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.Collections;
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
	private static final Type RULES_TYPE = new TypeToken<Map<Integer, JunkDisposition>>() {}.getType();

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
			Map<Integer, JunkDisposition> loaded = gson.fromJson(saved, RULES_TYPE);
			if (loaded != null)
			{
				loaded.forEach((id, disposition) ->
				{
					if (id != null && id > 0 && disposition != null)
					{
						overrides.put(id, disposition);
					}
				});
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
		configManager.setRSProfileConfiguration(BankerConfig.GROUP, RULES_KEY, gson.toJson(overrides, RULES_TYPE));
	}
}
