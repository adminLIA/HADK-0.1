/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    INGENIAS IDE — GNU GPL v2 or later
*/

package ingenias.editor.widget;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.Icon;
import javax.swing.UIManager;

/**
 * Outline icons drawn as vectors on a 24x24 grid, in the style of the icon
 * sets of current editors. They take the text colour of the look and feel,
 * so they follow the light and dark modes and look sharp at any scale.
 */
public class LineIcon implements Icon {

    public static final LineIcon UNDO = new LineIcon(undo(false));
    public static final LineIcon REDO = new LineIcon(undo(true));
    public static final LineIcon COPY = new LineIcon(copy());
    public static final LineIcon PASTE = new LineIcon(paste());
    public static final LineIcon DELETE = new LineIcon(trash());
    public static final LineIcon RESIZE = new LineIcon(resize());
    public static final LineIcon SEARCH = new LineIcon(magnifier(null));
    public static final LineIcon ZOOM_IN = new LineIcon(magnifier("+"));
    public static final LineIcon ZOOM_OUT = new LineIcon(magnifier("-"));
    public static final LineIcon ZOOM_RESET = new LineIcon(magnifier("1"));

    private final List<Shape> shapes;
    private final int size;

    private LineIcon(List<Shape> shapes) {
        this(shapes, ingenias.editor.EntityIcons.SIZE);
    }

    private LineIcon(List<Shape> shapes, int size) {
        this.shapes = shapes;
        this.size = size;
    }

    /** The same icon with another size in pixels. */
    public LineIcon withSize(int newSize) {
        return new LineIcon(shapes, newSize);
    }

    public int getIconWidth() {
        return size;
    }

    public int getIconHeight() {
        return size;
    }

    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        boolean enabled = c == null || c.isEnabled();
        Color color = UIManager.getColor(enabled ? "Label.foreground" : "Label.disabledForeground");
        g2.setColor(color != null ? color : enabled ? Color.DARK_GRAY : Color.GRAY);
        g2.translate(x, y);
        double scale = size / 24.0;
        g2.scale(scale, scale);
        g2.setStroke(new BasicStroke(1.75f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Shape s : shapes)
            g2.draw(s);
        g2.dispose();
    }

    // ── shapes (coordinates of a 24x24 grid) ────────────────────────────────

    private static List<Shape> undo(boolean mirrored) {
        Path2D arrow = new Path2D.Double();
        arrow.moveTo(9, 14);
        arrow.lineTo(4, 9);
        arrow.lineTo(9, 4);
        Path2D body = new Path2D.Double();
        body.moveTo(4, 9);
        body.lineTo(14.5, 9);
        body.append(new Arc2D.Double(9, 9, 11, 11, 90, -180, Arc2D.OPEN), true);
        body.lineTo(11, 20);
        List<Shape> l = list(arrow, body);
        if (mirrored) {
            java.awt.geom.AffineTransform flip = new java.awt.geom.AffineTransform(-1, 0, 0, 1, 24, 0);
            for (int i = 0; i < l.size(); i++)
                l.set(i, flip.createTransformedShape(l.get(i)));
        }
        return l;
    }

    private static List<Shape> copy() {
        Path2D back = new Path2D.Double();
        back.moveTo(4, 16);
        back.quadTo(2, 16, 2, 14);
        back.lineTo(2, 4);
        back.quadTo(2, 2, 4, 2);
        back.lineTo(14, 2);
        back.quadTo(16, 2, 16, 4);
        return list(new RoundRectangle2D.Double(8, 8, 14, 14, 4, 4), back);
    }

    private static List<Shape> paste() {
        Path2D board = new Path2D.Double();
        board.moveTo(16, 4);
        board.lineTo(18, 4);
        board.quadTo(20, 4, 20, 6);
        board.lineTo(20, 20);
        board.quadTo(20, 22, 18, 22);
        board.lineTo(6, 22);
        board.quadTo(4, 22, 4, 20);
        board.lineTo(4, 6);
        board.quadTo(4, 4, 6, 4);
        board.lineTo(8, 4);
        return list(board, new RoundRectangle2D.Double(8, 2, 8, 4, 2, 2));
    }

    private static List<Shape> trash() {
        Path2D can = new Path2D.Double();
        can.moveTo(19, 6);
        can.lineTo(19, 20);
        can.quadTo(19, 22, 17, 22);
        can.lineTo(7, 22);
        can.quadTo(5, 22, 5, 20);
        can.lineTo(5, 6);
        Path2D lid = new Path2D.Double();
        lid.moveTo(8, 6);
        lid.lineTo(8, 4);
        lid.quadTo(8, 2, 10, 2);
        lid.lineTo(14, 2);
        lid.quadTo(16, 2, 16, 4);
        lid.lineTo(16, 6);
        return list(new Line2D.Double(3, 6, 21, 6), can, lid,
                    new Line2D.Double(10, 11, 10, 17), new Line2D.Double(14, 11, 14, 17));
    }

    private static List<Shape> resize() {
        Path2D tr = new Path2D.Double();
        tr.moveTo(15, 3);
        tr.lineTo(21, 3);
        tr.lineTo(21, 9);
        Path2D bl = new Path2D.Double();
        bl.moveTo(9, 21);
        bl.lineTo(3, 21);
        bl.lineTo(3, 15);
        return list(tr, bl, new Line2D.Double(21, 3, 14, 10), new Line2D.Double(3, 21, 10, 14));
    }

    /** Magnifier with "+", "-", "1" (actual size) or nothing inside. */
    private static List<Shape> magnifier(String sign) {
        List<Shape> l = list(new Ellipse2D.Double(3, 3, 16, 16), new Line2D.Double(21, 21, 16.65, 16.65));
        if ("+".equals(sign) || "-".equals(sign))
            l.add(new Line2D.Double(8, 11, 14, 11));
        if ("+".equals(sign))
            l.add(new Line2D.Double(11, 8, 11, 14));
        if ("1".equals(sign)) {
            Path2D one = new Path2D.Double();
            one.moveTo(9.5, 9);
            one.lineTo(11.5, 7.5);
            one.lineTo(11.5, 14.5);
            l.add(one);
        }
        return l;
    }

    private static List<Shape> list(Shape... shapes) {
        List<Shape> l = new ArrayList<>();
        for (Shape s : shapes)
            l.add(s);
        return l;
    }
}
