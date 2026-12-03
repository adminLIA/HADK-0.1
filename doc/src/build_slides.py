#!/usr/bin/env python3
"""Builds the presentations of doc/presentaciones from the decks of doc/src/slides_es.py.

    python3 doc/src/build_slides.py            (all the presentations)
    python3 doc/src/build_slides.py IAF        (the ones whose name contains it)

Each deck gives a PowerPoint file (.pptx, editable, with the speaker notes) and
a PDF file with the same slides. Needs Python 3 with reportlab and python-pptx
(pip install reportlab python-pptx). The images are those of the guides, in
doc/src/img.

The layout is computed once, with the metrics of Arial and Courier New, and
both files draw the same boxes: the text of a box is sized so that it fits in
it, and the PowerPoint file does not resize it (autofit off).

Markup of the texts: **bold**, *italic* and `code`.
"""

import copy
import os
import re
import sys
import uuid

from PIL import Image as PILImage
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas as pdfcanvas

HERE = os.path.dirname(os.path.abspath(__file__))
IMG = os.path.join(HERE, 'img')
OUT = os.path.join(os.path.dirname(HERE), 'presentaciones')

# ── canvas, colours and type ─────────────────────────────────────────────────
# 16:9, in inches; the colours are those of the editor (ingenias.editor.IDKTheme)

W, H = 13.333, 7.5
M = 0.6                      # side margins
CT, CB = 1.5, 6.65           # top and bottom of the content of a content slide

C = dict(navy='1A2236', navy2='26324D', blue='1464C8', amber='DC8C28', ink='1F2937', muted='5B6475',
         tint='EEF3FB', tint2='F6F8FC', line='D5DCE8', white='FFFFFF', ice='C9D8F0', soft='8FA3C7',
         code='1A2236', codefg='E8EEF8')

SANS, SANS_B, SANS_I, MONO, MONO_B = 'Arial', 'Arial-Bold', 'Arial-Italic', 'CourierNew', 'CourierNew-Bold'
FONT_DIRS = ['/System/Library/Fonts/Supplemental', '/Library/Fonts', 'C:/Windows/Fonts',
             '/usr/share/fonts/truetype/msttcorefonts']


def register_fonts():
    """Arial and Courier New; without them Helvetica and Courier, which have the same metrics."""
    global SANS, SANS_B, SANS_I, MONO, MONO_B

    def find(name):
        for d in FONT_DIRS:
            if os.path.exists(os.path.join(d, name)):
                return os.path.join(d, name)
        return None
    files = [find(n) for n in ('Arial.ttf', 'Arial Bold.ttf', 'Arial Italic.ttf', 'Courier New.ttf',
                               'Courier New Bold.ttf')]
    if all(files):
        for name, f in zip((SANS, SANS_B, SANS_I, MONO, MONO_B), files):
            pdfmetrics.registerFont(TTFont(name, f))
    else:
        SANS, SANS_B, SANS_I, MONO, MONO_B = 'Helvetica', 'Helvetica-Bold', 'Helvetica-Oblique', 'Courier', \
            'Courier-Bold'


def pdf_font(bold, mono, italic=False):
    if mono:
        return MONO_B if bold else MONO
    return SANS_B if bold else (SANS_I if italic else SANS)


# ── text ─────────────────────────────────────────────────────────────────────

class Para:
    """A paragraph: runs (text, bold, mono), size in points, colour, bullet level (None: no bullet)."""

    def __init__(self, text, size, color=C['ink'], bold=False, mono=False, bullet=None, align='l',
                 after=None, lh=1.2, runs=None):
        self.runs = runs if runs is not None else parse(text, bold, mono)
        self.size, self.color, self.bullet, self.align, self.lh = size, color, bullet, align, lh
        self.after = size * 0.45 if after is None else after

    @property
    def indent(self):
        """Left margin of the text of the paragraph, in inches."""
        if self.bullet is None:
            return 0
        return 0.34 * self.size / 18 + (0.42 if self.bullet else 0)


def parse(text, bold=False, mono=False):
    """Runs (text, bold, mono, italic) of a text with **bold**, *italic* and `code`."""
    runs = []
    for part in re.split(r'(\*\*.+?\*\*|`[^`]+`|(?<![\w.*])\*(?=\S)[^*]+?(?<=\S)\*(?![\w*]))', text):
        if not part:
            continue
        if part.startswith('**'):
            runs.append((part[2:-2], True, mono, False))
        elif part.startswith('`'):
            runs.append((part[1:-1], bold, True, False))
        elif part.startswith('*') and part.endswith('*') and len(part) > 2:
            runs.append((part[1:-1], bold, mono, True))
        else:
            runs.append((part, bold, mono, False))
    return runs


CUT = [False]          # set when a word had to be cut: the text does not fit at that size


def width(text, size, bold, mono, italic=False):
    return pdfmetrics.stringWidth(text, pdf_font(bold, mono, italic), size) / 72


def wrap(para, w):
    """The lines of a paragraph in a width w (inches): each line is a list of runs."""
    w = (w - para.indent) * 0.97          # slack: PowerPoint does not break the lines in the same place
    tokens = []
    for text, b, m, it in para.runs:
        for t in re.findall(r'\S+\s*|\s+', text):
            tokens.append((t, b, m, it))
    lines, line, lw = [], [], 0
    for t, b, m, it in tokens:
        tw = width(t.rstrip(), para.size, b, m, it)
        if line and lw + tw > w:
            lines.append(line)
            line, lw = [], 0
            if not t.strip():
                continue
        while tw > w and len(t) > 1:          # a word longer than the line: cut it
            CUT[0] = True
            n = len(t)
            while n > 1 and width(t[:n], para.size, b, m, it) > w:
                n -= 1
            lines.append([(t[:n], b, m, it)])
            t = t[n:]
            tw = width(t.rstrip(), para.size, b, m, it)
        line.append((t, b, m, it))
        lw += width(t, para.size, b, m, it)
    if line:
        lines.append(line)
    return lines or [[('', False, False, False)]]


def text_height(paras, w):
    """Height of the paragraphs in a width w; very large if a word does not fit in a line."""
    CUT[0] = False
    h = 0
    for i, p in enumerate(paras):
        h += len(wrap(p, w)) * p.size * p.lh / 72
        if i < len(paras) - 1:
            h += p.after / 72
    return 99 if CUT[0] else h


def fit(make, w, h, sizes):
    """The paragraphs make(size) of the largest size that fits in w x h; the smallest one if none fits."""
    for s in sizes:
        paras = make(s)
        if text_height(paras, w) <= h:
            return paras, s
    print(f'  WARNING: text does not fit in {w:.2f} x {h:.2f} in at {sizes[-1]} pt: '
          f'{paras[0].runs[0][0][:50] if paras and paras[0].runs else ""!r}')
    return paras, sizes[-1]


