"""Draws Rimehold's original textures and writes its simple JSON assets. Run: python3 tools/make_assets.py"""
import json
import random
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent / "src/main/resources"
ASSETS = ROOT / "assets/rimehold"
DATA = ROOT / "data"
rng = random.Random(41)


def js(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, indent=2) + "\n")


def save(img, name):
    path = ASSETS / "textures" / f"{name}.png"
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def shade(c, d):
    return tuple(max(0, min(255, v + d)) for v in c[:3]) + (255,)


def rect(img, x, y, w, h, color, noise=8):
    for i in range(x, x + w):
        for j in range(y, y + h):
            img.putpixel((i, j), shade(color, rng.randint(-noise, noise)))


# --- characters: 64x64, standard humanoid layout -------------------------------------------
def person(name, skin, hair, top, legs, boots, eyes, belt, beard=None, hood=None, trim=None, ribs=False, crown=None):
    im = Image.new("RGBA", (64, 64))
    rect(im, 0, 0, 32, 16, skin)
    rect(im, 8, 0, 8, 8, hair)
    rect(im, 0, 8, 8, 5, hair)
    rect(im, 16, 8, 8, 5, hair)
    rect(im, 24, 8, 8, 7, hair)
    rect(im, 8, 8, 8, 2, hair)
    for ex in (9, 13):
        im.putpixel((ex, 12), (235, 235, 235, 255) if not ribs else shade(eyes, -60))
        im.putpixel((ex + 1, 12), shade(eyes, 0))
    rect(im, 11, 13, 2, 1, shade(skin, -18), 2)
    rect(im, 10, 14, 4, 1, shade(skin, -45), 3)
    if beard:
        rect(im, 8, 14, 8, 2, beard)
        rect(im, 10, 14, 4, 1, shade(skin, -50), 3)
    rect(im, 16, 16, 24, 16, top)
    rect(im, 16, 28, 24, 1, belt, 4)
    rect(im, 40, 16, 16, 16, top)
    rect(im, 40, 28, 16, 4, skin)
    rect(im, 0, 16, 16, 16, legs)
    rect(im, 0, 28, 16, 4, boots)
    if trim:
        rect(im, 23, 20, 2, 8, trim, 4)
        rect(im, 40, 26, 16, 1, trim, 4)
        rect(im, 16, 20, 24, 1, trim, 4)
    if ribs:
        for y in (21, 23, 25):
            rect(im, 21, y, 6, 1, shade(skin, 25), 5)
        for _ in range(60):
            im.putpixel((rng.randrange(0, 56), rng.randrange(17, 32)), shade((150, 190, 205), rng.randint(-15, 15)))
    if hood:
        rect(im, 40, 0, 8, 8, hood)
        for x in (32, 48, 56):
            rect(im, x, 8, 8, 8, hood)
        rect(im, 40, 8, 8, 2, hood)
        rect(im, 40, 10, 1, 6, hood)
        rect(im, 47, 10, 1, 6, hood)
    if crown:
        for x in range(32, 64):
            for y in (8, 9):
                im.putpixel((x, y), shade(crown, rng.randint(-12, 12)))
            if x % 3 == 0:
                im.putpixel((x, 10), shade(crown, -30))
    save(im, f"entity/{name}")


person("draugr", (92, 104, 100), (62, 66, 62), (70, 58, 46), (58, 50, 44), (44, 40, 38), (120, 225, 240), (96, 84, 52), ribs=True)
person("quiet_king", (108, 124, 132), (196, 206, 210), (44, 54, 78), (38, 42, 56), (30, 32, 40), (150, 240, 255), (170, 150, 90),
       beard=(200, 210, 214), trim=(150, 132, 78), ribs=True, crown=(120, 190, 215))
person("bandit", (198, 152, 120), (74, 50, 34), (92, 70, 48), (64, 56, 48), (44, 34, 28), (70, 90, 60), (40, 30, 24), hood=(72, 58, 46))
person("bandit_captain", (186, 140, 110), (122, 44, 28), (104, 36, 34), (52, 46, 44), (34, 28, 26), (90, 60, 40), (150, 120, 60),
       beard=(130, 50, 30), trim=(150, 120, 60))
person("warden", (170, 122, 92), (40, 34, 34), (58, 78, 92), (62, 62, 68), (40, 36, 34), (70, 110, 130), (110, 96, 70), hood=(48, 64, 78), trim=(150, 165, 172))
person("reeve", (214, 176, 150), (190, 188, 182), (84, 48, 74), (56, 48, 52), (40, 34, 32), (90, 90, 110), (170, 140, 70), trim=(176, 146, 80))
person("smith", (146, 98, 70), (34, 28, 26), (112, 84, 56), (58, 52, 50), (38, 32, 30), (80, 60, 40), (50, 40, 34), beard=(40, 32, 30))
person("keeper", (222, 180, 150), (150, 86, 40), (74, 104, 72), (92, 74, 58), (52, 42, 36), (70, 120, 80), (200, 190, 170), trim=(214, 206, 186))

