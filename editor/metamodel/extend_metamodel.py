#!/usr/bin/env python3
"""
Adds the elements of a metamodel extension (harness_spec.py) to the editor.

The editor has no definition file of its metamodel: every entity and
relationship is Java code spread over many files (its class, cell, view and
renderer, its panels, its widget preferences, the object manager, the
diagrams, their actions and cell factories, loading and saving). This script
writes those pieces for each new element following the code of an element of
the same kind that is already there (the exemplar):

  - files of their own: copied from the exemplar's, with the names changed
    (the class of the entity or relationship is written from the spec);
  - shared files: every block of code of the exemplar (a paragraph or a
    statement that only names it) is copied after it with the new name.

It is idempotent: an element whose class already exists is left as it is.
Run it from the editor folder:  python3 metamodel/extend_metamodel.py
Then describe the new elements, in Spanish and English, in help/metamodel-help.xml
and run python3 metamodel/check_help.py.
"""
import os
import re
import shutil
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import harness_spec as spec  # noqa: E402

SRC = "src/ingenias/editor"
ENT = f"{SRC}/entities"
HEADER = open(f"{ENT}/Workspace.java", encoding="utf-8").read().split("*/", 1)[0] + "*/\n"
HEADER = HEADER.replace("Copyright (C) 2002 Jorge Gomez Sanz",
                        "Copyright (C) 2002 Jorge Gomez Sanz") \
    if "2026" in HEADER else HEADER

changed = []


def read(p):
    return open(p, encoding="utf-8").read()


def write(p, text):
    if os.path.exists(p) and read(p) == text:
        return
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w", encoding="utf-8").write(text)
    changed.append(p)


# ── names ──────────────────────────────────────────────────────────────────

PREFIXES = "create|get|img_|modelo"
STOP = {"Entity", "ModelEntity", "NAryEdgeEntity", "INGENIASObject", "RoleEntity",
        "Method", "MethodParameter"}


def element_names():
    """The elements of the diagrams (the ones some diagram allows) and the diagram types;
    the other classes of the entities package are words of the code (STOP)."""
    names, others = set(), set()
    for f in os.listdir(f"{SRC}/models"):
        if f.endswith("ModelJGraph.java"):
            d = f[:-len("ModelJGraph.java")]
            names |= {d, d + "DataEntity", d + "ModelEntity"}
            t = read(f"{SRC}/models/{f}")
            names |= set(re.findall(r'(?:entities|relationships)\.add\("(\w+)"\)', t))
    for f in os.listdir(ENT):
        if f.endswith(".java"):
            others.add(f[:-5])
    h = spec.HARNESS["name"]
    names |= set(spec.ENTITIES) | set(spec.RELATIONSHIPS) | {h, h + "DataEntity", h + "ModelEntity"}
    STOP.update(others - names)
    return names - STOP


NAMES = element_names()
ALL = NAMES | STOP
_canon = {n.lower(): n for n in NAMES}
# what follows the name of an element in the identifiers of its code
SUFFIXES = {"", "Cell", "View", "Renderer", "Edge", "Node", "Icon", "WidgetPreferences", "ModelJGraph",
            "ActionsFactory", "CellViewFactory", "DataEntity", "ModelEntity", "Panel", "sourceRole",
            "targetRole", "source", "target"}
TOKENS = re.compile(r'"[A-Za-z]+"|[A-Za-z_][A-Za-z0-9_]*')
_cache = {}


def names_in(line):
    """The elements a line names (words of the code like RoleEntity are not)."""
    r = _cache.get(line)
    if r is not None:
        return r
    found = set()
    for m in TOKENS.finditer(line):
        t = m.group(0)
        if t.startswith('"'):
            c = _canon.get(t[1:-1].lower())
            if c and (t[1:-1] in (c.lower(), c.upper(), c)):
                found.add(c)
            continue
        t = re.sub(r'^(' + PREFIXES + r')(?=[A-Z])', '', t)
        # the longest element the identifier starts with (WorkspaceCell, img_Workspace)
        for k in range(len(t), 0, -1):
            if t[:k] in ALL and t[k:] in SUFFIXES:
                if t[:k] in NAMES:
                    found.add(t[:k])
                break
    r = frozenset(found)
    _cache[line] = r
    return r