# ── elements of a slide ──────────────────────────────────────────────────────

class Text:
    def __init__(self, x, y, w, h, paras, valign='t', role=None, name=None):
        self.x, self.y, self.w, self.h, self.paras, self.valign, self.role = x, y, w, h, paras, valign, role
        self.name = name


class Box:
    def __init__(self, x, y, w, h, fill, line=None, r=0, shadow=False, oval=False, name=None):
        self.x, self.y, self.w, self.h, self.fill, self.line, self.r = x, y, w, h, fill, line, r
        self.shadow, self.oval, self.name = shadow, oval, name


class Arrow:
    def __init__(self, x, y, w, h, fill, name=None):
        self.x, self.y, self.w, self.h, self.fill, self.name = x, y, w, h, fill, name


class Pic:
    def __init__(self, path, x, y, w, h, name=None, frame=True):
        self.path, self.x, self.y, self.w, self.h, self.name, self.frame = path, x, y, w, h, name, frame


class Tbl:
    """A table: column widths, rows of cells (lists of Para) and their heights; the first row is the header."""

    def __init__(self, x, y, colw, rows, heights, fills, pad=0.12):
        self.x, self.y, self.colw, self.rows, self.heights, self.fills, self.pad = x, y, colw, rows, heights, fills, pad


class Slide:
    def __init__(self, kind, title, notes, section):
        self.kind, self.title, self.notes, self.section = kind, title, notes, section
        self.items = []
        self.bg = C['navy'] if kind in ('title', 'section', 'closing') else C['white']

    def add(self, *items):
        self.items.extend(items)


def aspect(name):
    pw, ph = PILImage.open(os.path.join(IMG, name)).size
    return pw / ph


def place_image(name, x, y, w, h, align='c'):
    """The box of an image fitted in x, y, w, h, keeping its proportions (screenshots are not enlarged much)."""
    path = os.path.join(IMG, name)
    pw, ph = PILImage.open(path).size
    s = min(w / pw, h / ph, 1.6 / 96)     # at most 1.6 times its size at 96 dpi
    iw, ih = pw * s, ph * s
    ix = x + (w - iw) / 2 if align == 'c' else (x if align == 'l' else x + w - iw)
    return Pic(path, ix, y + (h - ih) / 2, iw, ih, name=name)


# ── decks: the kinds of slide ────────────────────────────────────────────────

