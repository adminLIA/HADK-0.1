#!/usr/bin/env python3
"""Builds the PDF guides of doc/ from the text sources of doc/src.

    python3 doc/src/build_docs.py              (all the guides)
    python3 doc/src/build_docs.py agentspeak   (the guides whose source name contains it: es, the
                                                Spanish versions; agentspeak es, the Spanish AgentSpeak guide)

Needs Python 3 with reportlab (pip install reportlab). The images of the
guides are in doc/src/img; the screenshots of the editor were taken from the
editor itself.

Markup of the sources (one block per paragraph, blocks separated by blank lines):

    # Chapter {#label}             numbered chapter, on a new page
    ## Section {#label}            numbered section
    ### Subsection {#label}        numbered subsection
    text with **bold**, *italic*, `code` and references {fig:label} {sec:label}
    - item / 1. item              lists (indent two spaces for a nested item)
    ```                            code block, until the closing ```
    !fig label | file.png | width in cm | caption
    !table widths in cm (optional)   then lines | a | b |  (the first one is the header)
    !note text                     boxed note
    !pagebreak
    !include file.txt              the text of another source (file.es.txt in the Spanish guides)
    !only iadk, iaf                the lines until !end only go in the guides with one of these tags
"""

import os
import re
import sys
from xml.sax.saxutils import escape

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (BaseDocTemplate, Flowable, Frame, Image, KeepTogether, ListFlowable,
                                ListItem, PageBreak, PageTemplate, Paragraph, Preformatted, Spacer,
                                Table, TableStyle)
from reportlab.platypus.tableofcontents import TableOfContents

HERE = os.path.dirname(os.path.abspath(__file__))
IMG = os.path.join(HERE, 'img')
OUT = os.path.dirname(HERE)

# the guides: source, output and title page
GUIDES = [
    dict(source='IADK-manual.txt', output='HADKmanual-0.1.pdf', lang='en', tags={'iadk'},
         title='IAg Development Kit Manual',
         subtitle='HADK MANUAL. VERSION: 0.1', header='HADK Manual. Version 0.1',
         date='DATE: 10/11/2026',
         authors='Original authors: Jorge J. Gómez Sanz, Juan Pavón, Iván García-Magariño (UCM)',
         revised='Revised for HADK 0.1, based on IADK 1.0 and the INGENIAS Development Kit 2.8',
         abstract='abstract-IADK.txt'),
    dict(source='IAF-guide.txt', output='IAFDevelopmentGuide.pdf', lang='en', tags={'iaf'},
         title='INGENIAS Agent Framework',
         subtitle='DEVELOPMENT GUIDE. VERSION: 1.1 (IADK 1.0)', header='Development Guide. Version 1.1 (IADK 1.0)',
         date='DATE: 10/11/2026',
         authors='Original author: Jorge J. Gómez-Sanz (UCM)',
         revised='Revised for IADK 1.0: Gradle builds, IAF profile, code synchronization, AI agents',
         abstract='abstract-IAF.txt'),
    dict(source='AgentSpeak-guide.txt', output='AgentSpeakDevelopmentGuide.pdf', lang='en', tags={'agentspeak'},
         title='AgentSpeak Profile (Jason/JaCaMo)',
         subtitle='DEVELOPMENT GUIDE. VERSION: 1.0 (IADK 1.0)', header='Development Guide. Version 1.0 (IADK 1.0)',
         date='DATE: 10/11/2026',
         authors='IAg Development Kit',
         revised='Code generation for Jason, CArtAgO and Moise (JaCaMo 1.3)',
         abstract='abstract-AgentSpeak.txt'),
    dict(source='CommonExample-guide.txt', output='CommonExampleGuide.pdf', lang='en', tags={'common'},
         title='One Model, Two Platforms',
         subtitle='THE EXAMPLE COMMON TO THE PROFILES (IADK 1.0)', header='One model, two platforms (IADK 1.0)',
         date='DATE: 01/12/2026',
         authors='IAg Development Kit',
         revised='A car park modelled once and generated for the IAF (JADE) and for JaCaMo, and four more common examples',
         abstract='abstract-CommonExample.txt'),
    # Spanish versions: the same sources with .es before .txt (ai-agents.es.txt is included the same way)
    dict(source='IADK-manual.es.txt', output='HADKmanual-0.1-es.pdf', lang='es', tags={'iadk'},
         title='Manual del IAg Development Kit',
         subtitle='MANUAL DEL HADK. VERSIÓN: 0.1', header='Manual del HADK. Versión 0.1',
         date='FECHA: 10/11/2026',
         authors='Autores originales: Jorge J. Gómez Sanz, Juan Pavón, Iván García-Magariño (UCM)',
         revised='Revisado para HADK 0.1, a partir del IADK 1.0 y del INGENIAS Development Kit 2.8',
         abstract='abstract-IADK.es.txt'),
    dict(source='IAF-guide.es.txt', output='IAFDevelopmentGuide-es.pdf', lang='es', tags={'iaf'},
         title='INGENIAS Agent Framework',
         subtitle='GUÍA DE DESARROLLO. VERSIÓN: 1.1 (IADK 1.0)', header='Guía de desarrollo. Versión 1.1 (IADK 1.0)',
         date='FECHA: 10/11/2026',
         authors='Autor original: Jorge J. Gómez-Sanz (UCM)',
         revised='Revisada para IADK 1.0: Gradle, perfil IAF, sincronización del código, agentes de IA',
         abstract='abstract-IAF.es.txt'),
    dict(source='AgentSpeak-guide.es.txt', output='AgentSpeakDevelopmentGuide-es.pdf', lang='es', tags={'agentspeak'},
         title='Perfil AgentSpeak (Jason/JaCaMo)',
         subtitle='GUÍA DE DESARROLLO. VERSIÓN: 1.0 (IADK 1.0)', header='Guía de desarrollo. Versión 1.0 (IADK 1.0)',
         date='FECHA: 10/11/2026',
         authors='IAg Development Kit',
         revised='Generación de código para Jason, CArtAgO y Moise (JaCaMo 1.3)',
         abstract='abstract-AgentSpeak.es.txt'),
    dict(source='CommonExample-guide.es.txt', output='CommonExampleGuide-es.pdf', lang='es', tags={'common'},
         title='Un modelo, dos plataformas',
         subtitle='EL EJEMPLO COMÚN A LOS PERFILES (IADK 1.0)', header='Un modelo, dos plataformas (IADK 1.0)',
         date='FECHA: 01/12/2026',
         authors='IAg Development Kit',
         revised='Un aparcamiento modelado una vez y generado para el IAF (JADE) y para JaCaMo, y otros cuatro ejemplos comunes',
         abstract='abstract-CommonExample.es.txt'),
]