def subst(text, old, new):
    text = re.sub(r'(?<![A-Za-z])' + old + r'(?![a-z])', new, text)
    for prefix in PREFIXES.split("|"):
        text = re.sub(r'(?<=' + prefix + r')' + old + r'(?![a-z])', new, text)
    text = text.replace('"' + old.lower() + '"', '"' + new.lower() + '"')
    text = text.replace('"' + old.upper() + '"', '"' + new.upper() + '"')
    text = text.replace("m" + old.lower() + ".png", "m" + new.lower() + ".png")
    text = text.replace("images/" + old.lower() + ".png", "images/" + new.lower() + ".png")
    return text


# ── blocks of code ─────────────────────────────────────────────────────────

def _depth(line):
    code = re.sub(r'"(\\.|[^"\\])*"', '""', line.split("//")[0])
    return code.count("{") - code.count("}")


def block_at(lines, i, name):
    """The paragraph or statement of line i that belongs to the element name."""
    ps = i
    while ps > 0 and lines[ps - 1].strip():
        ps -= 1
    pe = i
    while pe + 1 < len(lines) and lines[pe + 1].strip():
        pe += 1
    para = lines[ps:pe + 1]
    names = set()
    for ln in para:
        names |= names_in(ln)
    depth, low = 0, 0
    for ln in para:
        depth += _depth(ln)
        low = min(low, depth)
    if names == {name} and depth == 0 and low == 0 and len(para) <= 40:
        return ps, pe, True
    s = i
    while s > 0 and lines[s - 1].strip().startswith("//") and not (names_in(lines[s - 1]) - {name}):
        s -= 1
    depth = 0
    for j in range(i, len(lines)):
        depth += _depth(lines[j])
        t = lines[j].rstrip()
        if depth <= 0 and (t.endswith(";") or t.endswith("}") or t.endswith("} else")
                           or t.endswith(",") or t.endswith(">")):
            return s, j, False
    return s, i, False


def blocks(lines, name):
    out, i = [], 0
    while i < len(lines):
        if name in names_in(lines[i]) and not lines[i].strip().startswith(("//", "*", "/*")):
            s, e, para = block_at(lines, i, name)
            out.append((s, e, para))
            i = e + 1
        else:
            i += 1
    return out


def clone_in(text, ex, news, fix=None):
    """Copies every block of ex after it, once per new name (not if it is there)."""
    lines = text.split("\n")
    todo = [n for n in news if not any(n in names_in(ln) for ln in lines)]
    if not todo:
        return text
    bl = blocks(lines, ex)
    for s, e, para in reversed(bl):
        add = []
        for n in todo:
            copy = [subst(ln, ex, n) for ln in lines[s:e + 1]]
            if fix:
                copy = fix(copy, n)
            add += ([""] if para else []) + copy
        lines[e + 1:e + 1] = add
    return "\n".join(lines)


def remove_in(text, names):
    lines = text.split("\n")
    for name in names:
        for s, e, para in reversed(blocks(lines, name)):
            if para and e + 1 < len(lines) and not lines[e + 1].strip():
                e += 1
            del lines[s:e + 1]
    return "\n".join(lines)


def toolbar_icon(name):
    """The icon a diagram toolbar uses for an existing entity."""
    for f in os.listdir(f"{SRC}/models"):
        m = re.search(r'Image img_' + name + r' =\s*ImageLoader\.getImage\("([^"]+)"\)',
                      read(f"{SRC}/models/{f}"))
        if m:
            return m.group(1)
    return "images/m" + name.lower() + ".png"


def fix_icons(copy, n):
    """The toolbar icon of the copied button: the one of the element."""
    if not any("Image img_" + n in ln for ln in copy):
        return copy
    want = "images/m" + n.lower() + ".png" if n in spec.ENTITIES else toolbar_icon(n)
    return [re.sub(r'ImageLoader\.getImage\("[^"]*"\)', 'ImageLoader.getImage("' + want + '")', ln)
            for ln in copy]


# ── classes of the entities ────────────────────────────────────────────────

def java_string(s):
    return s.replace("\\", "\\\\").replace('"', '\\"')