class Deck:
    def __init__(self, name, short, title, notes=''):
        self.name, self.short, self.title = name, short, title
        self.slides, self.section = [], None

    def _slide(self, kind, title, notes):
        s = Slide(kind, title, notes, self.section)
        self.slides.append(s)
        return s

    def _title(self, s, title):
        paras, _ = fit(lambda z: [Para(title, z, C['navy'], bold=True, after=0, lh=1.1)], W - 2 * M, 0.8,
                       [32, 30, 28, 26])
        s.add(Text(M, 0.45, W - 2 * M, 0.8, paras, valign='m', role='title'))

    # title slide of the deck
    def cover(self, kicker, title, subtitle, image, meta, notes=''):
        s = self._slide('title', title, notes)
        s.add(Box(0, 0, W, H, C['navy'], name='Fondo'))
        lw = 5.9
        s.add(Text(M, 1.35, lw, 0.45, [Para(kicker.upper(), 15, C['amber'], bold=True, after=0)], name='Antetítulo'))
        paras, _ = fit(lambda z: [Para(title, z, C['white'], bold=True, lh=1.05, after=0)], lw, 2.3, [46, 42, 38, 34])
        s.add(Text(M, 1.85, lw, 2.3, paras, valign='m', role='title'))
        paras, _ = fit(lambda z: [Para(subtitle, z, C['ice'], after=0)], lw, 1.3, [22, 20, 18])
        s.add(Text(M, 4.35, lw, 1.3, paras, name='Subtítulo'))
        s.add(Text(M, 6.35, lw, 0.7, [Para(m, 13, C['soft'], after=2) for m in meta], name='Datos'))
        bx, by, bw, bh = 6.75, 0.9, W - 6.75 - 0.35, 5.7
        pic = place_image(image, bx + 0.3, by + 0.3, bw - 0.6, bh - 0.6)
        s.add(Box(pic.x - 0.22, pic.y - 0.22, pic.w + 0.44, pic.h + 0.44, C['navy2'], r=0.18, name='Marco'))
        s.add(pic)
        s.add(Box(pic.x + pic.w - 0.32, pic.y - 0.5, 0.64, 0.64, C['amber'], oval=True, name='Círculo'))

    def section_slide(self, title, text, notes=''):
        n = sum(1 for s in self.slides if s.kind == 'section') + 1
        self.section = title
        s = self._slide('section', title, notes)
        s.add(Box(0, 0, W, H, C['navy'], name='Fondo'))
        s.add(Box(M, 2.6, 1.5, 1.5, C['amber'], oval=True, name='Círculo'))
        s.add(Text(M, 2.6, 1.5, 1.5, [Para(str(n), 54, C['white'], bold=True, align='c', after=0, lh=1.0)],
                   valign='m', name='Número'))
        paras, _ = fit(lambda z: [Para(title, z, C['white'], bold=True, after=0, lh=1.05)], 9.6, 1.1, [42, 38, 34])
        s.add(Text(M + 2.0, 2.45, 9.6, 1.1, paras, valign='b', role='title'))
        paras, _ = fit(lambda z: [Para(text, z, C['ice'], after=0)], 9.6, 1.5, [22, 20, 18])
        s.add(Text(M + 2.0, 3.7, 9.6, 1.5, paras, name='Resumen'))

    def agenda(self, items, notes=''):
        s = self._slide('content', 'Contenido', notes)
        self._title(s, 'Contenido')
        per = (len(items) + 1) // 2
        rows = max(per, 4)
        rh = min(0.95, (CB - CT) / rows)
        cw = (W - 2 * M - 0.5) / 2
        for i, it in enumerate(items):
            col, row = divmod(i, per)
            x, y = M + col * (cw + 0.5), CT + 0.1 + row * rh
            d = 0.56
            s.add(Box(x, y + (rh - d) / 2 - 0.05, d, d, C['blue'], oval=True, name=f'Círculo {i + 1}'))
            s.add(Text(x, y + (rh - d) / 2 - 0.05, d, d, [Para(str(i + 1), 18, C['white'], bold=True, align='c',
                                                               after=0, lh=1.0)], valign='m', name=f'Número {i + 1}'))
            s.add(Text(x + d + 0.25, y, cw - d - 0.25, rh - 0.1, [Para(it, 21, C['ink'], after=0)], valign='m',
                       name=f'Apartado {i + 1}'))

    def cards(self, title, cards, cols=None, intro=None, notes='', numbered=True):
        """Cards in a grid: (heading, text)."""
        s = self._slide('content', title, notes)
        self._title(s, title)
        y0 = CT
        if intro:
            paras, _ = fit(lambda z: [Para(intro, z, C['muted'], after=0)], W - 2 * M, 0.9, [19, 18, 17, 16])
            ih = text_height(paras, W - 2 * M)
            s.add(Text(M, y0, W - 2 * M, ih + 0.05, paras, name='Introducción'))
            y0 += ih + 0.3
        n = len(cards)
        cols = cols or (n if n <= 3 else (2 if n == 4 else 3))
        nrows = (n + cols - 1) // cols
        gap = 0.3
        cw = (W - 2 * M - gap * (cols - 1)) / cols
        ch = (CB - y0 - gap * (nrows - 1)) / nrows
        pad, d = 0.28, 0.5
        hw = cw - 2 * pad - d - 0.18
        tw = cw - 2 * pad

        def body(z):
            return [[Para(t, z, C['ink'], after=z * 0.35) for t in (txt if isinstance(txt, list) else [txt])]
                    for _, txt in cards]

        def heads(z):
            return [[Para(h, z, C['navy'], bold=True, after=0, lh=1.1)] for h, _ in cards]
        hsize = next((z for z in (22, 21, 20, 19, 18, 17, 16, 15)
                      if all(text_height(p, hw) <= d + 0.25 for p in heads(z))), 15)
        hh = max(max(text_height(p, hw) for p in heads(hsize)), d)
        size = next((z for z in (22, 21, 20, 19, 18, 17, 16, 15, 14)
                     if all(text_height(p, tw) <= ch - 2 * pad - hh - 0.2 for p in body(z))), None)
        if size is None:
            size = 14
            print(f'  WARNING: cards of {title!r} do not fit')
        for i, ((head, _), hp, bp) in enumerate(zip(cards, heads(hsize), body(size))):
            r, c = divmod(i, cols)
            x, y = M + c * (cw + gap), y0 + r * (ch + gap)
            s.add(Box(x, y, cw, ch, C['tint'], r=0.12, name=f'Tarjeta {i + 1}'))
            s.add(Box(x + pad, y + pad, d, d, C['amber'], oval=True, name=f'Círculo {i + 1}'))
            if numbered:
                s.add(Text(x + pad, y + pad, d, d, [Para(str(i + 1), 17, C['white'], bold=True, align='c', after=0,
                                                       lh=1.0)], valign='m', name=f'Número {i + 1}'))
            s.add(Text(x + pad + d + 0.18, y + pad, hw, hh, hp, valign='m', name=f'Encabezado {i + 1}'))
            s.add(Text(x + pad, y + pad + hh + 0.2, tw, ch - 2 * pad - hh - 0.2, bp, name=f'Texto {i + 1}'))

    def _bullets(self, items, size, color=C['ink']):
        paras = []
        for it in items:
            if isinstance(it, tuple):
                paras.append(Para(it[0], size, color, bullet=0, after=size * 0.25))
                for sub in it[1]:
                    paras.append(Para(sub, size - 2, C['muted'], bullet=1, after=size * 0.25))
                paras[-1].after = size * 0.55
            else:
                paras.append(Para(it, size, color, bullet=0, after=size * 0.55))
        return paras

    def _image_area(self, s, image, x, y, w, h, caption=None, align='c'):
        ch = 0
        if caption:
            cp = [Para(caption, 13, C['muted'], after=0)]
            ch = text_height(cp, w) + 0.12
        pic = place_image(image, x, y, w, h - ch, align)
        s.add(pic)
        if caption:
            s.add(Text(pic.x if align != 'c' else x, pic.y + pic.h + 0.12, w if align == 'c' else max(pic.w, 3.5),
                       ch, [Para(caption, 13, C['muted'], after=0, align='c' if align == 'c' else 'l')],
                       name='Pie de imagen'))
        return pic

    def bullets(self, title, items, image=None, caption=None, text_w=5.4, notes='', intro=None):
        s = self._slide('content', title, notes)
        self._title(s, title)
        if image and aspect(image) > 3:
            ih = min((W - 2 * M) / aspect(image), 2.3) + 0.45
            paras, _ = fit(lambda z: self._bullets(items, z), W - 2 * M, CB - CT - ih - 0.3,
                           [21, 20, 19, 18, 17, 16, 15])
            s.add(Text(M, CT, W - 2 * M, CB - CT - ih - 0.3, paras, name='Texto'))
            self._image_area(s, image, M, CB - ih, W - 2 * M, ih, caption)
            return
        tw = text_w if image else W - 2 * M
        y0 = CT
        if intro:
            paras, _ = fit(lambda z: [Para(intro, z, C['muted'], after=0)], tw, 1.0, [19, 18, 17])
            ih = text_height(paras, tw)
            s.add(Text(M, y0, tw, ih + 0.05, paras, name='Introducción'))
            y0 += ih + 0.3
        paras, _ = fit(lambda z: self._bullets(items, z), tw, CB - y0, [21, 20, 19, 18, 17, 16, 15])
        s.add(Text(M, y0, tw, CB - y0, paras, name='Texto'))
        if image:
            ix = M + tw + 0.5
            self._image_area(s, image, ix, CT, W - M - ix, CB - CT, caption)

    def image(self, title, image, caption=None, points=None, notes='', points_w=3.9):
        """An image with numbered notes beside it, or below it when the image is very wide."""
        s = self._slide('content', title, notes)
        self._title(s, title)
        if points and aspect(image) > 2.4:
            ph = 1.35
            self._image_area(s, image, M, CT, W - 2 * M, CB - CT - ph - 0.35, caption)
            self._points_row(s, points, M, CB - ph, W - 2 * M, ph)
            return
        iw = W - 2 * M - (points_w + 0.45 if points else 0)
        self._image_area(s, image, M, CT, iw, CB - CT, caption)
        if points:
            self._points(s, points, W - M - points_w, CT, points_w, CB - CT)

    def _points_row(self, s, points, x, y, w, h):
        """Numbered notes in a row."""
        n, gap, d = len(points), 0.4, 0.42
        cw = (w - gap * (n - 1)) / n
        tw = cw - d - 0.2
        size = next((z for z in (19, 18, 17, 16, 15, 14) if all(text_height([Para(p, z)], tw) <= h for p in points)), 14)
        for i, p in enumerate(points):
            cx = x + i * (cw + gap)
            s.add(Box(cx, y, d, d, C['amber'], oval=True, name=f'Círculo {i + 1}'))
            s.add(Text(cx, y, d, d, [Para(str(i + 1), 15, C['white'], bold=True, align='c', after=0, lh=1.0)],
                       valign='m', name=f'Número {i + 1}'))
            s.add(Text(cx + d + 0.2, y, tw, h, [Para(p, size, C['ink'], after=0)], name=f'Nota {i + 1}'))

    def _points(self, s, points, x, y, w, h):
        """Numbered notes beside an image."""
        d = 0.42
        tw = w - d - 0.2
        size = next((z for z in (18, 17, 16, 15, 14)
                     if sum(text_height([Para(p, z)], tw) for p in points) + 0.3 * (len(points) - 1) <= h), 14)
        hs = [max(text_height([Para(p, size)], tw), d) for p in points]
        cy = y + (h - sum(hs) - 0.3 * (len(points) - 1)) / 2
        for i, (p, ph) in enumerate(zip(points, hs)):
            s.add(Box(x, cy, d, d, C['amber'], oval=True, name=f'Círculo {i + 1}'))
            s.add(Text(x, cy, d, d, [Para(str(i + 1), 15, C['white'], bold=True, align='c', after=0, lh=1.0)],
                       valign='m', name=f'Número {i + 1}'))
            s.add(Text(x + d + 0.2, cy, tw, ph, [Para(p, size, C['ink'], after=0)], name=f'Nota {i + 1}'))
            cy += ph + 0.3

    def steps(self, title, steps, image=None, caption=None, text_w=6.3, cols=1, notes='', start=1, intro=None):
        """Numbered steps: (heading, text) or text."""
        s = self._slide('content', title, notes)
        self._title(s, title)
        y0 = CT
        tw_all = text_w if image else W - 2 * M
        if intro:
            paras, _ = fit(lambda z: [Para(intro, z, C['muted'], after=0)], tw_all, 1.0, [19, 18, 17])
            ih = text_height(paras, tw_all)
            s.add(Text(M, y0, tw_all, ih + 0.05, paras, name='Introducción'))
            y0 += ih + 0.3
        gap = 0.5
        colw = (tw_all - gap * (cols - 1)) / cols
        per = (len(steps) + cols - 1) // cols
        d = 0.46
        tw = colw - d - 0.22

        def para_of(st, z):
            if isinstance(st, tuple):
                return [Para(st[0], z, C['navy'], bold=True, after=z * 0.15), Para(st[1], z - 1, after=0)]
            return [Para(st, z, after=0)]

        def total(z, chunk):
            return sum(max(text_height(para_of(st, z), tw), d) for st in chunk) + 0.26 * (len(chunk) - 1)
        chunks = [steps[i * per:(i + 1) * per] for i in range(cols)]
        size = next((z for z in (21, 20, 19, 18, 17, 16, 15) if all(total(z, ch) <= CB - y0 for ch in chunks)), 15)
        if all(total(size, ch) > CB - y0 for ch in chunks):
            print(f'  WARNING: steps of {title!r} do not fit')
        for c, chunk in enumerate(chunks):
            x = M + c * (colw + gap)
            spare = (CB - y0 - total(size, chunk))
            g = 0.26 + min(spare / max(len(chunk) - 1, 1), 0.25) if len(chunk) > 1 else 0
            y = y0
            for i, st in enumerate(chunk):
                n = start + c * per + i
                ps = para_of(st, size)
                ph = max(text_height(ps, tw), d)
                s.add(Box(x, y, d, d, C['amber'], oval=True, name=f'Círculo {n}'))
                s.add(Text(x, y, d, d, [Para(str(n), 16, C['white'], bold=True, align='c', after=0, lh=1.0)],
                           valign='m', name=f'Número {n}'))
                s.add(Text(x + d + 0.22, y + 0.02, tw, ph, ps, name=f'Paso {n}'))
                y += ph + g
        if image:
            ix = M + tw_all + 0.5
            self._image_area(s, image, ix, CT, W - M - ix, CB - CT, caption)

    def table(self, title, header, rows, widths, intro=None, notes='', sizes=(18, 17, 16, 15, 14, 13), after=None):
        s = self._slide('content', title, notes)
        self._title(s, title)
        y0 = CT
        if intro:
            paras, _ = fit(lambda z: [Para(intro, z, C['muted'], after=0)], W - 2 * M, 1.0, [19, 18, 17])
            ih = text_height(paras, W - 2 * M)
            s.add(Text(M, y0, W - 2 * M, ih + 0.05, paras, name='Introducción'))
            y0 += ih + 0.3
        foot_h = 0
        if after:
            fp, _ = fit(lambda z: [Para(after, z, C['muted'], after=0)], W - 2 * M, 0.9, [17, 16, 15])
            foot_h = text_height(fp, W - 2 * M) + 0.3
        total_w = W - 2 * M
        colw = [total_w * f / sum(widths) for f in widths]
        pad, vpad = 0.14, 0.09

        def build(z):
            cells = [[[Para(h, z, C['white'], bold=True, after=0, lh=1.15)] for h in header]]
            for r in rows:
                cells.append([[Para(t, z, C['navy'] if j == 0 else C['ink'], bold=(j == 0), after=z * 0.3, lh=1.15)
                               for t in (cell if isinstance(cell, list) else [cell])]
                              for j, cell in enumerate(r)])
            hs = [max(text_height(c, colw[j] - 2 * pad) for j, c in enumerate(row)) + 2 * vpad for row in cells]
            return cells, hs
        for z in sizes:
            cells, hs = build(z)
            if sum(hs) <= CB - y0 - foot_h:
                break
        else:
            print(f'  WARNING: table of {title!r} does not fit')
        fills = [[C['navy']] * len(header)] + [[C['tint'] if i % 2 == 0 else C['tint2']] * len(header)
                                               for i in range(len(rows))]
        s.add(Tbl(M, y0, colw, cells, hs, fills, pad))
        if after:
            s.add(Text(M, y0 + sum(hs) + 0.3, W - 2 * M, foot_h, fp, name='Nota'))

    def code(self, title, code, items=None, image=None, caption=None, code_w=None, notes='', label=None,
             sizes=(20, 19, 18, 17, 16, 15, 14, 13, 12), below=False):
        """A code box with bullets (items) or an image beside it, or the bullets below it (below)."""
        s = self._slide('content', title, notes)
        self._title(s, title)
        lines = code.strip('\n').split('\n')
        side = (items or image) and not below
        cw = code_w or (7.6 if side else W - 2 * M)
        pad = 0.3
        below_h = 0
        if below and items:
            bp, _ = fit(lambda q: self._bullets(items, q), W - 2 * M, 1.9, [20, 19, 18, 17, 16])
            below_h = text_height(bp, W - 2 * M) + 0.35
        avail_h = CB - CT - 2 * pad - (0.45 if label else 0) - below_h

        def make(z):
            return [Para('', z, C['codefg'], after=0, lh=1.25, runs=[(ln, False, True, False)]) for ln in lines]
        for z in sizes:
            paras = make(z)
            if (max(width(ln, z, False, True) for ln in lines) <= (cw - 2 * pad) * 0.97
                    and text_height(paras, cw - 2 * pad) <= avail_h):
                break
        else:
            print(f'  WARNING: code of {title!r} does not fit')
        if z < 14:
            print(f'  NOTE: code of {title!r} at {z} pt')
        # lines too long are not wrapped in a code box: the box is made higher only if it fits
        ch = min(text_height(paras, cw - 2 * pad) + 2 * pad, CB - CT - (0.45 if label else 0))
        y = CT
        if label:
            s.add(Text(M, y, cw, 0.35, [Para(label, 14, C['muted'], bold=True, after=0)], name='Etiqueta'))
            y += 0.45
        s.add(Box(M, y, cw, ch, C['code'], r=0.1, name='Fondo del código'))
        s.add(Text(M + pad, y + pad, cw - 2 * pad, ch - 2 * pad, paras, name='Código'))
        x2 = M + cw + 0.45
        w2 = W - M - x2
        if below:
            if items:
                s.add(Text(M, y + ch + 0.35, W - 2 * M, below_h, bp, name='Texto'))
        elif items and image:
            pic_h = (CB - CT) * 0.5
            paras, _ = fit(lambda q: self._bullets(items, q), w2, CB - CT - pic_h - 0.3, [19, 18, 17, 16, 15])
            s.add(Text(x2, CT, w2, CB - CT - pic_h - 0.3, paras, name='Texto'))
            self._image_area(s, image, x2, CB - pic_h, w2, pic_h, caption)
        elif items:
            paras, _ = fit(lambda q: self._bullets(items, q), w2, CB - CT, [20, 19, 18, 17, 16, 15])
            s.add(Text(x2, CT, w2, CB - CT, paras, name='Texto'))
        elif image:
            self._image_area(s, image, x2, CT, w2, CB - CT, caption)

    def flow(self, title, boxes, note=None, notes=''):
        """Boxes from left to right joined with arrows: (heading, text)."""
        s = self._slide('content', title, notes)
        self._title(s, title)
        n = len(boxes)
        aw = 0.45
        gap = 0.2
        bw = (W - 2 * M - n * 0 - (n - 1) * (aw + 2 * gap)) / n
        note_h = 0
        if note:
            np_, _ = fit(lambda z: [Para(note, z, C['ink'], after=0)], W - 2 * M - 0.6, 1.4, [19, 18, 17, 16])
            note_h = text_height(np_, W - 2 * M - 0.6) + 0.5
        bh = CB - CT - (note_h + 0.4 if note else 0)
        pad, d = 0.28, 0.5

        def heads(z):
            return [[Para(h, z, C['navy'], bold=True, after=0, lh=1.1)] for h, _ in boxes]

        def body(z):
            return [[Para(t, z, C['ink'], after=z * 0.35) for t in (txt if isinstance(txt, list) else [txt])]
                    for _, txt in boxes]
        hw = bw - 2 * pad
        hsize = next((z for z in (20, 19, 18, 17, 16, 15) if all(text_height(p, hw) <= 0.9 for p in heads(z))), 15)
        hh = max(text_height(p, hw) for p in heads(hsize))
        size = next((z for z in (19, 18, 17, 16, 15, 14)
                     if all(text_height(p, hw) <= bh - 2 * pad - d - 0.2 - hh - 0.15 for p in body(z))), 14)
        for i, ((h, _), hp, bp) in enumerate(zip(boxes, heads(hsize), body(size))):
            x = M + i * (bw + aw + 2 * gap)
            s.add(Box(x, CT, bw, bh, C['tint'], r=0.12, name=f'Etapa {i + 1}'))
            s.add(Box(x + pad, CT + pad, d, d, C['amber'], oval=True, name=f'Círculo {i + 1}'))
            s.add(Text(x + pad, CT + pad, d, d, [Para(str(i + 1), 17, C['white'], bold=True, align='c', after=0,
                                                     lh=1.0)], valign='m', name=f'Número {i + 1}'))
            ty = CT + pad + d + 0.2
            s.add(Text(x + pad, ty, hw, hh, hp, name=f'Encabezado {i + 1}'))
            s.add(Text(x + pad, ty + hh + 0.15, hw, bh - (ty - CT) - hh - 0.15 - pad, bp, name=f'Texto {i + 1}'))
            if i < n - 1:
                s.add(Arrow(x + bw + gap, CT + bh / 2 - 0.3, aw, 0.6, C['blue'], name=f'Flecha {i + 1}'))
        if note:
            ny = CB - note_h
            s.add(Box(M, ny, W - 2 * M, note_h, C['white'], line=C['line'], r=0.1, name='Marco de la nota'))
            s.add(Text(M + 0.3, ny + 0.25, W - 2 * M - 0.6, note_h - 0.5, np_, valign='m', name='Nota'))

    def closing(self, title, items, meta=None, notes=''):
        s = self._slide('closing', title, notes)
        s.add(Box(0, 0, W, H, C['navy'], name='Fondo'))
        s.add(Text(M, 0.8, W - 2 * M, 1.0, [Para(title, 40, C['white'], bold=True, after=0)], valign='m',
                   role='title'))
        d = 0.46
        tw = W - 2 * M - d - 0.3
        size = next((z for z in (21, 20, 19, 18, 17, 16)
                     if sum(max(text_height([Para(t, z)], tw), d) for t in items) + 0.3 * (len(items) - 1)
                     <= 4.3), 16)
        y = 2.2
        for i, t in enumerate(items):
            ps = [Para(t, size, C['ice'], after=0)]
            ph = max(text_height(ps, tw), d)
            s.add(Box(M, y, d, d, C['amber'], oval=True, name=f'Círculo {i + 1}'))
            s.add(Text(M + d + 0.3, y + 0.03, tw, ph, ps, name=f'Idea {i + 1}'))
            y += ph + 0.3
        if meta:
            s.add(Text(M, 6.6, W - 2 * M, 0.5, [Para(meta, 14, C['soft'], after=0)], name='Datos'))


