"""Generates the FTB Quests chapters of the Crazy Piece questline (docs/questline.md).

Usage (from any folder):
    python gen_quests.py <entity_ids.txt> <structures.txt> <output_dir> <mod resources dir> [existing chapter_groups.snbt]

- entity_ids.txt / structures.txt: lists of valid ids ("namespace:path" at the start of each line, optionally
  followed by " = Display name"), extracted from the mod jars. Every kill/structure task is checked against them:
  an unknown id stops the generation.
- output_dir: FTB Quests' "quests" folder; receives chapters/cp_*.snbt and chapter_groups.snbt.
- manual_edits.json (next to this script, optional): positions and dependencies changed by hand in game, put
  back on every run. Refresh it with extract_manual_edits.py after editing the quests in game.
- mod resources dir (CrazyPiece/src/main/resources): receives the "kill any version" entity tags and hidden
  advancements (data/crazypiece/tags/entity_types/quest/, data/crazypiece/advancements/quest/). The generator owns
  those two folders: files there that are no longer used are deleted.

The quest ids are derived from a hash of "arc key + quest key", so running the script again keeps the same ids
(and the players' progress) as long as the keys in arcs.py do not change.
"""
import hashlib
import json
import os
import sys

from arcs import ALIASES, ARCS, GROUP_TITLE

MODID = "crazypiece"

EMERALDS = {"boss": 16, "mini": 8, "trama": 4, "haki": 4, "daily": 2, "duel": 8, "event": 4}
SHARE = {"boss": 0.40, "mini": 0.30, "trama": 0.20, "daily": 0.10}


def hid(*parts):
    """Stable 16-digit uppercase hex id (FTB Quests ids are 64-bit)."""
    h = hashlib.sha1(("crazypiece-questline:" + "/".join(parts)).encode("utf-8")).hexdigest()
    # Positive 63-bit value like the ids FTB generates (none of the existing ones has the top bit set); never 0
    value = (int(h[:16], 16) & 0x7FFFFFFFFFFFFFFF) or 1
    return "%016X" % value


def nice(n):
    """Rounds a bounty to 2 significant digits (e.g. 1234567 -> 1200000)."""
    if n <= 0:
        return 0
    digits = len(str(int(n)))
    step = 10 ** max(0, digits - 2)
    return max(step, int(round(n / step)) * step)


def fmt_bounty(n):
    if n >= 1_000_000_000:
        v = n / 1_000_000_000
        return (f"{v:.2f}".rstrip("0").rstrip(".")).replace(".", ",") + "B"
    if n >= 1_000_000:
        v = n / 1_000_000
        return (f"{v:.1f}".rstrip("0").rstrip(".")).replace(".", ",") + "M"
    return f"{n:,}".replace(",", ".")


# ---------------------------------------------------------------- SNBT writer

def snbt(value, indent=0):
    tab = "\t" * indent
    if isinstance(value, Raw):
        return value.text
    if isinstance(value, bool):
        return "true" if value else "false"
    if isinstance(value, float):
        return repr(value) + "d"
    if isinstance(value, int):
        return str(value)
    if isinstance(value, str):
        return '"' + value.replace("\\", "\\\\").replace('"', '\\"') + '"'
    if isinstance(value, list):
        if not value:
            return "[ ]"
        if all(isinstance(v, str) for v in value) and len(value) == 1:
            return "[" + snbt(value[0]) + "]"
        inner = "\n".join("\t" * (indent + 1) + snbt(v, indent + 1) for v in value)
        return "[\n" + inner + "\n" + tab + "]"
    if isinstance(value, dict):
        if not value:
            return "{ }"
        lines = []
        for k in sorted(value):
            lines.append("\t" * (indent + 1) + k + ": " + snbt(value[k], indent + 1))
        return "{\n" + "\n".join(lines) + "\n" + tab + "}"
    raise TypeError(type(value))


class Raw:
    def __init__(self, text):
        self.text = text


def long_(n):
    return Raw(f"{n}L")


# ---------------------------------------------------------------- generation

def load_ids(path):
    """id -> display name (the id itself when the line has no name)."""
    ids = {}
    with open(path, encoding="utf-8", errors="replace") as f:
        for line in f:
            line = line.strip().lstrip("﻿")
            if line:
                key, _, name = line.partition(" = ")
                ids[key.split(" ")[0]] = name.strip() or key
    return ids