# the words the guides write themselves, by language
WORDS = {
    'en': dict(figure='Figure', figref='Figure', section='section', chapter='chapter', index='INDEX',
               named=r'(section|sections|chapter|chapters|and|or)$'),
    'es': dict(figure='Figura', figref='figura', section='sección', chapter='capítulo', index='ÍNDICE',
               named=r'(sección|secciones|capítulo|capítulos|y|o)$'),
}
W = WORDS['en']

# ── fonts and styles ─────────────────────────────────────────────────────────

FONT_DIRS = ['/System/Library/Fonts/Supplemental', '/Library/Fonts', 'C:/Windows/Fonts',
             '/usr/share/fonts/truetype/msttcorefonts']


def register_fonts():
    """Arial and Courier New when they are installed (they have arrows, «» ...), else the PDF fonts."""
    def find(name):
        for d in FONT_DIRS:
            p = os.path.join(d, name)
            if os.path.exists(p):
                return p
        return None
    sans = {k: find(v) for k, v in [('r', 'Arial.ttf'), ('b', 'Arial Bold.ttf'), ('i', 'Arial Italic.ttf'),
                                     ('bi', 'Arial Bold Italic.ttf')]}
    mono = {k: find(v) for k, v in [('r', 'Courier New.ttf'), ('b', 'Courier New Bold.ttf')]}
    if all(sans.values()) and all(mono.values()):
        pdfmetrics.registerFont(TTFont('Sans', sans['r']))
        pdfmetrics.registerFont(TTFont('Sans-Bold', sans['b']))
        pdfmetrics.registerFont(TTFont('Sans-Italic', sans['i']))
        pdfmetrics.registerFont(TTFont('Sans-BoldItalic', sans['bi']))
        pdfmetrics.registerFont(TTFont('Mono', mono['r']))
        pdfmetrics.registerFont(TTFont('Mono-Bold', mono['b']))
        from reportlab.pdfbase.pdfmetrics import registerFontFamily
        registerFontFamily('Sans', normal='Sans', bold='Sans-Bold', italic='Sans-Italic', boldItalic='Sans-BoldItalic')
        registerFontFamily('Mono', normal='Mono', bold='Mono-Bold', italic='Mono', boldItalic='Mono-Bold')
        return 'Sans', 'Mono'
    return 'Helvetica', 'Courier'