# ── PDF ──────────────────────────────────────────────────────────────────────

def pdf_text(c, t):
    y = t.y
    if t.valign != 't':
        th = text_height(t.paras, t.w)
        y = t.y + ((t.h - th) / 2 if t.valign == 'm' else t.h - th)
    for i, p in enumerate(t.paras):
        lh = p.size * p.lh / 72
        lines = wrap(p, t.w)
        for k, line in enumerate(lines):
            base = H - (y + lh * 0.8)
            lw = sum(width(tx if j < len(line) - 1 else tx.rstrip(), p.size, b, m, it)
                     for j, (tx, b, m, it) in enumerate(line))
            x = t.x + p.indent
            if p.align == 'c':
                x = t.x + (t.w - lw) / 2
            elif p.align == 'r':
                x = t.x + t.w - lw
            if k == 0 and p.bullet is not None:
                bchar = '•' if p.bullet == 0 else '–'
                c.setFillColor('#' + (C['amber'] if p.bullet == 0 else C['muted']))
                c.setFont(SANS_B if p.bullet == 0 else SANS, p.size)
                c.drawString((t.x + (0 if p.bullet == 0 else 0.42)) * 72, base * 72, bchar)
            c.setFillColor('#' + p.color)
            for tx, b, m, it in line:
                c.setFont(pdf_font(b, m, it), p.size)
                c.drawString(x * 72, base * 72, tx)
                x += width(tx, p.size, b, m, it)
            y += lh
        if i < len(t.paras) - 1:
            y += p.after / 72


