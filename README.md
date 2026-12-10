# Ironman Bank Manager

An Ironman-focused extension of the Banker RuneLite plugin. The project retains Banker's category engine, item overlays, physical-tab guidance and configuration model while adding Ironman-specific organisation and conservative bank-cleanup tools.

> **Status:** Foundation work in progress. Existing Banker functionality is retained. The Ironman template is available; virtual Bank Tag tab generation, junk analysis, quest-aware protection and the cleanup dashboard are planned implementation milestones and are not yet complete.

## Current functionality inherited from Banker

- Colour-coded item categories and bank-tab overlays.
- Automatic categorisation by item kind and configurable name filters.
- Manual category assignment with automatic assignments kept separate.
- New-item tracking and an unassigned-items view.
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

## Planned Ironman features

### Virtual Bank Tag tabs
Generate and maintain Bank Tags categories from the plugin's categories. This must integrate with RuneLite's Bank Tags APIs rather than attempting to create or manipulate native OSRS bank tabs. The feature will be optional and must not conflict with user-created tags.

### Junk analysis
Items will be classified as **Keep**, **Review**, or **Safe to remove**. Unknown items default to Review. No item will ever be deleted automatically.

### Quest awareness
A curated item-to-quest/use database will protect items with unfinished quest or progression uses. Completion checks will use RuneLite quest state where available. Quest protection is deliberately conservative: uncertain items stay in Review.

### Custom rules
Per-profile item overrides will let players force Keep, Review or Safe to remove. Keep overrides take precedence over every automatic suggestion.

### Cleanup dashboard
A panel will report unassigned items, category mismatches, junk candidates and review items, with explanations for each recommendation.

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
