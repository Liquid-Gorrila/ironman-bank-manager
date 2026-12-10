/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.gameval.ItemID;

/**
 * Small, deliberately conservative database of quest-linked items.
 * Entries must be individually verified before they can produce a
 * Safe to remove recommendation.
 */
@Singleton
class QuestItemDatabase
{
	private final Map<Integer, QuestItemUse> uses = new HashMap<>();
	private final Map<Quest, QuestState> questStateCache = new HashMap<>();
	private int cachedTick = -1;

	@Inject
	QuestItemDatabase()
	{
		// Demon Slayer keys have no known post-quest use. Silverlight itself
		// is intentionally excluded: it remains useful equipment.
		register(ItemID.SILVERLIGHT_KEY_1, Quest.DEMON_SLAYER,
			JunkDisposition.SAFE_TO_REMOVE, "Demon Slayer key; quest completed");
		register(ItemID.SILVERLIGHT_KEY_2, Quest.DEMON_SLAYER,
			JunkDisposition.SAFE_TO_REMOVE, "Demon Slayer key; quest completed");
		register(ItemID.SILVERLIGHT_KEY_3, Quest.DEMON_SLAYER,
			JunkDisposition.SAFE_TO_REMOVE, "Demon Slayer key; quest completed");

		// Waterfall Quest objects remain Review after completion because
		// some can be reclaimed or may have contextual uses.
		for (int id : Arrays.asList(
			ItemID.BAXTORIAN_BOOK_WATERFALL_QUEST,
			ItemID.GOLRIE_KEY_WATERFALL_QUEST,
			ItemID.GLARIALS_PEBBLE_WATERFALL_QUEST,
			ItemID.GLARIALS_AMULET_WATERFALL_QUEST,
			ItemID.GLARIALS_URN_FULL_WATERFALL_QUEST,
			ItemID.GLARIALS_URN_EMPTY_WATERFALL_QUEST,
			ItemID.BAXTORIAN_KEY_WATERFALL_QUEST))
		{
			register(id, Quest.WATERFALL_QUEST, JunkDisposition.REVIEW,
				"Waterfall Quest item; check remaining uses before discarding");
		}
	}

	QuestItemUse getUse(int itemId)
	{
		return uses.get(itemId);
	}

	JunkAssessment assess(int itemId, Client client)
	{
		QuestItemUse use = uses.get(itemId);
		if (use == null)
		{
			return null;
		}

		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return new JunkAssessment(JunkDisposition.KEEP,
				"Quest state unavailable; protecting a known quest item");
		}

		int tick = client.getTickCount();
		if (tick != cachedTick)
		{
			questStateCache.clear();
			cachedTick = tick;
		}
		QuestState state = questStateCache.computeIfAbsent(use.getQuest(), quest -> quest.getState(client));
		if (state != QuestState.FINISHED)
		{
			return new JunkAssessment(JunkDisposition.KEEP,
				"Required for " + use.getQuest().getName() + " (" + state.name().toLowerCase().replace('_', ' ') + ")");
		}

		return new JunkAssessment(use.getAfterQuestDisposition(), use.getReason());
	}

	private void register(int itemId, Quest quest, JunkDisposition afterQuest, String reason)
	{
		uses.put(itemId, new QuestItemUse(quest, afterQuest, reason));
	}

	static final class QuestItemUse
	{
		private final Quest quest;
		private final JunkDisposition afterQuestDisposition;
		private final String reason;

		private QuestItemUse(Quest quest, JunkDisposition afterQuestDisposition, String reason)
		{
			this.quest = quest;
			this.afterQuestDisposition = afterQuestDisposition;
			this.reason = reason;
		}

		Quest getQuest() { return quest; }
		JunkDisposition getAfterQuestDisposition() { return afterQuestDisposition; }
		String getReason() { return reason; }
	}
}