def pdf_round_path(c, x, y, w, h, r):
    p = c.beginPath()
    p.roundRect(x * 72, (H - y - h) * 72, w * 72, h * 72, r * 72)
    return p


def build_pdf(deck, path):
    c = pdfcanvas.Canvas(path, pagesize=(W * 72, H * 72))
    c.setTitle(deck.title)
    c.setAuthor('IAg Development Kit (IADK) 1.0')
    c.setSubject(deck.title)
    section = None
    for n, s in enumerate(deck.slides, 1):
        c.setFillColor('#' + s.bg)
        c.rect(0, 0, W * 72, H * 72, stroke=0, fill=1)
        key = f's{n}'
        c.bookmarkPage(key)
        if s.section != section and s.section:
            section = s.section
            c.addOutlineEntry(section, key, level=0)
            c.addOutlineEntry(s.title, key, level=1)
        else:
            c.addOutlineEntry(s.title, key, level=1 if section else 0)
        for it in s.items:
            if isinstance(it, Box):
                if it.shadow:
                    c.setFillColor('#000000', alpha=0.10)
                    c.roundRect(it.x * 72 + 1, (H - it.y - it.h) * 72 - 3, it.w * 72, it.h * 72, it.r * 72,
                                stroke=0, fill=1)
                    c.setFillAlpha(1)
                c.setFillColor('#' + it.fill)
                if it.line:
                    c.setStrokeColor('#' + it.line)
                    c.setLineWidth(1)
                if it.oval:
                    c.ellipse(it.x * 72, (H - it.y - it.h) * 72, (it.x + it.w) * 72, (H - it.y) * 72,
                              stroke=1 if it.line else 0, fill=1)
                else:
                    c.roundRect(it.x * 72, (H - it.y - it.h) * 72, it.w * 72, it.h * 72, it.r * 72,
                                stroke=1 if it.line else 0, fill=1)
            elif isinstance(it, Arrow):
                c.setFillColor('#' + it.fill)
                x, y, w, h = it.x * 72, (H - it.y - it.h) * 72, it.w * 72, it.h * 72
                p = c.beginPath()
                p.moveTo(x, y + h * 0.3)
                p.lineTo(x + w * 0.55, y + h * 0.3)
                p.lineTo(x + w * 0.55, y)
                p.lineTo(x + w, y + h / 2)
                p.lineTo(x + w * 0.55, y + h)
                p.lineTo(x + w * 0.55, y + h * 0.7)
                p.lineTo(x, y + h * 0.7)
                p.close()
                c.drawPath(p, stroke=0, fill=1)
            elif isinstance(it, Pic):
                r = 0.08
                c.setFillColor('#000000', alpha=0.12)
                c.roundRect(it.x * 72 + 0.5, (H - it.y - it.h) * 72 - 2.5, it.w * 72, it.h * 72, r * 72,
                            stroke=0, fill=1)
                c.setFillAlpha(1)
                c.saveState()
                c.clipPath(pdf_round_path(c, it.x, it.y, it.w, it.h, r), stroke=0, fill=0)
                c.drawImage(it.path, it.x * 72, (H - it.y - it.h) * 72, it.w * 72, it.h * 72, mask='auto')
                c.restoreState()
                c.setStrokeColor('#' + C['line'])
                c.setLineWidth(0.75)
                c.drawPath(pdf_round_path(c, it.x, it.y, it.w, it.h, r), stroke=1, fill=0)
            elif isinstance(it, Tbl):
                y = it.y
                for i, (row, rh) in enumerate(zip(it.rows, it.heights)):
                    x = it.x
                    for j, (cell, cw) in enumerate(zip(row, it.colw)):
                        c.setFillColor('#' + it.fills[i][j])
                        c.rect(x * 72, (H - y - rh) * 72, cw * 72, rh * 72, stroke=0, fill=1)
                        pdf_text(c, Text(x + it.pad, y, cw - 2 * it.pad, rh, cell, valign='m'))
                        x += cw
                    y += rh
            elif isinstance(it, Text):
                pdf_text(c, it)
        if s.kind == 'content':
            footer_pdf(c, deck, n)
        c.showPage()
    c.save()


