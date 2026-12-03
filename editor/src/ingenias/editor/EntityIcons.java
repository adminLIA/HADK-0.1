/*
    Copyright (C) 2026 Juan Carlos González Moreno asistido por Claude de Anthropic
    This file is part of INGENIAS IDE, a support tool for the INGENIAS
    methodology, availabe at http://grasia.fdi.ucm.es/ingenias or
    http://ingenias.sourceforge.net
    INGENIAS IDE is free software; you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation; either version 2 of the License, or
    (at your option) any later version.
    INGENIAS IDE is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.
    You should have received a copy of the GNU General Public License
    along with INGENIAS IDE; if not, write to the Free Software
    Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */

package ingenias.editor;

import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BaseMultiResolutionImage;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Icons of the editor, all of the same size (SIZE). The modelling elements
 * in the diagram toolbars and in the project and entities trees use the same
 * images the diagrams draw for each entity (the first icon of its INGENIAS
 * renderer, rendererxml/&lt;Entity&gt;INGENIASPanel.xml), so the toolbar, the
 * trees and the diagram show the same element. An entity whose renderer has
 * no icon keeps its own image. The diagrams use images/diag_&lt;Diagram&gt;.png,
 * made of the iconography of their main elements.
 */
public class EntityIcons {

    /**
     * Side of the square icons of the editor (diagram toolbars, trees, tabs
     * and the edition toolbar), in points.
     */
    public static final int SIZE = 16;

    /**
     * Side of the square that the figure of an element (the image that
     * represents it in a diagram, the ##figure tag of its INGENIAS renderer)
     * fits in, so that all the elements are drawn with the same size.
     */
    public static final int FIGURE_SIZE = 40;

    private static final Map<String, ImageIcon> figures = new HashMap<>();

    /** Decorations of the renderers that do not represent the entity. */
    private static final Set<String> DECORATIONS = Set.of("images/attribute.png", "images/corner.png");

    private static final Pattern ICON = Pattern.compile("icon=\"([^\"]+)\"");

    private static final Map<String, ImageIcon> cache = new HashMap<>();

    /**
     * The toolbar icon of an entity type: its diagram image scaled to SIZE,
     * or the given image if the diagram draws no image for it.
     */
    public static ImageIcon forToolbar(String entityType, Image fallback) {
        return icon(entityType, fallback, SIZE);
    }

    /**
     * The icon of an entity type in the trees and tabs: its diagram image
     * scaled to SIZE, or the given image (which may be null) if the diagram
     * draws no image for it.
     */
    public static ImageIcon forTree(String entityType, Image fallback) {
        return icon(entityType, fallback, SIZE);
    }

    /** The icon of a diagram type (images/diag_&lt;Diagram&gt;.png) scaled to SIZE. */
    public static ImageIcon forDiagram(String diagramType) {
        return forImage(diagramImage(diagramType));
    }

    /** The image of a diagram type, made of the iconography of its main elements. */
    public static String diagramImage(String diagramType) {
        return "images/diag_" + diagramType + ".png";
    }

    /**
     * An image of the editor as an icon of SIZE: scaled down if it is larger,
     * centred if it is smaller.
     */
    public static synchronized ImageIcon forImage(String path) {
        String key = path + "@" + SIZE;
        if (!cache.containsKey(key)) {
            BufferedImage image = read(path);
            cache.put(key, image == null ? null
                      : image.getWidth() > SIZE || image.getHeight() > SIZE ? new ImageIcon(fit(image, SIZE))
                      : new ImageIcon(draw(image, image.getWidth(), image.getHeight(), SIZE, SIZE,
                                           (SIZE - image.getWidth()) / 2, (SIZE - image.getHeight()) / 2)));
        }
        return cache.get(key);
    }