SANS, MONO = register_fonts()
RED = colors.HexColor('#8b1a1a')
GREY = colors.HexColor('#555555')
CODE_BG = colors.HexColor('#f4f4f4')
NOTE_BG = colors.HexColor('#fbf3f0')

ST = {
    'body': ParagraphStyle('body', fontName=SANS, fontSize=10, leading=13.2, alignment=TA_JUSTIFY, spaceAfter=6),
    'bullet': ParagraphStyle('bullet', fontName=SANS, fontSize=10, leading=13, alignment=TA_LEFT),
    'h1': ParagraphStyle('h1', fontName=SANS + '-Bold' if SANS == 'Sans' else 'Helvetica-Bold', fontSize=15,
                         leading=19, textColor=RED, spaceAfter=10),
    'h2': ParagraphStyle('h2', fontName=SANS + '-Bold' if SANS == 'Sans' else 'Helvetica-Bold', fontSize=12.5,
                         leading=16, textColor=RED, spaceBefore=10, spaceAfter=5, keepWithNext=1),
    'h3': ParagraphStyle('h3', fontName=SANS + '-Bold' if SANS == 'Sans' else 'Helvetica-Bold', fontSize=11,
                         leading=14, textColor=colors.black, spaceBefore=8, spaceAfter=4, keepWithNext=1),
    'caption': ParagraphStyle('caption', fontName=SANS, fontSize=9, leading=11.5, alignment=TA_CENTER,
                              textColor=colors.black, spaceBefore=3, spaceAfter=10),
    'code': ParagraphStyle('code', fontName=MONO, fontSize=8.3, leading=10.2),
    'cell': ParagraphStyle('cell', fontName=SANS, fontSize=8.8, leading=11, alignment=TA_LEFT),
    'cellh': ParagraphStyle('cellh', fontName=SANS + '-Bold' if SANS == 'Sans' else 'Helvetica-Bold', fontSize=8.8,
                            leading=11, textColor=colors.white),
    'note': ParagraphStyle('note', fontName=SANS, fontSize=9.5, leading=12.5, alignment=TA_LEFT),
    'toc1': ParagraphStyle('toc1', fontName=SANS + '-Bold' if SANS == 'Sans' else 'Helvetica-Bold', fontSize=10,
                           leading=14, leftIndent=0, spaceBefore=5),
    'toc2': ParagraphStyle('toc2', fontName=SANS, fontSize=9.5, leading=12.5, leftIndent=18),
    'toc3': ParagraphStyle('toc3', fontName=SANS, fontSize=9, leading=12, leftIndent=36, textColor=GREY),
}

PAGE_W, PAGE_H = A4
MARGIN = 2.2 * cm
TEXT_W = PAGE_W - 2 * MARGIN

# ── inline markup ────────────────────────────────────────────────────────────


def inline(text, refs):
    """Escapes the text and converts **bold**, *italic*, `code` and {fig:x} / {sec:x} references."""
    def ref(m):
        kind, label = m.group(1), m.group(2)
        if label not in refs.get(kind, {}):
            print('WARNING: unknown reference %s:%s' % (kind, label))
            return '??'
        num = refs[kind][label]
        if kind == 'fig':
            start = m.string[:m.start()].rstrip()
            word = W['figure'] if not start or start.endswith(('.', ':')) else W['figref']
            return word + ' ' + num
        # the text may already name it ("section {sec:x}", "chapters {sec:x} and {sec:y}")
        before = m.string[:m.start()].rstrip().lower()
        if re.search(W['named'], before):
            return num
        return (W['section'] if '.' in num else W['chapter']) + ' ' + num
    text = re.sub(r'\{(fig|sec):([\w.-]+)\}', ref, text)
    parts = re.split(r'(`[^`]+`)', text)
    out = []
    for p in parts:
        if p.startswith('`') and p.endswith('`') and len(p) > 1:
            out.append('<font face="%s" size="9">%s</font>' % (MONO, escape(p[1:-1])))
        else:
            p = escape(p)
            p = re.sub(r'\*\*(.+?)\*\*', r'<b>\1</b>', p)
            p = re.sub(r'(?<![\w*])\*(?!\s)(.+?)(?<!\s)\*(?![\w*])', r'<i>\1</i>', p)
            p = re.sub(r'(https?://[^\s<)]+[^\s<).,;])', r'<link href="\1" color="#1a4f8b">\1</link>', p)
            out.append(p)
    return ''.join(out)

