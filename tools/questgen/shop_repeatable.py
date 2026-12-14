import re, sys
src, dst = sys.argv[1], sys.argv[2]
t = open(src, encoding="utf-8").read()
# quest blocks are at 2 tabs inside "quests: ["
parts = re.split(r'(\n\t\t\{\n)', t)
out = [parts[0]]
changed_rep = changed_cons = 0
for i in range(1, len(parts), 2):
    sep, body = parts[i], parts[i + 1]
    if not re.search(r"^\t\t\tcan_repeat: true$", body, flags=re.M):
        body = "\t\t\tcan_repeat: true\n" + body
        changed_rep += 1
    # item tasks: add consume_items before "count:" / "id:" lines of a task of type item
    def fix_task(m):
        global changed_cons
        task = m.group(0)
        if 'type: "item"' in task and "consume_items" not in task:
            changed_cons += 1
            task = task.replace("{\n\t\t\t\t", "{\n\t\t\t\tconsume_items: true\n\t\t\t\t", 1)
        return task
    body = re.sub(r'tasks: \[\{\n.*?\n\t\t\t\}\]', fix_task, body, flags=re.S)
    out.append(sep + body)
open(dst, "w", encoding="utf-8", newline="\n").write("".join(out))
print("can_repeat aggiunti:", changed_rep, "consume_items aggiunti:", changed_cons)


# Note: in 'Spade Mine Piece' the item shown had Count 768; the price is 64 (federico, 2026-12-12), fixed by hand in the output.