def footer_pdf(c, deck, n):
    pdf_text(c, Text(M, 7.0, 8, 0.3, [Para(deck.short, 11, C['muted'], after=0)]))
    pdf_text(c, Text(W - M - 1, 7.0, 1, 0.3, [Para(str(n), 11, C['muted'], after=0, align='r')]))


# ── PowerPoint ───────────────────────────────────────────────────────────────

def build_pptx(deck, path):
    from lxml import etree
    from pptx import Presentation
    from pptx.dml.color import RGBColor
    from pptx.enum.shapes import MSO_SHAPE
    from pptx.enum.text import MSO_ANCHOR, MSO_AUTO_SIZE, PP_ALIGN
    from pptx.oxml.ns import qn
    from pptx.opc.constants import RELATIONSHIP_TYPE as RT
    from pptx.util import Emu, Inches, Pt

    prs = Presentation()
    prs.slide_width, prs.slide_height = Inches(W), Inches(H)
    patch_theme(prs, RT)
    layouts = prs.slide_layouts
    L_TITLE, L_SECTION, L_CONTENT = layouts[0], layouts[2], layouts[5]
    for lay in (L_TITLE, L_SECTION):
        lay.background.fill.solid()
        lay.background.fill.fore_color.rgb = RGBColor.from_string(C['navy'])
    add_layout_footer(prs, L_CONTENT, deck, Inches, Pt, RGBColor, MSO_AUTO_SIZE)

    def rgb(h):
        return RGBColor.from_string(h)

    def fill_text(tf, paras, valign='t', frame=True):
        if frame:
            tf.word_wrap = True
            tf.auto_size = MSO_AUTO_SIZE.NONE
            tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0
            tf.vertical_anchor = {'t': MSO_ANCHOR.TOP, 'm': MSO_ANCHOR.MIDDLE, 'b': MSO_ANCHOR.BOTTOM}[valign]
        for i, para in enumerate(paras):
            p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
            p.alignment = {'l': PP_ALIGN.LEFT, 'c': PP_ALIGN.CENTER, 'r': PP_ALIGN.RIGHT}[para.align]
            p.line_spacing = Pt(para.size * para.lh)
            p.space_before = Pt(0)
            p.space_after = Pt(para.after if i < len(paras) - 1 else 0)
            pPr = p._p.get_or_add_pPr()
            if para.bullet is not None:
                pPr.set('marL', str(int(Inches(para.indent))))
                pPr.set('indent', str(-int(Inches(0.34 * para.size / 18 if para.bullet == 0 else 0.3))))
                bc = etree.SubElement(pPr, qn('a:buClr'))
                etree.SubElement(bc, qn('a:srgbClr')).set('val', C['amber'] if para.bullet == 0 else C['muted'])
                etree.SubElement(pPr, qn('a:buFont')).set('typeface', 'Arial')
                etree.SubElement(pPr, qn('a:buChar')).set('char', '•' if para.bullet == 0 else '–')
            else:
                pPr.set('marL', '0')
                pPr.set('indent', '0')
                etree.SubElement(pPr, qn('a:buNone'))
            for text, b, m, itl in para.runs:
                r = p.add_run()
                r.text = text
                f = r.font
                f.size = Pt(para.size)
                f.bold = b
                f.italic = itl
                f.name = 'Courier New' if m else 'Arial'
                f.color.rgb = rgb(para.color)
                r._r.get_or_add_rPr().set('lang', 'es-ES')

    def drop_placeholders(slide, keep_title=True):
        for ph in list(slide.placeholders):
            if not (keep_title and ph.placeholder_format.idx == 0):
                ph._element.getparent().remove(ph._element)

    def shadow(spPr, alpha=14000, dist=25400, blur=63500):
        for e in spPr.findall(qn('a:effectLst')):
            spPr.remove(e)
        eff = etree.SubElement(spPr, qn('a:effectLst'))
        sh = etree.SubElement(eff, qn('a:outerShdw'), blurRad=str(blur), dist=str(dist), dir='5400000',
                              algn='t', rotWithShape='0')
        clr = etree.SubElement(sh, qn('a:srgbClr'), val='000000')
        etree.SubElement(clr, qn('a:alpha'), val=str(alpha))

    sections = []
    for n, s in enumerate(deck.slides, 1):
        layout = {'title': L_TITLE, 'section': L_SECTION, 'closing': L_SECTION}.get(s.kind, L_CONTENT)
        slide = prs.slides.add_slide(layout)
        drop_placeholders(slide)
        if not sections or sections[-1][0] != (s.section or 'Inicio'):
            sections.append((s.section or 'Inicio', []))
        sections[-1][1].append(slide.slide_id)
        title_shape = slide.shapes.title
        for it in s.items:
            if isinstance(it, Box):
                if it.name == 'Fondo':
                    continue                 # the background of the layout
                shp = slide.shapes.add_shape(MSO_SHAPE.OVAL if it.oval else
                                             (MSO_SHAPE.ROUNDED_RECTANGLE if it.r else MSO_SHAPE.RECTANGLE),
                                             Inches(it.x), Inches(it.y), Inches(it.w), Inches(it.h))
                shp.fill.solid()
                shp.fill.fore_color.rgb = rgb(it.fill)
                if it.line:
                    shp.line.color.rgb = rgb(it.line)
                    shp.line.width = Pt(1)
                else:
                    shp.line.fill.background()
                if it.r and not it.oval:
                    shp.adjustments[0] = min(0.5, it.r / min(it.w, it.h))
                spPr = shp._element.spPr
                if it.shadow:
                    shadow(spPr)
                else:
                    shp.shadow.inherit = False
                if it.name:
                    shp.name = it.name
            elif isinstance(it, Arrow):
                shp = slide.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, Inches(it.x), Inches(it.y), Inches(it.w),
                                             Inches(it.h))
                shp.fill.solid()
                shp.fill.fore_color.rgb = rgb(it.fill)
                shp.line.fill.background()
                shp.shadow.inherit = False
                shp.adjustments[0], shp.adjustments[1] = 0.4, 0.45
                shp.name = it.name or 'Flecha'
            elif isinstance(it, Pic):
                pic = slide.shapes.add_picture(it.path, Inches(it.x), Inches(it.y), Inches(it.w), Inches(it.h))
                pic.name = os.path.splitext(it.name)[0]
                pic._element.nvPicPr.cNvPr.set('descr', s.title)
                geom = pic._element.spPr.find(qn('a:prstGeom'))
                geom.set('prst', 'roundRect')
                av = geom.find(qn('a:avLst'))
                if av is None:
                    av = etree.SubElement(geom, qn('a:avLst'))
                etree.SubElement(av, qn('a:gd'), name='adj', fmla='val %d' % int(100000 * 0.08 / min(it.w, it.h)))
                pic.line.color.rgb = rgb(C['line'])
                pic.line.width = Pt(0.75)
                shadow(pic._element.spPr, alpha=16000, dist=19050, blur=50800)
            elif isinstance(it, Tbl):
                gf = slide.shapes.add_table(len(it.rows), len(it.colw), Inches(it.x), Inches(it.y),
                                            Inches(sum(it.colw)), Inches(sum(it.heights)))
                gf.name = 'Tabla'
                tbl = gf.table
                tblPr = tbl._tbl.tblPr
                for a in ('firstRow', 'bandRow'):
                    tblPr.set(a, '0')
                sid = tblPr.find(qn('a:tableStyleId'))
                if sid is None:
                    sid = etree.SubElement(tblPr, qn('a:tableStyleId'))
                sid.text = '{2D5ABB26-0587-4C30-8999-92F81FD0307C}'      # No Style, No Grid
                for j, cw in enumerate(it.colw):
                    tbl.columns[j].width = Inches(cw)
                for i, rh in enumerate(it.heights):
                    tbl.rows[i].height = Inches(rh)
                    for j in range(len(it.colw)):
                        cell = tbl.cell(i, j)
                        cell.fill.solid()
                        cell.fill.fore_color.rgb = rgb(it.fills[i][j])
                        cell.margin_left = cell.margin_right = Inches(it.pad)
                        cell.margin_top = cell.margin_bottom = Inches(0.09)
                        cell.vertical_anchor = MSO_ANCHOR.MIDDLE
                        fill_text(cell.text_frame, it.rows[i][j], frame=False)
            elif isinstance(it, Text):
                if it.role == 'title' and title_shape is not None:
                    shp = title_shape
                    shp.left, shp.top, shp.width, shp.height = Inches(it.x), Inches(it.y), Inches(it.w), Inches(it.h)
                    title_shape = None
                else:
                    shp = slide.shapes.add_textbox(Inches(it.x), Inches(it.y), Inches(it.w), Inches(it.h))
                    if it.name:
                        shp.name = it.name
                fill_text(shp.text_frame, it.paras, it.valign)
        if title_shape is not None:          # a slide without a title text: the title stays for the outline
            title_shape._element.getparent().remove(title_shape._element)
        if s.kind == 'content':
            add_slide_number(slide, n, Inches, Pt, RGBColor, MSO_AUTO_SIZE, PP_ALIGN, etree, qn)
        if s.notes:
            slide.notes_slide.notes_text_frame.text = s.notes
    add_sections(prs, sections, etree, qn)
    cp = prs.core_properties
    cp.title, cp.subject, cp.author, cp.language = deck.title, deck.title, 'IAg Development Kit (IADK) 1.0', 'es-ES'
    cp.keywords = 'IADK; INGENIAS; sistemas multiagente'
    cp.last_modified_by = 'IADK'
    cp.revision = 1
    prs.save(path)