# ── flowables ────────────────────────────────────────────────────────────────


class ChapterTitle(Flowable):
    """The title of a chapter in a box with a red border, as in the original guides."""

    def __init__(self, text, key):
        super().__init__()
        self.text, self.key = text, key
        self.para = Paragraph(text, ST['h1'])

    def wrap(self, aw, ah):
        w, h = self.para.wrap(aw - 16, ah)
        self.height = h + 14
        self.width = aw
        return aw, self.height

    def draw(self):
        c = self.canv
        c.setStrokeColor(RED)
        c.setLineWidth(1.2)
        c.rect(0, 0, self.width, self.height, stroke=1, fill=0)
        self.para.drawOn(c, 8, 4)
        c.bookmarkPage(self.key)
        c.addOutlineEntry(self.para.getPlainText(), self.key, level=0, closed=True)


class CodeBlock(Flowable):
    """A code block with a grey background that can be split across pages."""

    def __init__(self, text):
        super().__init__()
        self.lines = text.split('\n')

    def wrap(self, aw, ah):
        self.width = aw
        self.pre = Preformatted('\n'.join(self.lines), ST['code'], maxLineLength=90, newLineChars='')
        w, h = self.pre.wrap(aw - 12, ah)
        self.height = h + 10
        return aw, self.height

    def split(self, aw, ah):
        lead = ST['code'].leading
        fit = int((ah - 10) // lead)
        if fit < 3 or fit >= len(self.lines):
            return []
        return [CodeBlock('\n'.join(self.lines[:fit])), CodeBlock('\n'.join(self.lines[fit:]))]

    def draw(self):
        c = self.canv
        c.setFillColor(CODE_BG)
        c.setStrokeColor(colors.HexColor('#cccccc'))
        c.rect(0, 0, self.width, self.height, stroke=1, fill=1)
        self.pre.drawOn(c, 6, 5)


class GuideDoc(BaseDocTemplate):
    def __init__(self, filename, guide):
        super().__init__(filename, pagesize=A4, leftMargin=MARGIN, rightMargin=MARGIN, topMargin=2 * cm,
                         bottomMargin=2 * cm, title=guide['title'], author='IAg Development Kit',
                         subject=guide['subtitle'])
        self.guide = guide
        frame = Frame(MARGIN, 2 * cm, TEXT_W, PAGE_H - 4 * cm, id='body')
        self.addPageTemplates([PageTemplate('page', [frame], onPage=self.footer)])
        self.total_pages = 0

    def beforeDocument(self):
        self.canv.showOutline()

    def footer(self, canv, doc):
        canv.saveState()
        canv.setFont(SANS, 8.5)
        canv.setFillColor(GREY)
        total = self.total_pages or doc.page
        canv.drawCentredString(PAGE_W / 2, 1.2 * cm, '%d/%d' % (doc.page, total))
        if doc.page > 1:
            canv.drawString(MARGIN, PAGE_H - 1.3 * cm, self.guide['title'])
            canv.drawRightString(PAGE_W - MARGIN, PAGE_H - 1.3 * cm, self.guide['header'])
            canv.setStrokeColor(colors.HexColor('#bbbbbb'))
            canv.line(MARGIN, PAGE_H - 1.45 * cm, PAGE_W - MARGIN, PAGE_H - 1.45 * cm)
        canv.restoreState()

    def afterFlowable(self, flowable):
        if isinstance(flowable, ChapterTitle):
            self.notify('TOCEntry', (0, flowable.text, self.page, flowable.key))
        elif isinstance(flowable, Paragraph) and getattr(flowable, 'toc_level', None):
            key = flowable.toc_key
            self.canv.bookmarkPage(key)
            self.canv.addOutlineEntry(flowable.getPlainText(), key, level=flowable.toc_level)
            self.notify('TOCEntry', (flowable.toc_level, flowable.getPlainText(), self.page, key))

# ── parsing ──────────────────────────────────────────────────────────────────


def blocks_of(text):
    """Splits the source in blocks: code blocks are kept whole."""
    blocks, cur, in_code = [], [], False
    for line in text.split('\n'):
        if line.strip().startswith('```'):
            if in_code:
                cur.append(line)
                blocks.append('\n'.join(cur))
                cur, in_code = [], False
            else:
                if cur:
                    blocks.append('\n'.join(cur))
                cur, in_code = [line], True
            continue
        if in_code:
            cur.append(line)
        elif line.strip() == '':
            if cur:
                blocks.append('\n'.join(cur))
            cur = []
        elif line.startswith('%'):   # comment
            continue
        else:
            cur.append(line)
    if cur:
        blocks.append('\n'.join(cur))
    return blocks


def number_labels(blocks):
    """Assigns the numbers of the chapters, sections and figures (first pass)."""
    refs = {'fig': {}, 'sec': {}}
    ch = sec = sub = fig = 0
    for b in blocks:
        m = re.match(r'^(#{1,3}) (.*?)(?:\s*\{#([\w.-]+)\})?$', b.split('\n')[0])
        if m and not b.startswith('```'):
            level = len(m.group(1))
            if level == 1:
                ch += 1; sec = sub = 0; num = '%d' % ch
            elif level == 2:
                sec += 1; sub = 0; num = '%d.%d' % (ch, sec)
            else:
                sub += 1; num = '%d.%d.%d' % (ch, sec, sub)
            if m.group(3):
                refs['sec'][m.group(3)] = num
        elif b.startswith('!fig '):
            fig += 1
            label = b[5:].split('|')[0].strip()
            refs['fig'][label] = str(fig)
    return refs


def list_flowable(lines, refs):
    """Bulleted or numbered list, with nested items (two spaces of indentation)."""
    items = []   # (level, numbered, text)
    for line in lines:
        indent = len(line) - len(line.lstrip(' '))
        s = line.strip()
        m = re.match(r'^(-|\d+\.)\s+(.*)$', s)
        if m:
            items.append([indent // 2, m.group(1) != '-', m.group(2), m.group(1)])
        elif items:
            items[-1][2] += ' ' + s

    def build(i, level):
        out = []
        numbered = items[i][1]
        first = items[i][3].rstrip('.') if numbered else None
        while i < len(items) and items[i][0] >= level:
            if items[i][0] > level:
                sub, i = build(i, items[i][0])
                out[-1].append(sub)
                continue
            out.append([Paragraph(inline(items[i][2], refs), ST['bullet'])])
            i += 1
        lf = ListFlowable([ListItem(x if len(x) > 1 else x[0], leftIndent=14 + 4 * level) for x in out],
                          bulletType='1' if numbered else 'bullet', start=first if numbered else None,
                          bulletFormat='%s.' if numbered else None,
                          bulletFontName=SANS, bulletFontSize=9 if numbered else 7,
                          leftIndent=14 + 4 * level, spaceBefore=1, spaceAfter=4,
                          bulletColor=RED if not numbered else colors.black)
        return lf, i
    lf, _ = build(0, items[0][0])
    return lf


def table_flowable(lines, widths, refs):
    rows = []
    for line in lines:
        cells = [c.strip() for c in line.strip().strip('|').split('|')]
        rows.append(cells)
    data = []
    for r, cells in enumerate(rows):
        data.append([Paragraph(inline(c, refs), ST['cellh'] if r == 0 else ST['cell']) for c in cells])
    n = len(rows[0])
    if widths:
        cw = [w * cm for w in widths]
    else:
        cw = [TEXT_W / n] * n
    t = Table(data, colWidths=cw, repeatRows=1, hAlign='LEFT')
    t.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), RED),
        ('VALIGN', (0, 0), (-1, -1), 'TOP'),
        ('GRID', (0, 0), (-1, -1), 0.4, colors.HexColor('#b0b0b0')),
        ('ROWBACKGROUNDS', (0, 1), (-1, -1), [colors.white, colors.HexColor('#f6f1f0')]),
        ('LEFTPADDING', (0, 0), (-1, -1), 4), ('RIGHTPADDING', (0, 0), (-1, -1), 4),
        ('TOPPADDING', (0, 0), (-1, -1), 2.5), ('BOTTOMPADDING', (0, 0), (-1, -1), 2.5),
    ]))
    return t


