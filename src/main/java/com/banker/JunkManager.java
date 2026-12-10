/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 *
 * This project is derived from Banker and retains its BSD 2-Clause licence.
 */
package com.banker;

import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;

/** Combines explicit player rules with conservative quest-use knowledge. */
@Singleton
class JunkManager
{
	private final Client client;
	private final ItemRuleManager itemRuleManager;
	private final QuestItemDatabase questItemDatabase;

	@Inject
	JunkManager(Client client, ItemRuleManager itemRuleManager, QuestItemDatabase questItemDatabase)
	{
		this.client = client;
		this.itemRuleManager = itemRuleManager;
		this.questItemDatabase = questItemDatabase;
	}

	JunkAssessment assess(int itemId)
	{
		JunkDisposition override = itemRuleManager.getOverride(itemId);
		if (override != null)
		{
			return new JunkAssessment(override, "Your custom rule");
		}

		JunkAssessment questAssessment = questItemDatabase.assess(itemId, client);
		if (questAssessment != null)
		{
			return questAssessment;
		}

		return new JunkAssessment(JunkDisposition.REVIEW,
			"No verified item-use data. Review manually before removing.");
	}
}
