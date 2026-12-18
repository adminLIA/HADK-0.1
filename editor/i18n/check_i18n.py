#!/usr/bin/env python3
"""Checks that editor/i18n/es.txt translates every text of the tool.

    python3 editor/i18n/check_i18n.py           (from the root of the project)
    python3 editor/i18n/check_i18n.py --missing (prints the missing ones as lines of es.txt,
                                                 with the Spanish column empty)

It reads the Java sources of the editor and of its modules. It looks at what is shown
to the user: the texts of menus, buttons, labels, tooltips, titles, tabs and borders,
the messages of the dialogs and the messages of the log. Each text becomes a template:
the literal parts of the expression are kept and the rest is {}:

    "Element " + name + " of type " + type + " is no longer used"
    →  Element {} of type {} is no longer used

es.txt has one template per line, the English text and the Spanish one separated by a
tab; in the Spanish one {1}, {2}... are the parts of the English one in order (they can
be reordered). Texts made only of names (of the metamodel, of files...) are not
translated and are not listed.

It exits with 1 if a text has no translation, a translation has an unknown placeholder,
or a line is malformed.
"""
import os
import re
import sys

ROOT = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
DICT = os.path.join(ROOT, "editor", "i18n", "es.txt")

# the sources of the editor and of the modules it loads (not those of the agents at run time)
SOURCES = ["editor/src", "editor/srccodegen", "editor/modules", "agentspeak/src/ingenias",
           "iaf/src/ingenias/codeproc", "iaf/src/ingenias/editor", "iaf/srcpcreator"]
SKIP_DIRS = ("/entities", "/cell", "/editor/models", "/examples", "/runtime", "/templates",
             # the help of the metamodel has its own texts in both languages (help/metamodel-help.xml)
             "/editor/help", "/editor/i18n")

# calls whose arguments are shown to the user, and which of them (None: all the strings)
CALLS = {
    "setText": [0], "setToolTipText": [0], "setTitle": [0], "setBorderTitle": [0],
    "new JMenuItem": [0], "new JMenu": [0], "new JButton": [0], "new JLabel": [0],
    "new JCheckBox": [0], "new JCheckBoxMenuItem": [0], "new JRadioButton": [0],
    "new JRadioButtonMenuItem": [0], "new JToggleButton": [0], "new AbstractAction": [0],
    "new TitledBorder": [0], "createTitledBorder": [0], "addTab": [0], "insertTab": [0],
    "showMessageDialog": [1, 2], "showConfirmDialog": [1, 2], "showInputDialog": [0, 1, 2],
    "showOptionDialog": [1, 2], "new JOptionPane": [0], "BusyMessageWindow": [0, 1],
    "log": [0], "logERROR": [0], "logSYS": [0], "logWARNING": [0],
    "putValue": [1], "tr": [0], "addConventionalTab": [1], "section": [0],
}
# helpers of some classes that take a message to the log or to a label
FILE_CALLS = {
    "HarnessRules.java": {"error": [2], "warning": [2]},
    "AgentSpeakGenerator.java": {"report": [3], "problem": [1], "legacy": [2]},
    "ProjectHistory.java": {"warn": [1]},
    "AgentEditDialog.java": {"row": [1], "hint": list(range(8))},
}
# literals that are not texts for the user (keys, debugging)
IGNORE = {"jTextPane1", "asdasda asdadad", "pegado aux", "user.name", "idEntity", ".py", "<html>{}</html>", "Claude", "<html>&laquo;{}&raquo;</html>"}
CALL_RE = re.compile(r"(?<![\w.])(?:[\w.]*\.)?(" + "|".join(re.escape(c).replace(r"\ ", r"\s+") for c in CALLS) + r")\s*\(")
# texts that are not words of a language: identifiers, paths, code...
NOT_TEXT = re.compile(r"^[\s{}]*$|^[\w./\\-]+\.(png|gif|jpg|xml|java|jar|txt|html|asl|properties)$|^\{\}$")
LETTERS = re.compile(r"[A-Za-zÁÉÍÓÚáéíóúñÑ]{2,}")


def unescape(s):
    def u(m):
        c = m.group(1)
        if c[0] == "u":
            return chr(int(c[1:], 16))
        return {"n": "\n", "t": "\t", "r": "\r", '"': '"', "'": "'", "\\": "\\", "b": "\b", "f": "\f"}.get(c, c)
    return re.sub(r"\\(u[0-9a-fA-F]{4}|.)", u, s)


