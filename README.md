# Ironman Bank Manager

An Ironman-focused extension of the Banker RuneLite plugin. The project retains Banker's category engine, item overlays, physical-tab guidance and configuration model while adding Ironman-specific organisation and conservative bank-cleanup tools.

 > **Status:** Foundation implementation in progress. The Ironman template, plugin-owned virtual category browser, per-item cleanup overrides, quest-aware classification and cleanup dashboard are implemented on the development branch. Category browsing is read-only and stays inside the RuneLite side panel. Automated item-use coverage remains deliberately small and is being expanded; build verification is pending.

## Current functionality inherited from Banker

- Colour-coded item categories and bank-tab overlays.
- Automatic categorisation by item kind and configurable name filters.
- Manual category assignment with automatic assignments kept separate.
- New-item tracking and an in-plugin unassigned-items browser.
- Physical bank-tab placement indicators.
- Category templates, import/export and a side panel.

## Ironman template

The **Ironman** template provides an initial category layout for:

1. Combat
2. Supplies
3. Herblore
4. Farming
5. Mining & Smithing
6. Gathering
7. Crafting & Runes
8. Clues & Utility
9. Loot & Misc

It is a starting point, not a claim that every item has been perfectly classified. Item rules remain configurable.

## Ironman-specific features

### Virtual category navigation
Category navigation is rendered entirely inside Ironman Bank Manager's RuneLite side panel. Selecting a category displays a read-only list of matching bank items, quantities and cleanup classifications. It does not hide bank items, change the selected bank tab, invoke bank scripts, modify Bank Tags settings, or alter the game bank interface.

### Junk analysis
The dashboard classifies items as **Keep**, **Review**, or **Safe to remove**. Unknown items default to Review. The initial curated quest database protects known Waterfall Quest items and only suggests removing Demon Slayer keys after the quest is complete. No item is ever deleted automatically.

### Quest awareness
A curated item-to-quest/use database will protect items with unfinished quest or progression uses. Completion checks will use RuneLite quest state where available. Quest protection is deliberately conservative: uncertain items stay in Review.

### Custom rules
Per-profile item overrides let players force Keep, Review or Safe to remove. Keep overrides take precedence over every automatic suggestion. Overrides are available from the bank item's right-click menu and the cleanup dashboard.

### Cleanup dashboard
The panel reports unassigned items, physical-tab mismatches, junk candidates and review items, with explanations and per-item rule controls.

## Design principles

- **Player control:** never delete or move items without an explicit player action.
- **Conservative classification:** unknown or ambiguous items are Review, not junk.
- **Progression safety:** quest, clue, untradeable and future-use items require careful handling.
- **Compatibility:** preserve existing Banker configuration and category data where possible.
- **Separation of concerns:** category assignment, item-use knowledge, user overrides and UI remain separate systems.

## Development

The project is a Java RuneLite plugin built with Gradle. Open the project in IntelliJ IDEA or another Gradle-compatible IDE.

Build:

```bash
./gradlew build
```

On Windows:

```powershell
.\\gradlew.bat build
```

The plugin package and legacy configuration group remain `com.banker` / `banker` during the migration to preserve compatibility with existing Banker settings.

## Attribution and licence

This project is a fork of [Banker](https://github.com/randytkrx/banker) by Randy. It retains the upstream BSD 2-Clause licence and copyright notices. See [LICENSE](LICENSE).