def story_of(text, refs):
    story = []
    ch = sec = sub = fig = 0
    for b in blocks_of(text):
        first = b.split('\n')[0]
        m = re.match(r'^(#{1,3}) (.*?)(?:\s*\{#([\w.-]+)\})?$', first)
        if b.startswith('```'):
            code = '\n'.join(b.split('\n')[1:-1])
            story.append(CodeBlock(code))
            story.append(Spacer(1, 7))
        elif m:
            level, title = len(m.group(1)), m.group(2)
            if level == 1:
                ch += 1; sec = sub = 0
                story.append(PageBreak())
                story.append(ChapterTitle('%d. %s' % (ch, escape(title).upper()), 'ch%d' % ch))
                story.append(Spacer(1, 8))
            else:
                if level == 2:
                    sec += 1; sub = 0; num = '%d.%d' % (ch, sec)
                else:
                    sub += 1; num = '%d.%d.%d' % (ch, sec, sub)
                p = Paragraph('%s %s' % (num, inline(title, refs)), ST['h%d' % level])
                p.toc_level = level - 1
                p.toc_key = 's' + num
                story.append(p)
        elif b.startswith('!fig '):
            fig += 1
            label, path, width, caption = [x.strip() for x in b[5:].split('|', 3)]
            full = os.path.join(IMG, path)
            from reportlab.lib.utils import ImageReader
            iw, ih = ImageReader(full).getSize()
            w = min(float(width) * cm, TEXT_W)
            h = w * ih / iw
            maxh = PAGE_H - 7 * cm
            if h > maxh:
                h = maxh
                w = h * iw / ih
            img = Image(full, width=w, height=h)
            img.hAlign = 'CENTER'
            frame = Table([[img]], colWidths=[w + 2])
            frame.setStyle(TableStyle([('BOX', (0, 0), (-1, -1), 0.5, colors.HexColor('#999999')),
                                       ('LEFTPADDING', (0, 0), (-1, -1), 0), ('RIGHTPADDING', (0, 0), (-1, -1), 0),
                                       ('TOPPADDING', (0, 0), (-1, -1), 0), ('BOTTOMPADDING', (0, 0), (-1, -1), 0)]))
            frame.hAlign = 'CENTER'
            cap = Paragraph('<b>%s %d:</b> %s' % (W['figure'], fig, inline(caption, refs)), ST['caption'])
            story.append(KeepTogether([Spacer(1, 3), frame, cap]))
        elif b.startswith('!table'):
            lines = b.split('\n')
            widths = [float(x) for x in lines[0][6:].split()] if lines[0][6:].strip() else None
            story.append(table_flowable(lines[1:], widths, refs))
            story.append(Spacer(1, 8))
        elif b.startswith('!note '):
            p = Paragraph(inline(b[6:].replace('\n', ' '), refs), ST['note'])
            t = Table([[p]], colWidths=[TEXT_W])
            t.setStyle(TableStyle([('BACKGROUND', (0, 0), (-1, -1), NOTE_BG),
                                   ('LINEBEFORE', (0, 0), (0, -1), 3, RED),
                                   ('LEFTPADDING', (0, 0), (-1, -1), 8), ('RIGHTPADDING', (0, 0), (-1, -1), 8),
                                   ('TOPPADDING', (0, 0), (-1, -1), 5), ('BOTTOMPADDING', (0, 0), (-1, -1), 5)]))
            story.append(t)
            story.append(Spacer(1, 8))
        elif b.strip() == '!pagebreak':
            story.append(PageBreak())
        elif re.match(r'^\s*(-|\d+\.)\s', first):
            story.append(list_flowable(b.split('\n'), refs))
        else:
            story.append(Paragraph(inline(' '.join(l.strip() for l in b.split('\n')), refs), ST['body']))
    return story


