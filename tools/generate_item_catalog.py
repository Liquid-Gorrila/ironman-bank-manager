#!/usr/bin/env python3
"""Generate the bundled OSRS item catalogue from OSRS Index.

The generated file is data only. The runtime plugin remains offline and never
calls the API. Wiki-derived fields retain source URLs for attribution.
"""
import json
import os
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timezone
from pathlib import Path

BASE = "https://osrsindex.com/api/v1"
OUT = Path("src/main/resources/com/banker/item-catalog.json")
USER_AGENT = "IronmanBankManager/1.0 (GitHub: Liquid-Gorrila/ironman-bank-manager)"


def get_json(path, params=None):
    url = BASE + path
    if params:
        url += "?" + urllib.parse.urlencode(params)
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    for attempt in range(5):
        try:
            with urllib.request.urlopen(request, timeout=45) as response:
                return json.load(response)
        except urllib.error.HTTPError as error:
            if error.code == 429 and attempt < 4:
                time.sleep(int(error.headers.get("Retry-After", "60")))
                continue
            raise


def pages(path, params):
    cursor = None
    while True:
        query = dict(params, limit=100)
        if cursor:
            query["cursor"] = cursor
        data = get_json(path, query)
        yield from data.get("items", [])
        cursor = data.get("next_cursor")
        if not cursor:
            break


def first(record, *keys):
    for key in keys:
        value = record.get(key)
        if value is not None:
            return value
    return None


def main():
    entities = list(pages("/entities", {"type": "item"}))
    records = []
    seen = set()
    for entity in entities:
        item_id = first(entity, "game_id", "item_id", "id_number", "itemId")
        # Entity.id is an API UUID, not a RuneScape item ID.
        if not isinstance(item_id, int):
            continue
        if item_id in seen:
            continue
        seen.add(item_id)
        page = entity.get("page") or {}
        categories = first(entity, "categories", "wiki_categories") or []
        records.append({
            "id": item_id,
            "name": first(entity, "name", "title"),
            "questItem": bool(first(entity, "quest_item", "questItem") or False),
            "members": first(entity, "members"),
            "tradeable": first(entity, "tradeable"),
            "equipable": first(entity, "equipable"),
            "equipmentSlot": first(entity, "equipment_slot", "equipmentSlot"),
            "wikiCategories": categories,
            "sourceTitle": first(page, "title") or first(entity, "title", "name"),
            "sourceUrl": first(page, "canonical_url", "url") or entity.get("canonical_url"),
        })

    if not records:
        raise RuntimeError(
            "The API returned no records with a recognised numeric game item ID. "
            "Inspect the current API schema before changing the field mapping."
        )

    records.sort(key=lambda item: item["id"])
    OUT.parent.mkdir(parents=True, exist_ok=True)
    payload = {
        "schemaVersion": 1,
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "source": "Old School RuneScape Wiki via OSRS Index",
        "sourceUrl": "https://osrsindex.com/developers",
        "sourceLicense": "CC BY-NC-SA 3.0",
        "itemCount": len(records),
        "items": records,
    }
    OUT.write_text(json.dumps(payload, ensure_ascii=False, separators=(",", ":")) + "\n", encoding="utf-8")
    print(f"Wrote {len(records)} item records to {OUT}")


if __name__ == "__main__":
    main()