def attr_code(attrs):
    fields, accessors, frm, to = [], [], [], []
    for a, kind in attrs:
        default = f' = "{kind[0]}"' if isinstance(kind, list) else ""
        fields.append(f"    public java.lang.String {a}{default};\n")
        accessors.append(f"""    public java.lang.String get{a}() {{
        return {a};
    }}
    public void set{a}(java.lang.String {a}) {{
        this.{a} = {a};
    }}
""")
        frm.append(f"""        if (ht.get("{a}") instanceof String)
            this.set{a}(ht.get("{a}").toString());
""")
        to.append(f"""        if (this.get{a}() instanceof String)
            ht.put("{a}", this.get{a}().toString());
""")
    return "\n".join(fields), "\n".join(accessors), "\n".join(frm), "\n".join(to)


OPERATIONS = """    /** Operations (Methods of the target Application): the tools of this relationship. */
    public TypedVector Operations = new TypedVector(ingenias.editor.entities.Method.class);

    public void setOperations(TypedVector tv) {
        this.Operations = tv;
    }

    public String getOperations() {
        return Operations.toString();
    }

    public Class getOperationsType() {
        return Operations.getType();
    }

    public void addOperations(ingenias.editor.entities.Method element) {
        this.Operations.add(element);
    }

    public void insertOperationsAt(int pos, ingenias.editor.entities.Method element) {
        this.Operations.insert(element, pos);
    }

    public int containsOperations(ingenias.editor.entities.Method element) {
        return this.Operations.indexOf(element);
    }

    public Enumeration getOperationsElements() {
        return this.Operations.elements();
    }

    public void removeOperationsElement(String id) {
        Enumeration enumeration = this.getOperationsElements();
        ingenias.editor.entities.Entity found = null;
        while (enumeration.hasMoreElements() && found == null) {
            ingenias.editor.entities.Entity ent = (ingenias.editor.entities.Entity) enumeration.nextElement();
            if (ent.getId().equalsIgnoreCase(id))
                found = ent;
        }
        if (found != null)
            this.Operations.remove(found);
    }
"""


def entity_class(name, d):
    fields, acc, frm, to = attr_code(d["attrs"])
    return f"""{HEADER}
package ingenias.editor.entities;

import java.util.*;
import ingenias.editor.TypedVector;

/** HADK: {d['proposal']}. */
public class {name} extends INGENIASObject {{

{fields}
    public {name}(String id) {{
        super(id);
        this.setHelpDesc("<br>{java_string(d['help'])}<br>");
        this.setHelpRecom("");
    }}

{acc}
    public void fromMap(Map ht) {{
        super.fromMap(ht);

{frm}
    }}
    public void toMap(Map ht) {{
        super.toMap(ht);

{to}
    }}

    public String toString() {{
        if (this.getId() == null ||
                this.getId().toString().equals(""))
            return "Please, define the value of field Id";
        else
            return this.getId().toString();
    }}

}}
"""


def relationship_class(name, d):
    fields, acc, frm, to = attr_code(d.get("attrs", []))
    ops = OPERATIONS if d.get("operations") else ""
    return f"""{HEADER}
package ingenias.editor.entities;

import java.util.*;
import ingenias.editor.TypedVector;

/** HADK: {d['proposal']}. {java_string(d['help'])} */
public class {name} extends NAryEdgeEntity {{

{fields}
{ops}
    public {name}(String id) {{
        super(id);
        this.setHelpDesc("<br>{java_string(d['help'])}<br>");
        this.setHelpRecom("");
    }}

{acc}
    public void fromMap(Map ht) {{
        super.fromMap(ht);

{frm}
    }}
    public void toMap(Map ht) {{
        super.toMap(ht);

{to}
    }}

    public String toString() {{
        return getId() + ":" + getType();
    }}
}}
"""