    /**
     * The figure of an element in a diagram: the image scaled, keeping its
     * proportions, so that its larger side is FIGURE_SIZE, with a double
     * resolution variant for HiDPI screens. Images that cannot be read are
     * returned as they are.
     */
    public static synchronized ImageIcon forFigure(ImageIcon icon) {
        if (icon == null || icon.getIconWidth() <= 0 || icon.getIconHeight() <= 0)
            return icon;
        String key = icon.getDescription();
        if (key != null && figures.containsKey(key))
            return figures.get(key);
        BufferedImage image = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = image.createGraphics();
        g.drawImage(icon.getImage(), 0, 0, null);
        g.dispose();
        double scale = (double) FIGURE_SIZE / Math.max(image.getWidth(), image.getHeight());
        int w = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(image.getHeight() * scale));
        ImageIcon figure = new ImageIcon(new BaseMultiResolutionImage(
                                             scaled(image, w, h), scaled(image, 2 * w, 2 * h)), icon.getDescription());
        if (key != null)
            figures.put(key, figure);
        return figure;
    }

    /** The image scaled to w x h, in halving steps when it is reduced. */
    private static BufferedImage scaled(BufferedImage image, int w, int h) {
        BufferedImage result = image;
        int sw = image.getWidth(), sh = image.getHeight();
        while (sw / 2 >= w && sh / 2 >= h) {
            sw /= 2;
            sh /= 2;
            result = draw(result, sw, sh, sw, sh, 0, 0);
        }
        return draw(result, w, h, w, h, 0, 0);
    }

    private static synchronized ImageIcon icon(String entityType, Image fallback, int size) {
        String key = entityType + "@" + size;
        if (cache.containsKey(key))
            return cache.get(key);
        BufferedImage image = read(diagramImagePath(entityType));
        ImageIcon icon = image != null ? new ImageIcon(fit(image, size))
                         : fallback != null ? new ImageIcon(centre(new ImageIcon(fallback), size))
                         : null;
        cache.put(key, icon);
        return icon;
    }

    /** The first image of the INGENIAS renderer of an entity type that is not a decoration. */
    private static String diagramImagePath(String entityType) {
        String renderer = "ingenias/editor/rendererxml/" + entityType + "INGENIASPanel.xml";
        try (InputStream in = EntityIcons.class.getClassLoader().getResourceAsStream(renderer)) {
            if (in == null)
                return null;
            Matcher m = ICON.matcher(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            while (m.find())
                if (!DECORATIONS.contains(m.group(1)))
                    return m.group(1);
        } catch (Exception ex) {
            System.err.println("Cannot read the renderer of " + entityType + ": " + ex);
        }
        return null;
    }

    /** Reads an image of the editor (packed in the jar, or in the editor folder). */
    private static BufferedImage read(String path) {
        if (path == null)
            return null;
        try {
            URL url = EntityIcons.class.getClassLoader().getResource(path);
            if (url != null)
                return ImageIO.read(url);
            File file = new File(path);
            return file.exists() ? ImageIO.read(file) : null;
        } catch (Exception ex) {
            System.err.println("Cannot read image " + path + ": " + ex);
            return null;
        }
    }

    /**
     * The image scaled to fit a square of the given size, centred and keeping
     * its proportions, with a double resolution variant for HiDPI screens.
     */
    private static Image fit(BufferedImage image, int size) {
        return new BaseMultiResolutionImage(square(image, size), square(image, 2 * size));
    }

    /**
     * An image of its own centred, without scaling it, in a square of the
     * given size (or scaled down if it is larger).
     */
    private static Image centre(ImageIcon icon, int size) {
        int w = icon.getIconWidth(), h = icon.getIconHeight();
        if (w <= 0 || h <= 0)
            return icon.getImage();
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = image.createGraphics();
        g.drawImage(icon.getImage(), 0, 0, null);
        g.dispose();
        if (w > size || h > size)
            return fit(image, size);
        return draw(image, w, h, size, size, (size - w) / 2, (size - h) / 2);
    }

    private static BufferedImage square(BufferedImage image, int size) {
        double scale = Math.min((double) size / image.getWidth(), (double) size / image.getHeight());
        int w = Math.max(1, (int) Math.round(image.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(image.getHeight() * scale));
        // halving steps keep the detail of large images when they are reduced
        BufferedImage scaled = image;
        int sw = image.getWidth(), sh = image.getHeight();
        while (sw / 2 >= w && sh / 2 >= h) {
            sw /= 2;
            sh /= 2;
            scaled = draw(scaled, sw, sh, sw, sh, 0, 0);
        }
        return draw(scaled, w, h, size, size, (size - w) / 2, (size - h) / 2);
    }

    /** Draws an image with size w x h at (x, y) of a new transparent canvas. */
    private static BufferedImage draw(BufferedImage image, int w, int h, int canvasW, int canvasH, int x, int y) {
        BufferedImage result = new BufferedImage(canvasW, canvasH, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(image, x, y, w, h, null);
        g.dispose();
        return result;
    }
}