def title_page(guide, refs):
    """Title box and abstract box, as the cover of the original guides."""
    title = ParagraphStyle('t', fontName=ST['h1'].fontName, fontSize=22, leading=27, textColor=RED,
                           alignment=TA_CENTER)
    sub = ParagraphStyle('s', fontName=ST['h1'].fontName, fontSize=11.5, leading=15, textColor=RED,
                         alignment=TA_CENTER)
    small = ParagraphStyle('m', fontName=ST['h1'].fontName, fontSize=9.5, leading=13, textColor=RED,
                           alignment=TA_CENTER)
    box = [[Paragraph(guide['title'], title)], [Spacer(1, 12)], [Paragraph(guide['subtitle'], sub)],
           [Spacer(1, 10)], [Paragraph(guide['date'], small)], [Spacer(1, 10)],
           [Paragraph(guide['authors'], small)], [Paragraph(guide['revised'], small)]]
    t1 = Table(box, colWidths=[TEXT_W - 2 * cm])
    t1.setStyle(TableStyle([('BOX', (0, 0), (-1, -1), 1.2, RED), ('TOPPADDING', (0, 0), (-1, -1), 4),
                            ('BOTTOMPADDING', (0, 0), (-1, -1), 4), ('LEFTPADDING', (0, 0), (-1, -1), 10),
                            ('RIGHTPADDING', (0, 0), (-1, -1), 10)]))
    with open(os.path.join(HERE, guide['abstract']), encoding='utf-8') as f:
        paras = [Paragraph(inline(' '.join(p.split()), refs), ST['body']) for p in f.read().split('\n\n') if p.strip()]
    t2 = Table([[p] for p in paras], colWidths=[TEXT_W - 2 * cm])
    t2.setStyle(TableStyle([('BOX', (0, 0), (-1, -1), 0.8, RED), ('LEFTPADDING', (0, 0), (-1, -1), 12),
                            ('RIGHTPADDING', (0, 0), (-1, -1), 12), ('TOPPADDING', (0, 0), (0, 0), 14),
                            ('BOTTOMPADDING', (0, -1), (-1, -1), 14)]))
    return [Spacer(1, 1.2 * cm), t1, Spacer(1, 1.6 * cm), t2]