def build_groups(entities, errors):
    """entity id -> group name, for characters that exist in more than one mod."""
    by_path = {}
    for eid in entities:
        ns, _, path = eid.partition(":")
        if ns != "minecraft":
            by_path.setdefault(path, []).append(eid)
    groups = {path: sorted(ids) for path, ids in by_path.items() if len(ids) > 1}
    for name, ids in ALIASES.items():
        for eid in ids:
            if eid not in entities:
                errors.append(f"ALIASES[{name}]: entity sconosciuta {eid}")
        # an alias swallows the automatic groups of its members
        for eid in ids:
            groups.pop(eid.partition(":")[2], None)
        merged = set(ids)
        for eid in ids:
            merged.update(by_path.get(eid.partition(":")[2], []))
        groups[name] = sorted(merged)
    group_of = {}
    for name, ids in groups.items():
        for eid in ids:
            group_of[eid] = name
    return groups, group_of


class Ctx:
    def __init__(self, entities, structures, groups, group_of, errors):
        self.entities = entities
        self.structures = structures
        self.groups = groups
        self.group_of = group_of
        self.errors = errors
        self.used_groups = set()
        self.warnings = []
        # quest id -> "arc/quest", for every quest of every arc (manual edits refer to quests this way)
        self.key_of = {hid(a["key"], q["k"]): a["key"] + "/" + q["k"] for a in ARCS for q in a["quests"]}
        self.manual = load_manual_edits()


MANUAL_EDITS = os.path.join(os.path.dirname(os.path.abspath(__file__)), "manual_edits.json")


def load_manual_edits():
    """Positions and dependencies federico changed by hand in game (written by extract_manual_edits.py)."""
    if not os.path.isfile(MANUAL_EDITS):
        return {}
    with open(MANUAL_EDITS, encoding="utf-8") as f:
        return json.load(f)


def apply_manual_edits(akey, out_quests, ctx):
    """Puts back x, y and dependencies of the quests edited by hand. Dependencies are "arc/quest" references."""
    for quest in out_quests:
        key = ctx.key_of.get(quest["id"])
        edit = ctx.manual.get(key) if key else None
        if not edit:
            continue
        if "x" in edit:
            quest["x"] = float(edit["x"])
        if "y" in edit:
            quest["y"] = float(edit["y"])
        if "dependencies" in edit:
            deps = []
            for ref in edit["dependencies"]:
                if "/" in ref:
                    a, k = ref.split("/", 1)
                    deps.append(hid(a, k))
                else:
                    deps.append(ref)  # id of a quest added by hand (kept in "_extra")
            if deps:
                quest["dependencies"] = deps
            else:
                quest.pop("dependencies", None)


LAST_CAP_CHAPTER = 19
# Final boss of an arc: its last "boss" quest, unless named here (Marineford: the admirals, not Garp)
FINAL_BOSS = {"a10": "admiral"}


def final_boss(arc):
    if arc["key"] in FINAL_BOSS:
        return FINAL_BOSS[arc["key"]]
    bosses = [q["k"] for q in arc["quests"] if q["role"] == "boss"]
    return bosses[-1] if bosses else None


