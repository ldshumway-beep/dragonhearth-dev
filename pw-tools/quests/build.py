import os, sys, json, shutil, glob, re
sys.path.insert(0, os.path.dirname(__file__))
from snbt import dumps, L, D, hid
import content as C

OUT = sys.argv[1]
qdir = os.path.join(OUT, "config/ftbquests/quests")
if os.path.isdir(qdir):
    shutil.rmtree(qdir)
os.makedirs(os.path.join(qdir, "chapters"))
os.makedirs(os.path.join(qdir, "lang"))
ALL_LANG = {}


def w(path, obj):
    with open(os.path.join(qdir, path), "w", encoding="utf-8", newline="\n") as f:
        f.write(dumps(obj) + "\n")


# ------------------------------------------------------------ data + groups
w("data.snbt", {
    "default_autoclaim_rewards": "disabled",
    "default_consume_items": False,
    "default_quest_disable_jei": False,
    "default_quest_shape": "circle",
    "default_reward_team": False,
    "detection_delay": 20,
    "disable_gui": False,
    "drop_loot_crates": False,
    "emergency_items_cooldown": 300,
    "grid_scale": D(0.5),
    "icon": {"id": "bookofdragons:book_of_dragons"},
    "lock_message": "",
    "loot_crate_no_drop": {"boss": 0, "monster": 600, "passive": 4000},
    "pause_game": False,
    "progression_mode": "flexible",
    "show_lock_icons": True,
    "version": 13,
})
gid = {k: hid("group", k) for k, _ in C.GROUPS}
w("chapter_groups.snbt", {"chapter_groups": [{"id": gid[k]} for k, _ in C.GROUPS]})
ALL_LANG.update({f"chapter_group.{gid[k]}.title": t for k, t in C.GROUPS})
ALL_LANG["file.0000000000000001.title"] = "Dragonhearth"

chap_lang = {}
used = {"advancement": [], "item": [], "kill": [], "dimension": [], "structure": []}

for ci, ch in enumerate(C.CHAPTERS):
    cid = hid("chapter", ch["k"])
    chap_lang[f"chapter.{cid}.title"] = ch["t"]
    if ch.get("sub"):
        chap_lang[f"chapter.{cid}.chapter_subtitle"] = [ch["sub"]]
    qids = {q["k"]: hid("quest", ch["k"], q["k"]) for q in ch["q"]}
    # layout
    depth = {}
    for q in ch["q"]:
        for dkey in q["dep"]:
            assert dkey in qids, (ch["k"], q["k"], dkey)
        depth[q["k"]] = 0 if not q["dep"] else 1 + max(depth[d] for d in q["dep"])
    nexty = {}
    pos = {}
    for q in ch["q"]:
        dpt = depth[q["k"]]
        py = max([pos[d][1] for d in q["dep"]], default=0.0)
        y = max(py, nexty.get(dpt, -1e9))
        pos[q["k"]] = (dpt * 2.25, y)
        nexty[dpt] = y + 1.75
        # keep columns to the right from sliding above parents
    lang = {}
    quests = []
    for q in ch["q"]:
        qid = qids[q["k"]]
        lang[f"quest.{qid}.title"] = q["t"]
        if q["s"]:
            lang[f"quest.{qid}.quest_subtitle"] = q["s"]
        if q["d"]:
            lang[f"quest.{qid}.quest_desc"] = q["d"]
        tasks = []
        for ti, t in enumerate(q["tasks"]):
            tid = hid("task", ch["k"], q["k"], str(ti))
            kind = t[0]
            if kind == "advancement":
                tasks.append({"id": tid, "type": "advancement", "advancement": t[1], "criterion": ""})
                used["advancement"].append(t[1])
            elif kind == "item":
                td = {"id": tid, "type": "item", "item": {"count": 1, "id": t[1]}}
                if t[2] > 1:
                    td["count"] = L(t[2])
                tasks.append(td)
                used["item"].append(t[1])
            elif kind == "kill":
                tasks.append({"id": tid, "type": "kill", "entity": t[1], "value": L(t[2])})
                used["kill"].append(t[1])
            elif kind == "dimension":
                tasks.append({"id": tid, "type": "dimension", "dimension": t[1]})
                used["dimension"].append(t[1])
            elif kind == "structure":
                tasks.append({"id": tid, "type": "structure", "structure": t[1]})
                used["structure"].append(t[1])
            elif kind == "checkmark":
                tasks.append({"id": tid, "type": "checkmark"})
            title = t[-1]
            if title:
                lang[f"task.{tid}.title"] = title
        rewards = []
        for ri, r in enumerate(q["rew"]):
            rid = hid("reward", ch["k"], q["k"], str(ri))
            if r[0] == "xp_levels":
                rewards.append({"id": rid, "type": "xp_levels", "xp_levels": r[1]})
            else:
                rd = {"id": rid, "type": "item", "item": {"count": 1, "id": r[1]}}
                if r[2] > 1:
                    rd["count"] = r[2]
                rewards.append(rd)
                used["item"].append(r[1])
        qd = {"id": qid, "tasks": tasks, "rewards": rewards, "x": D(pos[q["k"]][0]), "y": D(pos[q["k"]][1])}
        if q["dep"]:
            qd["dependencies"] = [qids[d] for d in q["dep"]]
        if q["icon"]:
            qd["icon"] = {"id": q["icon"]}
            used["item"].append(q["icon"])
        if q["big"]:
            qd["size"] = D(1.5)
            qd["shape"] = "hexagon"
        quests.append(qd)
    w(f"chapters/{ch['k']}.snbt", {
        "default_hide_dependency_lines": False,
        "default_quest_shape": "",
        "filename": ch["k"],
        "group": gid[ch["g"]],
        "icon": {"id": ch["icon"]},
        "id": cid,
        "order_index": ci,
        "quest_links": [],
        "quests": quests,
    })
    used["item"].append(ch["icon"])
    ALL_LANG.update(lang)

ALL_LANG.update(chap_lang)
w("lang/en_us.snbt", ALL_LANG)
json.dump({k: sorted(set(v)) for k, v in used.items()}, open("/tmp/ids/used.json", "w"), indent=1)
print("chapters:", len(C.CHAPTERS), "quests:", sum(len(c["q"]) for c in C.CHAPTERS))