def preprocess(text, guide):
    """Includes the files of the !include lines and keeps the !only blocks of the guide."""
    def include(m):
        name = m.group(1).strip()
        if guide['lang'] != 'en':
            name = name.replace('.txt', '.%s.txt' % guide['lang'])
        with open(os.path.join(HERE, name), encoding='utf-8') as f:
            return f.read()
    text = re.sub(r'(?m)^!include (.+)$', include, text)
    out, keep = [], True
    for line in text.split('\n'):
        m = re.match(r'^!only (.+)$', line.strip())
        # a directive line ends the paragraph before it, as a blank line
        if m:
            keep = bool({t.strip() for t in m.group(1).split(',')} & guide['tags'])
            out.append('')
            continue
        if line.strip() == '!end':
            keep = True
            out.append('')
            continue
        if keep:
            out.append(line)
    return '\n'.join(out)


def build(guide):
    global W
    W = WORDS[guide['lang']]
    with open(os.path.join(HERE, guide['source']), encoding='utf-8') as f:
        text = preprocess(f.read(), guide)
    refs = number_labels(blocks_of(text))
    toc = TableOfContents(levelStyles=[ST['toc1'], ST['toc2'], ST['toc3']], dotsMinLevel=0)
    story = title_page(guide, refs)
    story += [PageBreak(), Paragraph(W['index'], ST['h1']), Spacer(1, 6), toc]
    story += story_of(text, refs)
    out = os.path.join(OUT, guide['output'])
    doc = GuideDoc(out, guide)
    doc.multiBuild(list(story))
    # second build with the total number of pages in the footers
    doc.total_pages = doc.page
    story = title_page(guide, refs) + [PageBreak(), Paragraph(W['index'], ST['h1']), Spacer(1, 6),
                                       TableOfContents(levelStyles=[ST['toc1'], ST['toc2'], ST['toc3']],
                                                       dotsMinLevel=0)] + story_of(text, refs)
    doc2 = GuideDoc(out, guide)
    doc2.total_pages = doc.total_pages
    doc2.multiBuild(story)
    print('%s: %d pages, %d figures' % (out, doc2.page, len(refs['fig'])))


if __name__ == '__main__':
    wanted = [a.lower() for a in sys.argv[1:]]
    for g in GUIDES:
        if not wanted or all(w in g['source'].lower() for w in wanted):
            build(g)