# --- items and ore ---------------------------------------------------------------------------
STEEL = (150, 190, 208)


def blade(name, metal, grip, guard, length, width, gem=None):
    im = Image.new("RGBA", (16, 16))

    def dot(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16:
            im.putpixel((x, y), c)

    start = 15 - length
    for i in range(length - 4):
        x, y = 15 - i, i
        for w in range(width):
            dot(x - w, y, shade(metal, 35 - w * 26))
            dot(x, y + w + 1, shade(metal, -20 - w * 20))
    gx, gy = start + 4, 11 - start
    for k in range(-2, 3):
        dot(gx + k, gy + k, shade(guard, k * 8))
    for i in range(1, 5):
        dot(gx - i, gy + i, shade(grip, 10 if i % 2 else -15))
    if gem:
        dot(gx, gy, gem + (255,))
    save(im, f"item/{name}")


blade("rimesteel_sword", STEEL, (84, 60, 44), (92, 104, 116), 14, 1)
blade("rimesteel_greatsword", STEEL, (62, 50, 46), (78, 88, 102), 15, 3)
blade("barrow_blade", (118, 128, 118), (70, 62, 50), (120, 104, 60), 14, 2)
blade("quiet_kings_oath", (120, 206, 232), (44, 46, 66), (176, 152, 88), 15, 2, gem=(236, 250, 255))

axe = Image.new("RGBA", (16, 16))
for i in range(12):
    axe.putpixel((2 + i, 14 - i), shade((96, 68, 46), 10 if i % 3 else -12))
for y, (a, b) in enumerate([(9, 11), (7, 12), (5, 11), (5, 10), (5, 9), (6, 8)], start=1):
    for x in range(a, b + 1):
        axe.putpixel((x, y), shade(STEEL, 40 if x == a else rng.randint(-20, 5)))
save(axe, "item/rimesteel_war_axe")

ingot = Image.new("RGBA", (16, 16))
for y in range(5, 12):
    off = (11 - y) // 2
    for x in range(1 + off, 12 + off):
        ingot.putpixel((x, y), shade(STEEL, 38 if y == 5 else -40 if y == 11 or x == 11 + off else rng.randint(-8, 8)))
save(ingot, "item/rimesteel_ingot")

raw = Image.new("RGBA", (16, 16))
for x in range(16):
    for y in range(16):
        if ((x - 7.5) / 6) ** 2 + ((y - 8.5) / 5) ** 2 < 1 - rng.random() * 0.18:
            raw.putpixel((x, y), shade(STEEL if rng.random() < 0.55 else (104, 104, 110), rng.randint(-24, 24)))
save(raw, "item/raw_rimesteel")

ore = Image.new("RGBA", (16, 16))
rect(ore, 0, 0, 16, 16, (124, 125, 128), 9)
for cx, cy in ((3, 3), (11, 2), (7, 8), (13, 10), (3, 12), (9, 14)):
    for dx, dy in ((0, 0), (1, 0), (0, 1), (-1, 1), (1, -1)):
        ore.putpixel(((cx + dx) % 16, (cy + dy) % 16), shade(STEEL, 45 if dx == dy == 0 else rng.randint(-15, 15)))
save(ore, "block/rimesteel_ore")

# --- models, names -----------------------------------------------------------------------------
names = {
    "raw_rimesteel": "Raw Rimesteel", "rimesteel_ingot": "Rimesteel Ingot", "rimesteel_sword": "Rimesteel Sword",
    "rimesteel_greatsword": "Rimesteel Greatsword", "rimesteel_war_axe": "Rimesteel War Axe",
    "barrow_blade": "Barrow Blade", "quiet_kings_oath": "The Quiet King's Oath",
}
for item in names:
    parent = "generated" if item in ("raw_rimesteel", "rimesteel_ingot") else "handheld"
    js(ASSETS / f"models/item/{item}.json", {"parent": f"minecraft:item/{parent}", "textures": {"layer0": f"rimehold:item/{item}"}})
js(ASSETS / "models/block/rimesteel_ore.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "rimehold:block/rimesteel_ore"}})
js(ASSETS / "models/item/rimesteel_ore.json", {"parent": "rimehold:block/rimesteel_ore"})
js(ASSETS / "blockstates/rimesteel_ore.json", {"variants": {"": {"model": "rimehold:block/rimesteel_ore"}}})
lang = {f"item.rimehold.{k}": v for k, v in names.items()}
lang.update({
    "block.rimehold.rimesteel_ore": "Rimesteel Ore", "entity.rimehold.draugr": "Draugr", "entity.rimehold.bandit": "Bandit",
    "entity.rimehold.bandit_captain": "Bandit Captain", "entity.rimehold.quiet_king": "The Quiet King", "entity.rimehold.npc": "Villager of Rimehold",
    "key.categories.rimehold": "Rimehold", "key.rimehold.power_attack": "Power Attack", "key.rimehold.stillness": "Use Stillness",
    "key.rimehold.skills": "Skills", "key.rimehold.journal": "Journal",
})
js(ASSETS / "lang/en_us.json", lang)

# --- recipes, tags, loot ------------------------------------------------------------------------
R = DATA / "rimehold"


def shaped(name, pattern):
    keys = {"#": {"item": "rimehold:rimesteel_ingot"}, "/": {"item": "minecraft:stick"}}
    js(R / f"recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": pattern, "key": keys,
                                   "result": {"id": f"rimehold:{name}", "count": 1}})


shaped("rimesteel_sword", ["#", "#", "/"])
shaped("rimesteel_greatsword", ["###", "###", " / "])
shaped("rimesteel_war_axe", ["##", "#/", " /"])
for kind, time in (("smelting", 200), ("blasting", 100)):
    js(R / f"recipe/{'rimesteel_ingot' if kind == 'smelting' else 'rimesteel_ingot_blasting'}.json", {
        "type": f"minecraft:{kind}", "category": "misc", "ingredient": {"item": "rimehold:raw_rimesteel"},
        "result": {"id": "rimehold:rimesteel_ingot"}, "experience": 0.8, "cookingtime": time})


def tag(path, *values):
    js(DATA / path, {"values": list(values)})


tag("minecraft/tags/block/mineable/pickaxe.json", "rimehold:rimesteel_ore")
tag("minecraft/tags/block/needs_stone_tool.json", "rimehold:rimesteel_ore")
tag("c/tags/block/ores.json", "rimehold:rimesteel_ore")
tag("minecraft/tags/item/swords.json", *(f"rimehold:{n}" for n in ("rimesteel_sword", "rimesteel_greatsword", "barrow_blade", "quiet_kings_oath")))
tag("minecraft/tags/item/axes.json", "rimehold:rimesteel_war_axe")
tag("minecraft/tags/entity_type/undead.json", "rimehold:draugr", "rimehold:quiet_king")


def entry(item, lo=1, hi=1, weight=10):
    e = {"type": "minecraft:item", "name": item, "weight": weight}
    if hi > 1:
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]
    return e