def patch_theme(prs, RT):
    """Arial and the colours of the editor in the theme of the deck."""
    theme = prs.slide_master.part.part_related_by(RT.THEME)
    xml = theme.blob.decode('utf-8')
    xml = re.sub(r'(<a:majorFont>\s*<a:latin typeface=")[^"]*', r'\1Arial', xml)
    xml = re.sub(r'(<a:minorFont>\s*<a:latin typeface=")[^"]*', r'\1Arial', xml)
    colors = dict(dk2=C['navy'], lt2=C['tint'], accent1=C['blue'], accent2=C['amber'], accent3=C['navy2'],
                  accent4=C['soft'], accent5=C['muted'], accent6='006E00', hlink=C['blue'], folHlink='5A7AB4')
    for k, v in colors.items():
        xml = re.sub(r'(<a:%s>\s*)<a:(?:srgbClr|sysClr)[^>]*/>' % k, r'\1<a:srgbClr val="%s"/>' % v, xml)
    xml = re.sub(r'(<a:theme [^>]*name=")[^"]*', r'\1IADK', xml)
    theme._blob = xml.encode('utf-8')


def add_layout_footer(prs, layout, deck, Inches, Pt, RGBColor, MSO_AUTO_SIZE):
    """The footer of the content slides, on their layout: a text box made on a scratch slide and moved."""
    tmp = prs.slides.add_slide(prs.slide_layouts[6])
    tb = tmp.shapes.add_textbox(Inches(M), Inches(7.0), Inches(8), Inches(0.3))
    tb.name = 'Pie'
    tf = tb.text_frame
    tf.word_wrap, tf.auto_size = True, MSO_AUTO_SIZE.NONE
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0
    r = tf.paragraphs[0].add_run()
    r.text = deck.short
    r.font.size, r.font.name, r.font.color.rgb = Pt(11), 'Arial', RGBColor.from_string(C['muted'])
    r._r.get_or_add_rPr().set('lang', 'es-ES')
    sp = copy.deepcopy(tb._element)
    ids = [int(e.get('id')) for e in layout.shapes._spTree.iter() if e.tag.endswith('}cNvPr')]
    sp.nvSpPr.cNvPr.set('id', str(max(ids + [1]) + 1))
    layout.shapes._spTree.append(sp)
    sldIdLst = prs.slides._sldIdLst
    sid = sldIdLst[-1]
    prs.part.drop_rel(sid.rId)
    sldIdLst.remove(sid)
    layout.name = 'IADK - Contenido'