def build_chapter(index, arc, ctx):
    entities, structures, errors = ctx.entities, ctx.structures, ctx.errors
    akey = arc["key"]
    quests = arc["quests"]

    # bounty per role
    counts = {}
    for q in quests:
        counts[q["role"]] = counts.get(q["role"], 0) + q.get("weight", 1)
    total = arc["bounty"]
    per_role = {}
    for role, share in SHARE.items():
        n = counts.get(role, 0)
        if n == 0:
            continue
        if role == "daily":
            per_role[role] = nice(total * share / 7)  # about one week of dailies
        else:
            per_role[role] = nice(total * share / n)
    # haki quests take the trama share if there is no trama quest
    per_role.setdefault("haki", per_role.get("trama", 0))

    rows = {}
    out_quests = []
    keys = {q["k"] for q in quests}
    quest_groups = {}  # quest key -> groups of its "any version" tasks
    for q in quests:
        col = q.get("col", 0)
        row = rows.get(col, 0)
        rows[col] = row + 1
        row = q.get("row", row)
        qid = hid(akey, q["k"])
        tasks = []
        for i, t in enumerate(q["tasks"]):
            kind = t[0]
            tid = hid(akey, q["k"], "task", str(i))
            if kind == "kill":
                if t[1] not in entities:
                    errors.append(f"{akey}/{q['k']}: entity sconosciuta {t[1]}")
                group = ctx.group_of.get(t[1])
                # An advancement is earned once per kill, so only single kills of non-repeatable quests
                if group and t[2] == 1 and q["role"] != "daily":
                    ctx.used_groups.add(group)
                    quest_groups.setdefault(q["k"], set()).add(group)
                    tasks.append({
                        "id": tid,
                        "type": "advancement",
                        "advancement": f"{MODID}:quest/kill_{group}",
                        "criterion": "",
                        "title": f"Sconfiggi {entities.get(t[1], t[1])} (qualsiasi mod)",
                    })
                else:
                    tasks.append({"id": tid, "type": "kill", "entity": t[1], "value": long_(t[2])})
            elif kind == "structure":
                if t[1] not in structures:
                    errors.append(f"{akey}/{q['k']}: struttura sconosciuta {t[1]}")
                task = {"id": tid, "type": "structure", "structure": t[1]}
                if len(t) > 2:
                    task["title"] = t[2]
                tasks.append(task)
            elif kind == "adv":
                task = {"id": tid, "type": "advancement", "advancement": t[1], "criterion": ""}
                if len(t) > 2:
                    task["title"] = t[2]
                tasks.append(task)
            elif kind == "dim":
                task = {"id": tid, "type": "dimension", "dimension": t[1]}
                if len(t) > 2:
                    task["title"] = t[2]
                tasks.append(task)
            elif kind == "biome":
                task = {"id": tid, "type": "biome", "biome": t[1]}
                if len(t) > 2:
                    task["title"] = t[2]
                tasks.append(task)
            elif kind == "check":
                tasks.append({"id": tid, "type": "checkmark", "title": t[1]})
            else:
                raise ValueError(kind)

        rewards = []
        role = q["role"]
        weight = q.get("weight", 1)
        bounty = q.get("bounty", per_role.get(role, 0) * weight)
        if bounty:
            rewards.append({
                "id": hid(akey, q["k"], "bounty"),
                "type": "command",
                "title": "Taglia +" + fmt_bounty(bounty) + " Berry",
                "command": f"/onepiecemod bounty add {bounty} {{p}}",
                "elevate_perms": True,
                "silent": True,
            })
        # Beating a chapter's final boss opens the next chapter's bounty cap (stats/BountyCaps)
        if arc["key"].startswith("a") and q["k"] == final_boss(arc) and index + 2 <= LAST_CAP_CHAPTER:
            rewards.append({
                "id": hid(akey, q["k"], "chapter"),
                "type": "command",
                "title": "Tetto di taglia: capitolo " + str(index + 2),
                "command": f"/onepiecemod bounty chapter reach {index + 2} {{p}}",
                "elevate_perms": True,
                "silent": True,
            })
        em = EMERALDS.get(role, 0) * weight
        if em:
            rewards.append({
                "id": hid(akey, q["k"], "emerald"),
                "type": "item",
                "item": "minecraft:emerald",
                "count": em,
            })
        for item, count in q.get("items", []):
            rewards.append({
                "id": hid(akey, q["k"], "item", item),
                "type": "item",
                "item": item,
                "count": count,
            })

        quest = {
            "id": qid,
            "title": q["t"],
            "x": float(col * 1.5),
            "y": float(row * 1.5),
            "tasks": tasks,
            "rewards": rewards,
        }
        desc = list(q.get("d", []))
        if q.get("note"):
            desc += ["", "&7" + q["note"]]
        if desc:
            quest["description"] = desc
        if q.get("sub"):
            quest["subtitle"] = q["sub"]
        deps = q.get("deps")
        if deps is None:
            deps = []
        for d in deps:
            if d not in keys:
                errors.append(f"{akey}/{q['k']}: dipendenza sconosciuta {d}")
        if deps:
            quest["dependencies"] = [hid(akey, d) for d in deps]
        if role == "daily":
            quest["can_repeat"] = True
        if role in ("duel", "event") or q.get("optional"):
            quest["optional"] = True
        shape = {"boss": "gear", "daily": "rsquare", "duel": "diamond", "haki": "pentagon"}.get(role)
        if q.get("shape"):
            shape = q["shape"]
        if shape:
            quest["shape"] = shape
        if role == "boss":
            quest["size"] = 1.5
        out_quests.append(quest)

    # A quest that opens right after another one on the same character would be completed by the same kill
    # (the advancement stays earned for a moment): forbid it
    for q in quests:
        for d in q.get("deps") or []:
            shared = quest_groups.get(q["k"], set()) & quest_groups.get(d, set())
            if shared:
                errors.append(f"{akey}/{q['k']}: stesso personaggio della quest precedente {d} ({', '.join(sorted(shared))})")

    apply_manual_edits(akey, out_quests, ctx)
    # quests added by hand in game: copied back verbatim (same id, so progress is kept)
    out_quests.extend(Raw(text) for text in ctx.manual.get("_extra", {}).get(arc["file"], []))

    chapter = {
        "default_hide_dependency_lines": False,
        "default_quest_shape": "",
        "filename": arc["file"],
        "group": hid("group"),
        "icon": arc.get("icon", "minecraft:map"),
        "id": hid(akey),
        "order_index": index,
        "quest_links": [],
        "quests": out_quests,
        "title": arc["title"],
    }
    if arc.get("sub"):
        chapter["subtitle"] = [arc["sub"]]  # chapters keep the subtitle as a list of lines
    return chapter