def strip_comments(src):
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if c == '"':
            j = i + 1
            while j < n and src[j] != '"':
                j += 2 if src[j] == "\\" else 1
            out.append(src[i:j + 1]); i = j + 1
        elif c == "'":
            j = i + 1
            while j < n and src[j] != "'":
                j += 2 if src[j] == "\\" else 1
            out.append(src[i:j + 1]); i = j + 1
        elif src.startswith("//", i):
            j = src.find("\n", i); i = n if j < 0 else j
        elif src.startswith("/*", i):
            j = src.find("*/", i + 2); out.append(" "); i = n if j < 0 else j + 2
        else:
            out.append(c); i += 1
    return "".join(out)


def arguments(src, start):
    """The arguments of the call whose '(' is at start: a list of (text, position)."""
    args, depth, i, cur = [], 0, start + 1, start + 1
    while i < len(src):
        c = src[i]
        if c == '"' or c == "'":
            j = i + 1
            while j < len(src) and src[j] != c:
                j += 2 if src[j] == "\\" else 1
            i = j + 1
            continue
        if c in "([{":
            depth += 1
        elif c in ")]}":
            if depth == 0:
                args.append(src[cur:i]); return args
            depth -= 1
        elif c == "," and depth == 0:
            args.append(src[cur:i]); cur = i + 1
        elif c == ";" and depth == 0:
            return args
        i += 1
    return args


def top_level(expr, chars):
    """The positions of the given characters outside parentheses and strings."""
    depth, i, out = 0, 0, []
    while i < len(expr):
        c = expr[i]
        if c == '"' or c == "'":
            j = i + 1
            while j < len(expr) and expr[j] != c:
                j += 2 if expr[j] == "\\" else 1
            i = j + 1
            continue
        if c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
        elif c in chars and depth == 0:
            out.append(i)
        i += 1
    return out


def strip_parens(expr):
    expr = expr.strip()
    while expr.startswith("(") and expr.endswith(")") and not top_level(expr[1:-1], ")") \
            and expr[1:-1].count("(") == expr[1:-1].count(")"):
        expr = expr[1:-1].strip()
    return expr


LITERAL = re.compile(r'\s*"((?:[^"\\]|\\.)*)"\s*')


def templates(expr):
    """The texts an expression can give: (text, fragment). A fragment is a literal inside a
    part of the expression that is not a literal (a call, a conditional): it is covered if
    some text of the dictionary contains it."""
    expr = strip_parens(expr)
    q = top_level(expr, "?")
    if q:
        colon = [c for c in top_level(expr, ":") if c > q[0]]
        if colon:
            yield from templates(expr[q[0] + 1:colon[0]])
            yield from templates(expr[colon[0] + 1:])
            return
    plus = top_level(expr, "+")
    parts = [expr[x + 1:y] for x, y in zip([-1] + plus, plus + [len(expr)])]
    if not any(LITERAL.fullmatch(p) for p in parts):
        for lit in re.findall(r'"((?:[^"\\]|\\.)*)"', expr):
            yield unescape(lit), True
        return
    t = ""
    for p in parts:
        m = LITERAL.fullmatch(p)
        if m:
            t += unescape(m.group(1))
        else:
            if not t.endswith("{}"):
                t += "{}"
            for lit in re.findall(r'"((?:[^"\\]|\\.)*)"', p):
                yield unescape(lit), True
    yield t, False


def texts():
    found = {}
    for base in SOURCES:
        for d, _, files in os.walk(os.path.join(ROOT, base)):
            if any(s in d.replace(os.sep, "/") for s in SKIP_DIRS):
                continue
            for f in sorted(files):
                if not f.endswith(".java") or re.match(r".*ActionsFactory\.java$", f) and False:
                    continue
                path = os.path.join(d, f)
                src = strip_comments(open(path, encoding="utf-8", errors="replace").read())
                calls = list(CALL_RE.finditer(src))
                extra = FILE_CALLS.get(f, {})
                if extra:
                    calls += list(re.finditer(r"(?<![\w.])(" + "|".join(extra) + r")\s*\(", src))
                # the name and description of a module (its menu entry and its tooltip)
                if "/modules/" in path or "agentspeak" in path or "/iaf/" in path:
                    for m in re.finditer(r"String (?:getDescription|getName)\(\)\s*\{\s*return (.*?);\s*\}", src, re.S):
                        for t, fragment in templates(m.group(1)):
                            t = t.strip(" ")
                            if LETTERS.search(t) and t not in IGNORE and t != "xml":
                                found.setdefault(t, [os.path.relpath(path, ROOT), fragment])
                for m in calls:
                    call = re.sub(r"\s+", " ", m.group(1))
                    which = CALLS.get(call) or extra.get(call)
                    if src[:m.start()].rstrip().endswith(("void", "String", "boolean")):
                        continue  # the declaration of the helper
                    args = arguments(src, m.end() - 1)
                    if call == "putValue" and not (args and re.search(r"NAME|SHORT_DESCRIPTION", args[0])):
                        continue
                    for k in which:
                        if k < len(args):
                            for t, fragment in templates(args[k]):
                                t = t.strip(" ")
                                if LETTERS.search(t.replace("{}", "")) and not NOT_TEXT.match(t) and t not in IGNORE:
                                    found.setdefault(t, [os.path.relpath(path, ROOT), fragment])
    return found


