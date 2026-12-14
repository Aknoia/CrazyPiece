"""Saves the hand edits made in game to the generated chapters into manual_edits.json.

Usage:
    python extract_manual_edits.py <entity_ids.txt> <structures.txt> <FTB Quests "quests" folder>

The chapters are built in memory exactly as gen_quests.py would (without manual_edits.json), then compared with the
cp_*.snbt files in the quests folder: for each quest whose position or dependencies differ, the values found in
the folder are written to manual_edits.json, and gen_quests.py puts them back on every run. Run it every time the
quests were edited by hand, before generating again. Other hand edits (titles, tasks, rewards) are only listed:
they must be moved into arcs.py.
"""
import json
import os
import re
import sys

import gen_quests as g
from arcs import ARCS

TOKEN = re.compile(r'\s*(?:(\{|\}|\[|\]|:|,)|"((?:[^"\\]|\\.)*)"|([^\s{}\[\]:,"]+))', re.S)


def tokenize(s):
    pos, out = 0, []
    while True:
        m = TOKEN.match(s, pos)
        if not m or m.end() == pos:
            return out
        pos = m.end()
        if m.group(1):
            out.append(("p", m.group(1)))
        elif m.group(2) is not None:
            out.append(("s", m.group(2).replace('\\"', '"').replace("\\\\", "\\")))
        else:
            out.append(("w", m.group(3)))


def scalar(w):
    if w in ("true", "false"):
        return w == "true"
    m = re.fullmatch(r"(-?\d+(?:\.\d+)?)([dDfFLlbBsS]?)", w)
    if m:
        v = float(m.group(1))
        return int(v) if v.is_integer() else v
    return w


def parse(tokens, i=0):
    kind, v = tokens[i]
    if (kind, v) == ("p", "{"):
        obj, i = {}, i + 1
        while tokens[i] != ("p", "}"):
            if tokens[i] == ("p", ","):
                i += 1
                continue
            key = tokens[i][1]
            val, i = parse(tokens, i + 2)
            obj[key] = val
        return obj, i + 1
    if (kind, v) == ("p", "["):
        arr, i = [], i + 1
        while tokens[i] != ("p", "]"):
            if tokens[i] == ("p", ","):
                i += 1
                continue
            val, i = parse(tokens, i)
            arr.append(val)
        return arr, i + 1
    return (v if kind == "s" else scalar(v)), i + 1


def load(path):
    with open(path, encoding="utf-8") as f:
        return parse(tokenize(f.read()))[0]


def raw_quest(text, qid):
    """The SNBT text of the quest object whose own "id" is qid, braces included."""
    stack, i, n = [], 0, len(text)
    target = 'id: "%s"' % qid
    while i < n:
        c = text[i]
        if c == '"':
            if text.startswith(target, i - 4) and stack:
                start = stack[-1]
                depth, j = 0, start
                while j < n:
                    if text[j] == '"':
                        j += 1
                        while text[j] != '"':
                            j += 2 if text[j] == "\\" else 1
                    elif text[j] == "{":
                        depth += 1
                    elif text[j] == "}":
                        depth -= 1
                        if depth == 0:
                            return text[start:j + 1]
                    j += 1
            i += 1
            while text[i] != '"':
                i += 2 if text[i] == "\\" else 1
        elif c == "{":
            stack.append(i)
        elif c == "}":
            stack.pop()
        i += 1
    raise ValueError("quest non trovata: " + qid)


def main():
    entities = g.load_ids(sys.argv[1])
    structures = g.load_ids(sys.argv[2])
    chapters_dir = os.path.join(sys.argv[3], "chapters")

    errors = []
    groups, group_of = g.build_groups(entities, errors)
    ctx = g.Ctx(entities, structures, groups, group_of, errors)
    ctx.manual = {}  # compare with the plain generated chapters
    built = {arc["file"]: g.build_chapter(i, arc, ctx) for i, arc in enumerate(ARCS)}

    edits, others, extra = {}, [], {}
    for name, chapter in built.items():
        path = os.path.join(chapters_dir, name + ".snbt")
        if not os.path.isfile(path):
            continue
        with open(path, encoding="utf-8") as f:
            text = f.read()
        live = {q["id"]: q for q in parse(tokenize(text))[0].get("quests", [])}
        for quest in chapter["quests"]:
            key = ctx.key_of[quest["id"]]
            got = live.get(quest["id"])
            if got is None:
                others.append(f"{key}: quest tolta a mano")
                continue
            edit = {}
            for axis in ("x", "y"):
                if float(got.get(axis, 0)) != float(quest[axis]):
                    edit[axis] = got.get(axis, 0)
            want, have = quest.get("dependencies", []), got.get("dependencies", [])
            if want != have:
                edit["dependencies"] = [ctx.key_of.get(d, d) for d in have]
            if edit:
                edits[key] = edit
            if got.get("title") != quest["title"]:
                others.append(f"{key}: titolo cambiato in {got.get('title')!r}")
        known = {q["id"] for q in chapter["quests"]}
        for qid, q in live.items():
            if qid not in known:
                # Quest added by hand: kept as it is (same id, same text) by gen_quests.py
                extra.setdefault(name, []).append(raw_quest(text, qid))
                print(f"  quest aggiunta a mano tenuta così com'è: {name} {qid}")

    extra_ids = {re.search(r'\bid: "([0-9A-F]+)"', t).group(1) for ts in extra.values() for t in ts}
    unknown = [d for e in edits.values() for d in e.get("dependencies", [])
               if "/" not in d and d not in extra_ids]
    out = dict(sorted(edits.items()))
    if extra:
        out["_extra"] = extra
    with open(g.MANUAL_EDITS, "w", encoding="utf-8", newline="\n") as f:
        json.dump(out, f, indent=2, ensure_ascii=False)
        f.write("\n")
    print(f"{len(edits)} quest con modifiche a mano salvate in {g.MANUAL_EDITS}")
    for d in unknown:
        print("  ATTENZIONE: dipendenza verso una quest non generata:", d)
    for o in others:
        print("  DA PORTARE IN arcs.py:", o)


if __name__ == "__main__":
    main()