def widget_preferences(name, parent, attrs, order):
    puts = []
    for a, kind in attrs:
        if isinstance(kind, list):
            vals = "".join(f'        result.add("{v}");\n' for v in kind)
            puts.append(f"""        preferredWidget.put("{a}", ingenias.editor.widget.ChoiceComboBox.class);
        result = new Vector();
{vals}        defaultValues.put("{a}", result);
""")
        elif kind == "area":
            puts.append(f'        preferredWidget.put("{a}", ingenias.editor.widget.ScrolledTArea.class);\n')
    order_s = ", ".join(f'"{o}"' for o in order + [""])
    return f"""{HEADER}
package ingenias.editor.widget;
import org.jgraph.graph.*;
import java.util.*;

public class {name}WidgetPreferences extends {parent}WidgetPreferences {{

    Hashtable preferredWidget = new Hashtable();
    Hashtable defaultValues = new Hashtable();

    public {name}WidgetPreferences() {{
        super();
        String[] preferredOrder = {{{order_s}}};
        this.setPreferredOrder(preferredOrder);
        Vector result = null;

{"".join(puts)}
    }};

    public Object getWidget(String attName)  throws IllegalAccessException, InstantiationException {{
        Class result = null;
        ConfigurableWidget instance = null;
        if (preferredWidget.get(attName) != null)
            result = ((Class)preferredWidget.get(attName));
        else
            return (super.getWidget(attName));
        if (result != null) {{
            instance = (ConfigurableWidget)newWidget(result);
            Vector values = (Vector)defaultValues.get(attName);
            instance.setDefaultValues(values);
        }}
        return instance;
    }}

    public void configureWidget(ConfigurableWidget cw) {{
    }}

}}
"""


def edge_class(name, d):
    text = read(f"{SRC}/cell/EJoinsWorkspaceEdge.java").replace("EJoinsWorkspace", name)
    roles = []
    for role, classes, arity in (("source", d["src"], (1, 1)), ("target", d["tgt"], (1, spec.N))):
        r = name + role
        roles.append(f'        this.addRole("{r}");\n'
                     f'        this.setArity("{r}", true, {arity[0]});\n'
                     f'        this.setArity("{r}", false, {arity[1]});\n'
                     + "".join(f'        this.addClass("{r}", "ingenias.editor.entities.{c}");\n'
                               for c in classes))
    text = re.sub(r'(        super\(userObject\);\n\n).*?(\n        Iterator it)',
                  lambda m: m.group(1) + "\n".join(roles) + m.group(2), text, flags=re.S)
    return text


# ── files of their own ─────────────────────────────────────────────────────

def own_files():
    for name, d in spec.ENTITIES.items():
        write(f"{ENT}/{name}.java", entity_class(name, d))
        for suffix in ("Cell", "View", "Renderer"):
            write(f"{SRC}/cell/{name}{suffix}.java",
                  subst(read(f"{SRC}/cell/Workspace{suffix}.java"), "Workspace", name))
        for panel in ("INGENIAS", "UML"):
            write(f"{SRC}/rendererxml/{name}{panel}Panel.xml",
                  subst(read(f"{SRC}/rendererxml/Workspace{panel}Panel.xml"), "Workspace", name)
                  .replace('icon="images/workspace.png"', f'icon="images/{name.lower()}.png"'))
        write(f"{SRC}/widget/{name}WidgetPreferences.java",
              widget_preferences(name, "INGENIASObject", d["attrs"],
                                 ["id", "Description"] + [a for a, _ in d["attrs"]]))
    for name, d in spec.RELATIONSHIPS.items():
        write(f"{ENT}/{name}.java", relationship_class(name, d))
        for role in ("source", "target"):
            write(f"{ENT}/{name}{role}Role.java",
                  read(f"{ENT}/EJoinsWorkspace{role}Role.java").replace("EJoinsWorkspace", name))
        write(f"{SRC}/cell/{name}Edge.java", edge_class(name, d))
        for suffix in ("View", "Renderer"):
            write(f"{SRC}/cell/{name}{suffix}.java",
                  read(f"{SRC}/cell/EJoinsWorkspace{suffix}.java").replace("EJoinsWorkspace", name))
        for panel in ("INGENIAS", "NOICON", "LABEL"):
            write(f"{SRC}/rendererxml/{name}{panel}Panel.xml",
                  read(f"{SRC}/rendererxml/EJoinsWorkspace{panel}Panel.xml").replace("EJoinsWorkspace", name))
        attrs = d.get("attrs", [])
        if attrs:
            write(f"{SRC}/widget/{name}WidgetPreferences.java",
                  widget_preferences(name, "NAryEdgeEntity" if os.path.exists(
                      f"{SRC}/widget/NAryEdgeEntityWidgetPreferences.java") else "Entity",
                      attrs, ["Label"] + [a for a, _ in attrs]))