def add_slide_number(slide, n, Inches, Pt, RGBColor, MSO_AUTO_SIZE, PP_ALIGN, etree, qn):
    tb = slide.shapes.add_textbox(Inches(W - M - 1), Inches(7.0), Inches(1), Inches(0.3))
    tb.name = 'Número de diapositiva'
    tf = tb.text_frame
    tf.word_wrap, tf.auto_size = True, MSO_AUTO_SIZE.NONE
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0
    p = tf.paragraphs[0]
    p.alignment = PP_ALIGN.RIGHT
    fld = etree.SubElement(p._p, qn('a:fld'), id='{%s}' % str(uuid.uuid4()).upper(), type='slidenum')
    rPr = etree.SubElement(fld, qn('a:rPr'), lang='es-ES', sz='1100')
    sf = etree.SubElement(rPr, qn('a:solidFill'))
    etree.SubElement(sf, qn('a:srgbClr'), val=C['muted'])
    etree.SubElement(rPr, qn('a:latin'), typeface='Arial')
    etree.SubElement(fld, qn('a:t')).text = str(n)


def add_sections(prs, sections, etree, qn):
    """The sections of the deck (PowerPoint 2010 extension), as the last child of the presentation."""
    P14 = 'http://schemas.microsoft.com/office/powerpoint/2010/main'
    pres = prs.part._element
    ext_lst = pres.find(qn('p:extLst'))
    if ext_lst is None:
        ext_lst = etree.SubElement(pres, qn('p:extLst'))
    ext = etree.SubElement(ext_lst, qn('p:ext'), uri='{521415D9-36F7-43E2-AB2F-B90AF26B5E84}')
    lst = etree.SubElement(ext, '{%s}sectionLst' % P14, nsmap={'p14': P14})
    for name, ids in sections:
        sec = etree.SubElement(lst, '{%s}section' % P14, name=name, id='{%s}' % str(uuid.uuid4()).upper())
        sl = etree.SubElement(sec, '{%s}sldIdLst' % P14)
        for i in ids:
            etree.SubElement(sl, '{%s}sldId' % P14, id=str(i))


# ── main ─────────────────────────────────────────────────────────────────────

def main(args):
    register_fonts()
    import slides_es
    os.makedirs(OUT, exist_ok=True)
    for deck in slides_es.decks():
        if args and not any(a.lower() in deck.name.lower() for a in args):
            continue
        print(f'{deck.name}: {len(deck.slides)} slides')
        build_pptx(deck, os.path.join(OUT, deck.name + '.pptx'))
        build_pdf(deck, os.path.join(OUT, deck.name + '.pdf'))
        print(f'  {os.path.join(OUT, deck.name)}.pptx / .pdf')


if __name__ == '__main__':
    # slides_es imports this module by its name: use that instance, so that both share fonts and classes
    sys.path.insert(0, HERE)
    import build_slides
    build_slides.main(sys.argv[1:])