def write_json(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, indent=2, ensure_ascii=False)
        f.write("\n")


def write_mod_resources(res_dir, ctx):
    """Entity tag + hidden advancement for every "kill any version" group used by the quests."""
    tag_dir = os.path.join(res_dir, "data", MODID, "tags", "entity_types", "quest")
    adv_dir = os.path.join(res_dir, "data", MODID, "advancements", "quest")
    wanted_tags, wanted_advs = set(), set()
    for group in sorted(ctx.used_groups):
        tag_file = group + ".json"
        adv_file = "kill_" + group + ".json"
        wanted_tags.add(tag_file)
        wanted_advs.add(adv_file)
        # required: false, so a missing mod does not break the tag
        write_json(os.path.join(tag_dir, tag_file), {
            "replace": False,
            "values": [{"id": eid, "required": False} for eid in ctx.groups[group]],
        })
        # No "display": hidden, no toast, no chat message
        write_json(os.path.join(adv_dir, adv_file), {
            "criteria": {
                "kill": {
                    "trigger": "minecraft:player_killed_entity",
                    "conditions": {"entity": {"type": f"#{MODID}:quest/{group}"}},
                }
            },
            "requirements": [["kill"]],
        })
    for folder, wanted in ((tag_dir, wanted_tags), (adv_dir, wanted_advs)):
        if os.path.isdir(folder):
            for name in os.listdir(folder):
                if name.endswith(".json") and name not in wanted:
                    os.remove(os.path.join(folder, name))


def main():
    if len(sys.argv) < 5:
        print(__doc__)
        sys.exit(2)
    entities = load_ids(sys.argv[1])
    structures = load_ids(sys.argv[2])
    out = sys.argv[3]
    res_dir = sys.argv[4]
    # out is FTB Quests' "quests" folder (chapters/ and chapter_groups.snbt inside it)
    chapters_dir = os.path.join(out, "chapters")
    os.makedirs(chapters_dir, exist_ok=True)

    errors = []
    groups, group_of = build_groups(entities, errors)
    ctx = Ctx(entities, structures, groups, group_of, errors)
    built = []
    for i, arc in enumerate(ARCS):
        built.append(build_chapter(i, arc, ctx))
    if errors:
        print("ERRORI:")
        for e in errors:
            print("  " + e)
        sys.exit(1)

    write_mod_resources(res_dir, ctx)
    for name in os.listdir(chapters_dir):
        if name.startswith("cp_") and name.endswith(".snbt"):
            os.remove(os.path.join(chapters_dir, name))

    for ch in built:
        path = os.path.join(chapters_dir, ch["filename"] + ".snbt")
        with open(path, "w", encoding="utf-8", newline="\n") as f:
            f.write(snbt(ch) + "\n")
    # chapter_groups.snbt: the existing groups (optional 5th argument) plus ours
    group_line = '{ id: "%s", title: "%s" }' % (hid("group"), GROUP_TITLE)
    existing = []
    if len(sys.argv) > 5:
        with open(sys.argv[5], encoding="utf-8") as f:
            for line in f:
                line = line.strip()
                if line.startswith("{ id:") and hid("group") not in line:
                    existing.append(line)
    with open(os.path.join(out, "chapter_groups.snbt"), "w", encoding="utf-8", newline="\n") as f:
        f.write("{\n\tchapter_groups: [\n")
        for line in existing + [group_line]:
            f.write("\t\t" + line + "\n")
        f.write("\t]\n}\n")

    total_q = sum(len(c["quests"]) for c in built)
    print(f"OK: {len(built)} capitoli, {total_q} quest, {len(ctx.used_groups)} personaggi 'qualsiasi mod'")
    for group in sorted(ctx.used_groups):
        print(f"  {group}: {', '.join(groups[group])}")
    for arc in ARCS:
        print(f"  {arc['file']}: {len(arc['quests'])} quest, taglia {fmt_bounty(arc['bounty'])}")


if __name__ == "__main__":
    main()