# ── shared files ───────────────────────────────────────────────────────────

def shared_files():
    ents, rels = list(spec.ENTITIES), list(spec.RELATIONSHIPS)
    for f in ("ObjectManager.java", "ProjectTreeRenderer.java",
              "persistence/GraphLoadImp1.java", "persistence/GraphLoadImp2.java"):
        p = f"{SRC}/{f}"
        t = clone_in(read(p), "Workspace", ents)
        if "GraphLoad" in f:
            t = clone_in(t, "ContributePositively", rels)
        write(p, t)
    # the Operations of a relationship are saved as a collection, as those of WFUses
    p = f"{SRC}/persistence/ObjectSave.java"
    t = clone_in(read(p), "WFUses", [n for n, d in spec.RELATIONSHIPS.items() if d.get("operations")])
    write(p, t)


def extensions():
    for name, attrs in spec.EXTENSIONS.items():
        p = f"{ENT}/{name}.java"
        t = read(p)
        todo = [(a, k) for a, k in attrs if f" {a};" not in t and f" {a} = " not in t]
        if not todo:
            continue
        fields, acc, frm, to = attr_code(todo)
        t = re.sub(r'(public class ' + name + r' extends \w+ \{\n)', lambda m: m.group(1) + "\n" + fields, t, 1)
        t = re.sub(r'(\n    public void fromMap\(Map ht\) \{\n        super\.fromMap\(ht\);\n)',
                   lambda m: "\n" + acc + m.group(1) + "\n" + frm, t, 1)
        t = re.sub(r'(\n    public void toMap\(Map ht\) \{\n        super\.toMap\(ht\);\n)',
                   lambda m: m.group(1) + "\n" + to, t, 1)
        write(p, t)
        # widgets: choices and text areas, after the ones of the entity
        wp = f"{SRC}/widget/{name}WidgetPreferences.java"
        w = read(wp)
        puts = []
        for a, kind in todo:
            if isinstance(kind, list):
                vals = "".join(f'        result.add("{v}");\n' for v in kind)
                puts.append(f"""        // HADK
        preferredWidget.put("{a}", ingenias.editor.widget.ChoiceComboBox.class);
        result = new Vector();
{vals}        defaultValues.put("{a}", result);
""")
            elif kind == "area":
                puts.append(f'        // HADK\n        preferredWidget.put("{a}", ingenias.editor.widget.ScrolledTArea.class);\n')
        w = re.sub(r'(        Vector result = null;\n)', lambda m: m.group(1) + "\n" + "".join(puts), w, 1)
        write(wp, w)


# ── diagrams ───────────────────────────────────────────────────────────────

def diagram_files(d):
    return [f"{SRC}/models/{d}ModelJGraph.java", f"{SRC}/actions/diagram/{d}ActionsFactory.java",
            f"{SRC}/cellfactories/{d}CellViewFactory.java"]


def existing_diagrams():
    for d, conf in spec.EXISTING_DIAGRAMS.items():
        for p in diagram_files(d):
            t = clone_in(read(p), conf["ex_entity"], conf["entities"], fix_icons)
            t = clone_in(t, conf["ex_rel"], conf["relationships"])
            write(p, t)


def harness_out():
    """The elements of the harness that are not drawn in the Harness Model (the deployment)."""
    keep = set(spec.HARNESS["entities"]) | set(spec.HARNESS["relationships"])
    return [n for n in list(spec.ENTITIES) + list(spec.RELATIONSHIPS) if n not in keep]


