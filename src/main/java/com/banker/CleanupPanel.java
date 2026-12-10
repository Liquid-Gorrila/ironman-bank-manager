/*
 * Copyright (c) 2026, Randy
 * All rights reserved.
 * Derived from Banker; see LICENSE.
 */
package com.banker;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;

/** Dashboard for unassigned, misplaced and cleanup-candidate bank items. */
class CleanupPanel extends JPanel
{
	private static final String[] FILTERS = {"All items", "Safe to remove", "Review", "Keep", "Unassigned", "Misplaced"};
	private static final String[] RULES = {"Automatic", "Keep", "Review", "Safe to remove"};
	private final BankerPlugin plugin;
	private final ItemRuleManager rules;
	private final BankerPanel parent;
	private final JPanel itemList = new JPanel(new GridLayout(0, 1, 0, 4));
	private final JLabel summary = new JLabel("Open your bank to analyse its contents.");
	private final JLabel footer = new JLabel("Nothing is ever deleted automatically.");
	private final JComboBox<String> filter = new JComboBox<>(FILTERS);
	private List<CleanupItem> items = new ArrayList<>();

	CleanupPanel(BankerPlugin plugin, ItemRuleManager rules, BankerPanel parent)
	{
		this.plugin = plugin;
		this.rules = rules;
		this.parent = parent;
		setLayout(new BorderLayout(0, 8));
		setBackground(ColorScheme.DARK_GRAY_COLOR);
		setBorder(new EmptyBorder(10, 10, 10, 10));

		JPanel header = new JPanel(new BorderLayout(0, 6));
		header.setOpaque(false);
		JPanel titleRow = new JPanel(new BorderLayout());
		titleRow.setOpaque(false);
		JLabel title = new JLabel("Bank Cleanup");
		title.setForeground(java.awt.Color.WHITE);
		title.setFont(FontManager.getRunescapeBoldFont());
		titleRow.add(title, BorderLayout.WEST);
		javax.swing.JButton back = new javax.swing.JButton("Back");
		back.addActionListener(e -> parent.showListView());
		titleRow.add(back, BorderLayout.EAST);
		header.add(titleRow, BorderLayout.NORTH);
		summary.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		summary.setFont(FontManager.getRunescapeSmallFont());
		header.add(summary, BorderLayout.CENTER);
		JPanel controls = new JPanel(new BorderLayout(6, 0));
		controls.setOpaque(false);
		filter.addActionListener(e -> renderItems());
		controls.add(filter, BorderLayout.CENTER);
		javax.swing.JButton refresh = new javax.swing.JButton("Refresh");
		refresh.addActionListener(e -> refresh());
		controls.add(refresh, BorderLayout.EAST);
		header.add(controls, BorderLayout.SOUTH);
		add(header, BorderLayout.NORTH);

		itemList.setBackground(ColorScheme.DARK_GRAY_COLOR);
		JPanel wrapper = new JPanel(new BorderLayout());
		wrapper.setBackground(ColorScheme.DARK_GRAY_COLOR);
		wrapper.add(itemList, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(wrapper);
		scroll.setBorder(null);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		add(scroll, BorderLayout.CENTER);
		footer.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		footer.setFont(FontManager.getRunescapeSmallFont());
		add(footer, BorderLayout.SOUTH);
		refresh();
	}

	private void refresh()
	{
		footer.setText("Analysing bank...");
		plugin.computeCleanupItems(result ->
		{
			items = result;
			int safe = 0, review = 0, keep = 0, unassigned = 0, misplaced = 0;
			for (CleanupItem item : items)
			{
				switch (item.getAssessment().getDisposition())
				{
					case SAFE_TO_REMOVE: safe++; break;
					case KEEP: keep++; break;
					default: review++; break;
				}
				if (item.isUnassigned()) unassigned++;
				if (item.isMisplaced()) misplaced++;
			}
			summary.setText("Items: " + items.size() + " | Safe: " + safe + " | Review: " + review
				+ " | Keep: " + keep + " | Unassigned: " + unassigned + " | Misplaced: " + misplaced);
			footer.setText(items.isEmpty() ? "No bank items found. Open your bank and refresh."
				: "Review suggestions carefully. Nothing is deleted automatically.");
			renderItems();
		});
	}

	private void renderItems()
	{
		itemList.removeAll();
		String selected = (String) filter.getSelectedItem();
		int visible = 0;
		for (CleanupItem item : items)
		{
			if (matches(item, selected))
			{
				itemList.add(buildRow(item));
				visible++;
			}
		}
		if (visible == 0 && !items.isEmpty())
		{
			JLabel none = new JLabel("No items match this filter.");
			none.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
			itemList.add(none);
		}
		itemList.revalidate();
		itemList.repaint();
	}

	private boolean matches(CleanupItem item, String selected)
	{
		if ("Safe to remove".equals(selected)) return item.getAssessment().getDisposition() == JunkDisposition.SAFE_TO_REMOVE;
		if ("Review".equals(selected)) return item.getAssessment().getDisposition() == JunkDisposition.REVIEW;
		if ("Keep".equals(selected)) return item.getAssessment().getDisposition() == JunkDisposition.KEEP;
		if ("Unassigned".equals(selected)) return item.isUnassigned();
		if ("Misplaced".equals(selected)) return item.isMisplaced();
		return true;
	}

	private JPanel buildRow(CleanupItem item)
	{
		JPanel row = new JPanel(new BorderLayout(6, 2));
		row.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		row.setBorder(new EmptyBorder(5, 6, 5, 6));
		JPanel text = new JPanel(new GridLayout(0, 1));
		text.setOpaque(false);
		JLabel name = new JLabel(item.getName() + (item.getQuantity() > 1 ? " x" + item.getQuantity() : ""));
		name.setForeground(java.awt.Color.WHITE);
		name.setFont(FontManager.getRunescapeSmallFont());
		text.add(name);
		JunkAssessment assessment = item.getAssessment();
		JLabel details = new JLabel(item.getCategoryName() + " | "
			+ assessment.getDisposition().name().replace('_', ' ') + " | " + assessment.getReason());
		details.setForeground(colorFor(assessment.getDisposition()));
		details.setFont(FontManager.getRunescapeSmallFont());
		text.add(details);
		row.add(text, BorderLayout.CENTER);

		JunkDisposition override = rules.getOverride(item.getItemId());
		JComboBox<String> rule = new JComboBox<>(RULES);
		rule.setSelectedItem(override == null ? "Automatic" : labelFor(override));
		rule.setToolTipText("Set a personal cleanup rule for this item");
		rule.addActionListener(e ->
		{
			String choice = (String) rule.getSelectedItem();
			if ("Automatic".equals(choice)) rules.clearOverride(item.getItemId());
			else rules.setOverride(item.getItemId(), dispositionFor(choice));
			refresh();
		});
		row.add(rule, BorderLayout.EAST);
		return row;
	}

	private static String labelFor(JunkDisposition d)
	{
		if (d == JunkDisposition.KEEP) return "Keep";
		if (d == JunkDisposition.SAFE_TO_REMOVE) return "Safe to remove";
		return "Review";
	}

	private static JunkDisposition dispositionFor(String s)
	{
		if ("Keep".equals(s)) return JunkDisposition.KEEP;
		if ("Safe to remove".equals(s)) return JunkDisposition.SAFE_TO_REMOVE;
		return JunkDisposition.REVIEW;
	}

	private static java.awt.Color colorFor(JunkDisposition d)
	{
		if (d == JunkDisposition.KEEP) return new java.awt.Color(105, 190, 120);
		if (d == JunkDisposition.SAFE_TO_REMOVE) return new java.awt.Color(235, 100, 100);
		return new java.awt.Color(230, 190, 90);
	}
}