FRAGMENTS = {}


def load():
    entries, problems = {}, []
    if not os.path.exists(DICT):
        return entries, problems
    fragments = False
    for n, line in enumerate(open(DICT, encoding="utf-8"), 1):
        line = line.rstrip("\n")
        if line.startswith("# [fragments]"):
            fragments = True
        if not line.strip() or line.startswith("#"):
            continue
        if line.count("\t") != 1:
            problems.append("es.txt:%d: not two columns separated by one tab" % n); continue
        en, es = (x.replace("\\n", "\n").replace("\\t", "\t") for x in line.split("\t"))
        if not es.strip():
            problems.append("es.txt:%d: no Spanish: %s" % (n, en)); continue
        holes = len(HOLE.findall(en))
        for h in re.findall(r"\{(\d+)\}", es):
            if not 1 <= int(h) <= holes:
                problems.append("es.txt:%d: {%s} but the English text has %d parts" % (n, h, holes))
        if en in entries or en in FRAGMENTS:
            problems.append("es.txt:%d: translated twice: %s" % (n, en))
        if fragments:
            FRAGMENTS[en] = es
        else:
            entries[en] = es
    return entries, problems


# texts that are names, not words: they are not translated
def is_name(t):
    s = t.replace("{}", "").strip(" :.()-[]")
    return bool(re.fullmatch(r"[A-Z][A-Za-z0-9]*(\s*[A-Z][A-Za-z0-9]*)*", s)) and (
        s in NAMES or s.isupper() or re.search(r"[a-z][A-Z]", s))


NAMES = {"INGENIAS", "UML", "IAF", "JADE", "AgentSpeak", "Jason", "JaCaMo", "CArtAgO", "MCP", "OK", "HADK",
         "IADK", "LangChain4j", "Moise", "BDI"}


HOLE = re.compile(r"\{\}|%(?:\d+\$)?[sd]")


def pattern(en):
    parts = HOLE.split(en)
    return re.compile("".join(re.escape(p) + ("(.+?)" if i < len(parts) - 1 else "") for i, p in enumerate(parts))
                      .replace("(.+?)$", "(.+)"), re.S)


def covered(t, entries, patterns):
    """Whether the dictionary translates a text of the sources: by itself, or through a template
    (the parts of the text, {}, stand for any name)."""
    if t in entries:
        return True
    core = t.strip()
    for c in (core, re.sub(r"\s*(:|\.\.\.|…|\.)$", "", core), re.sub(r"^<html>(.*)</html>$", r"\1", core, flags=re.S)):
        if c in entries:
            return True
        sample = HOLE.sub("Xyz", c)
        if any(p.fullmatch(sample) for p in patterns):
            return True
    return False


def esc(t):
    return t.replace("\t", "\\t").replace("\n", "\\n")


def main():
    found = texts()
    entries, problems = load()
    patterns = [pattern(en) for en in entries if HOLE.search(en)]
    keys = "\n".join(entries)
    missing = [t for t, (where, fragment) in found.items()
               if not is_name(t) and not (fragment and (t.strip() in keys or t in FRAGMENTS or t.strip() in FRAGMENTS))
               and not covered(t, entries, patterns)]
    if "--missing" in sys.argv:
        for t in sorted(missing, key=lambda t: (found[t][0], t)):
            print("%s\t" % esc(t))
        return 0
    for t in missing:
        problems.append("no translation (%s%s): %s" % (found[t][0], ", fragment" if found[t][1] else "", esc(t)))
    for p in problems:
        print(p)
    print("editor/i18n/es.txt: %d texts in the sources, %d translations; %d problems"
          % (len(found), len(entries), len(problems)))
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