def table(path, kind, *pools):
    js(R / f"loot_table/{path}.json", {"type": f"minecraft:{kind}", "pools": [{"rolls": r, "entries": e} for r, e in pools]})


js(R / "loot_table/blocks/rimesteel_ore.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{
    "type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "name": "rimehold:rimesteel_ore", "conditions": [{
            "condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [
                {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}]},
        {"type": "minecraft:item", "name": "rimehold:raw_rimesteel", "functions": [
            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"},
            {"function": "minecraft:explosion_decay"}]}]}]}]})
steel, raw_id = "rimehold:rimesteel_ingot", "rimehold:raw_rimesteel"
table("chests/mine", "chest", (3, [entry(raw_id, 1, 3), entry("minecraft:torch", 4, 10), entry("minecraft:coal", 2, 6)]), (1, [entry("minecraft:iron_pickaxe")]))
table("chests/village", "chest", (4, [entry("minecraft:bread", 1, 4), entry("minecraft:cooked_mutton", 1, 3), entry("minecraft:emerald", 1, 3, 4)]))
table("chests/bandit", "chest", (4, [entry("minecraft:emerald", 2, 5), entry("minecraft:arrow", 6, 16), entry("minecraft:leather_chestplate"), entry(steel, 1, 2, 6)]), (1, [entry("minecraft:bow")]))
table("chests/barrow", "chest", (3, [entry("minecraft:gold_ingot", 1, 4), entry("minecraft:emerald", 2, 5), entry(steel, 1, 3), entry("rimehold:barrow_blade", weight=5)]))
table("chests/king", "chest", (3, [entry(steel, 3, 6), entry("minecraft:diamond", 1, 3), entry("minecraft:golden_apple", 1, 2)]), (1, [entry("rimehold:rimesteel_greatsword")]))
table("entities/draugr", "entity", (1, [entry("minecraft:bone", 1, 2), entry("minecraft:gold_nugget", 1, 5), entry(raw_id, weight=3)]))
table("entities/bandit", "entity", (1, [entry("minecraft:emerald", 1, 2), entry("minecraft:bread", 1, 2), entry("minecraft:arrow", 2, 5)]))
table("entities/bandit_captain", "entity", (1, [entry("minecraft:emerald", 5, 9)]))
table("entities/quiet_king", "entity", (1, [entry("minecraft:diamond", 2, 4)]))
print("assets written")