def harness_diagram():
    h = spec.HARNESS["name"]
    if os.path.exists(f"{SRC}/models/{h}ModelJGraph.java"):
        # already made: take out the elements that left it
        for p in diagram_files(h):
            write(p, remove_in(read(p), harness_out()))
        return
    src = "EnvironmentModel"
    pairs = list(zip(diagram_files(src), diagram_files(h))) + [
        (f"{ENT}/{src}DataEntity.java", f"{ENT}/{h}DataEntity.java"),
        (f"{ENT}/{src}ModelEntity.java", f"{ENT}/{h}ModelEntity.java"),
        (f"{SRC}/widget/{src}DataEntityWidgetPreferences.java", f"{SRC}/widget/{h}DataEntityWidgetPreferences.java")]
    for a, b in pairs:
        t = subst(read(a), src, h)
        if b.endswith("ModelJGraph.java") or "ActionsFactory" in b or "CellViewFactory" in b:
            t = clone_in(t, "ApplicationWS", [e for e in spec.HARNESS["entities"] if e != "ApplicationWS"], fix_icons)
            t = clone_in(t, "EContainsArtifact", [r for r in spec.HARNESS["relationships"] if r != "EContainsArtifact"])
            lines = t.split("\n")
            present = set()
            for ln in lines:
                present |= names_in(ln)
            keep = set(spec.HARNESS["entities"]) | set(spec.HARNESS["relationships"]) | {h}
            t = remove_in(t, sorted(n for n in present - keep
                                    if not n.startswith(h) and not n.startswith(src)))
        write(b, t)
    # the diagram in the shared files: everywhere the EnvironmentModel is created, listed or drawn
    for f in ("ObjectManager.java", "ProjectTreeRenderer.java", "ProjectMenuCreator.java", "IDE.java",
              "persistence/ObjectSave.java"):
        p = f"{SRC}/{f}"
        t = read(p)
        for suffix in ("", "DataEntity", "ModelEntity"):
            t = clone_in(t, src + suffix, [h + suffix])
        write(p, t)


# ── profiles ────────────────────────────────────────────────────────────────

FILTERS = ["configs/default.xml", "configs/agentspeakFilter.xml"]


def _diagram_section(t, d):
    m = re.search(r'<diagram name="' + d + r'">.*?</diagram>', t, re.S)
    return m


def filters():
    for p in FILTERS:
        t = read(p)
        for d, conf in spec.EXISTING_DIAGRAMS.items():
            m = _diagram_section(t, d)
            if not m:
                continue
            sec = m.group(0)
            add = "".join(f"\t\t\t<entity>{e}</entity>\n" for e in conf["entities"]
                          if f"<entity>{e}</entity>" not in sec)
            add += "".join(f"\t\t\t<relationship>{r}</relationship>\n" for r in conf["relationships"]
                           if f"<relationship>{r}</relationship>" not in sec)
            if add:
                new = sec.replace("</diagram>", "\t\t\t<!-- HADK: the harness of agentic intelligences -->\n"
                                  + add + "\t\t</diagram>")
                t = t[:m.start()] + new + t[m.end():]
        h = spec.HARNESS["name"]
        m = _diagram_section(t, h)
        if m:
            sec = m.group(0)
            for n in harness_out():
                sec = re.sub(r'\t*<(entity|relationship)>' + n + r'</\1>\n', '', sec)
            t = t[:m.start()] + sec + t[m.end():]
        if not _diagram_section(t, h):
            block = (f"\n\t\t<!-- HADK: Harness Model. The BDI agent as the outer harness of agentic\n"
                     f"\t\t     intelligences (AgenticCapability) and simulated personas (Persona):\n"
                     f"\t\t     their models, skills, workspaces and tools, and the commissions the\n"
                     f"\t\t     agent gives them, with their policy, context and outcome. -->\n"
                     f"\t\t<diagram name=\"{h}\">\n\n"
                     + "".join(f"\t\t\t<entity>{e}</entity>\n" for e in spec.HARNESS["entities"])
                     + "\n"
                     + "".join(f"\t\t\t<relationship>{r}</relationship>\n" for r in spec.HARNESS["relationships"])
                     + "\n\t\t</diagram>\n\n\t")
            t = t.replace("</diagrams>", block + "</diagrams>", 1)
        write(p, t)


def main():
    if not os.path.isdir(SRC):
        sys.exit("run it from the editor folder")
    own_files()
    shared_files()
    extensions()
    existing_diagrams()
    harness_diagram()
    filters()
    for p in changed:
        print("written", p)
    print(len(changed), "files")


if __name__ == "__main__":
    main()
