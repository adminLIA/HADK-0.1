#!/usr/bin/env python3
"""Checks that help/metamodel-help.xml describes, in Spanish and English, every
diagram of the editor, every entity and relationship of its palettes, and every type
of the entities view, and that its examples of code (<example profile="AgentSpeak",
"IAF" or "HTML">) have their texts in both languages and their code.

    python3 editor/metamodel/check_help.py        (from the root of the project)

It exits with 1 and lists what is missing, empty or not in the metamodel. Run it
after extend_metamodel.py adds an element.
"""
import os
import re
import sys
import xml.dom.minidom

EDITOR = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
SRC = os.path.join(EDITOR, "src", "ingenias", "editor")
HELP = os.path.join(EDITOR, "help", "metamodel-help.xml")


def allowed(text, method):
    m = re.search(r"public static Vector<String> " + method + r"\(\)\s*\{(.*?)return", text, re.S)
    return re.findall(r'\.add\("([^"]+)"\)', m.group(1)) if m else []


def main():
    diagrams, entities, relationships = set(), set(), set()
    models = os.path.join(SRC, "models")
    for f in sorted(os.listdir(models)):
        if f.endswith("ModelJGraph.java"):
            t = open(os.path.join(models, f), encoding="utf-8", errors="replace").read()
            diagrams.add(f[:-len("ModelJGraph.java")])
            entities.update(allowed(t, "getAllowedEntities"))
            relationships.update(allowed(t, "getAllowedRelationships"))
    tree = open(os.path.join(SRC, "ObjectManager.java"), encoding="utf-8", errors="replace").read()
    for n in set(re.findall(r'DefaultMutableTreeNode\("([A-Za-z_]+)"\)', tree)) - {"SystemObjects"}:
        if os.path.exists(os.path.join(SRC, "entities", n + ".java")):
            entities.add(n)

    doc = xml.dom.minidom.parse(HELP)
    described, problems, examples = {}, [], 0
    for tag in ("diagram", "entity", "relationship"):
        for e in doc.getElementsByTagName(tag):
            name = e.getAttribute("name")
            if name in described:
                problems.append("described twice: " + name)
            described[name] = tag
            for lang in ("es", "en"):
                l = [c for c in e.childNodes if c.nodeName == lang]
                if not l or len(l[0].firstChild.data.strip() if l[0].firstChild else "") < 20:
                    problems.append("no %s text: %s" % (lang, name))
            # the examples of how it is reflected in the code
            for x in [c for c in e.childNodes if c.nodeName == "example"]:
                examples += 1
                profile = x.getAttribute("profile")
                if profile not in ("AgentSpeak", "IAF", "HTML"):
                    problems.append("example of %s with an unknown profile: %s" % (name, profile))
                for lang in ("es", "en"):
                    l = x.getElementsByTagName(lang)
                    if not l or len(l[0].firstChild.data.strip() if l[0].firstChild else "") < 20:
                        problems.append("example %s of %s without %s text" % (profile, name, lang))
                src = x.getElementsByTagName("source")
                if profile != "HTML" and (not src or not src[0].firstChild or not src[0].firstChild.data.strip()):
                    problems.append("example %s of %s without code" % (profile, name))

    for kind, names in (("diagram", diagrams), ("entity", entities), ("relationship", relationships)):
        for n in sorted(names):
            if n not in described:
                problems.append("missing %s: %s" % (kind, n))
            elif described[n] != kind:
                problems.append("%s is a %s, not a %s" % (n, kind, described[n]))
    for n in sorted(set(described) - diagrams - entities - relationships):
        problems.append("not in the metamodel: " + n)

    for p in problems:
        print(p)
    print("%s: %d diagrams, %d entities, %d relationships, %d examples of code; %d problems"
          % (os.path.relpath(HELP), len(diagrams), len(entities), len(relationships), examples, len(problems)))
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
