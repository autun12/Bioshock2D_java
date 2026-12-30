package javax.microedition.lcdui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.FontMetrics;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.Area;

/**
 * AWT-backed Graphics implementation.
 *
 * Each MIDP draw call is turned into a Graphics2D call. The translate offset
 * lives in g2d itself, so every draw call follows it.
 */
public class AWTGraphics extends Graphics {
    private final Graphics2D g2d;
    private int currentRgb = 0x000000;
    private int translateX = 0;
    private int translateY = 0;
    private Font currentFont = Font.getDefaultFont();
    private int strokeStyle = SOLID;

    public AWTGraphics(Graphics2D g2d) {
        this.g2d = g2d;
        this.g2d.setColor(Color.WHITE);
        this.g2d.setFont(currentFont.getAwtFont());
    }

    /**
     * Port helper, not in MIDP. Lets the Nokia direct graphics wrapper draw
     * with alpha on the same surface.
     */
    public Graphics2D awtGraphics() {
        return g2d;
    }

    @Override
    public void translate(int x, int y) {
        this.translateX += x;
        this.translateY += y;
        g2d.translate(x, y);
    }

    @Override
    public int getTranslateX() {
        return translateX;
    }

    @Override
    public int getTranslateY() {
        return translateY;
    }

    @Override
    public int getColor() {
        return currentRgb;
    }

    @Override
    public void setColor(int rgb) {
        this.currentRgb = rgb & 0x00FFFFFF;
        this.g2d.setColor(new Color(this.currentRgb, false));
    }

    /**
     * Device-profile overload. It is not in the MIDP 2.0 spec, but the game calls
     * it.
     */
    @Override
    public void setColor(int red, int green, int blue) {
        setColor(((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF));
    }

    @Override
    public int getRedComponent() {
        return (currentRgb >> 16) & 0xFF;
    }

    @Override
    public int getGreenComponent() {
        return (currentRgb >> 8) & 0xFF;
    }

    @Override
    public int getBlueComponent() {
        return currentRgb & 0xFF;
    }

    @Override
    public int getGrayScale() {
        // Same weights as MIDP / the standard NTSC luma formula.
        int r = (currentRgb >> 16) & 0xFF;
        int g = (currentRgb >> 8) & 0xFF;
        int b = currentRgb & 0xFF;
        return (r * 76 + g * 150 + b * 29) >> 8;
    }

    @Override
    public void setGrayScale(int value) {
        int v = Math.max(0, Math.min(255, value));
        setColor((v << 16) | (v << 8) | v);
    }

    @Override
    public void setStrokeStyle(int style) {
        if (style != SOLID && style != DOTTED) {
            throw new IllegalArgumentException("Invalid stroke style: " + style);
        }
        this.strokeStyle = style;
        if (style == DOTTED) {
            g2d.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_MITER, 10f, new float[] {1f, 1f}, 0f));
        } else {
            g2d.setStroke(new BasicStroke(1f));
        }
    }

    @Override
    public int getStrokeStyle() {
        return strokeStyle;
    }

    @Override
    public Font getFont() {
        return currentFont;
    }

    @Override
    public void setFont(Font font) {
        Font resolved = (font != null) ? font : Font.getDefaultFont();
        this.currentFont = resolved;
        g2d.setFont(resolved.getAwtFont());
    }

    /** The clip rectangle of g2d. No clip returns the whole surface. */
    private java.awt.Rectangle clipBounds() {
        java.awt.Rectangle r = g2d.getClipBounds();
        if (r == null) {
            // MIDP says the default clip is the whole surface. The game saves
            // the clip, sets a new one, then restores the saved one. A 0x0
            // default would make the restore clear all later drawing.
            try {
                java.awt.Rectangle d = g2d.getDeviceConfiguration().getBounds();
                if (d != null) {
                    return d;
                }
            } catch (RuntimeException e) {
                // fall through to an empty clip
            }
            return new java.awt.Rectangle(0, 0, 0, 0);
        }
        return r;
    }

    @Override
    public int getClipX() {
        return clipBounds().x;
    }

    @Override
    public int getClipY() {
        return clipBounds().y;
    }

    @Override
    public int getClipWidth() {
        return clipBounds().width;
    }

    @Override
    public int getClipHeight() {
        return clipBounds().height;
    }

    @Override
    public void clipRect(int x, int y, int width, int height) {
        Shape existing = g2d.getClip();
        Rectangle add = new Rectangle(x, y, width, height);
        if (existing == null) {
            g2d.setClip(add);
        } else {
            Area area = new Area(existing);
            area.intersect(new Area(add));
            g2d.setClip(area);
        }
    }

    @Override
    public void setClip(int x, int y, int width, int height) {
        g2d.setClip(x, y, width, height);
    }

    @Override
    public void drawImage(Image img, int x, int y, int anchor) {
        if (img == null || img.bufferedImage() == null) {
            return;
        }
        BufferedImage bi = img.bufferedImage();
        int w = bi.getWidth();
        int h = bi.getHeight();
        int drawX = x;
        int drawY = y;

        if ((anchor & HCENTER) != 0) {
            drawX -= w / 2;
        } else if ((anchor & RIGHT) != 0) {
            drawX -= w;
        }

        if ((anchor & VCENTER) != 0) {
            drawY -= h / 2;
        } else if ((anchor & BOTTOM) != 0) {
            drawY -= h;
        } // TOP uses y directly

        g2d.drawImage(bi, drawX, drawY, null);
    }

    @Override
    public void drawRegion(Image src, int xSrc, int ySrc, int width, int height,
            int transform, int xDest, int yDest, int anchor) {
        drawRegion(src, xSrc, ySrc, width, height, transform, xDest, yDest, anchor, 255);
    }

    /**
     * Draws one part of an image, with one of the eight MIDP transforms.
     *
     * The window is 640x360 and the game does not translate, so this draws in
     * screen pixels plus translateX and translateY. The clip comes from g2d, so
     * setClip also limits this draw.
     */
    @Override
    public void drawRegion(Image src, int xSrc, int ySrc, int width, int height,
            int transform, int xDest, int yDest, int anchor, int alpha) {
        if (src == null || alpha <= 0) {
            return;
        }
        if (alpha > 255) {
            alpha = 255;
        }

        BufferedImage pixels = src.bufferedImage();

        // Cut the region to the pixels that exist.
        int sx = xSrc;
        int sy = ySrc;
        int w = width;
        int h = height;
        if (sx < 0) {
            w += sx;
            sx = 0;
        }
        if (sy < 0) {
            h += sy;
            sy = 0;
        }
        if (sx + w > pixels.getWidth()) {
            w = pixels.getWidth() - sx;
        }
        if (sy + h > pixels.getHeight()) {
            h = pixels.getHeight() - sy;
        }
        if (w <= 0 || h <= 0) {
            return;
        }

        boolean quarterTurn = transform == TRANS_ROT90 || transform == TRANS_ROT270
                || transform == TRANS_MIRROR_ROT90 || transform == TRANS_MIRROR_ROT270;
        int destWidth = quarterTurn ? h : w;
        int destHeight = quarterTurn ? w : h;

        int dx = xDest + translateX - horizontalAnchor(anchor, destWidth);
        int dy = yDest + translateY - verticalAnchor(anchor, destHeight);

        if (transform == TRANS_NONE && alpha == 255) {
            g2d.drawImage(pixels, dx, dy, dx + w, dy + h, sx, sy, sx + w, sy + h, null);
            return;
        }

        Composite savedComposite = null;
        if (alpha != 255) {
            savedComposite = g2d.getComposite();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha / 255f));
        }

        switch (transform) {
            case TRANS_MIRROR:
                // flip left to right
                g2d.drawImage(pixels, dx, dy, dx + w, dy + h, sx + w, sy, sx, sy + h, null);
                break;
            case TRANS_ROT180:
                g2d.drawImage(pixels, dx, dy, dx + w, dy + h, sx + w, sy + h, sx, sy, null);
                break;
            case TRANS_MIRROR_ROT180:
                // flip top to bottom
                g2d.drawImage(pixels, dx, dy, dx + w, dy + h, sx, sy + h, sx + w, sy, null);
                break;
            case TRANS_ROT90:
            case TRANS_ROT270:
            case TRANS_MIRROR_ROT90:
            case TRANS_MIRROR_ROT270: {
                // AWT cannot turn an image by 90 degrees with drawImage, so copy
                // the turned pixels into a small buffer first.
                BufferedImage turned = new BufferedImage(destWidth, destHeight, BufferedImage.TYPE_INT_ARGB);
                int[] row = new int[destWidth];
                for (int y = 0; y < destHeight; y++) {
                    for (int x = 0; x < destWidth; x++) {
                        int px;
                        int py;
                        switch (transform) {
                            case TRANS_ROT90:
                                px = y;
                                py = h - 1 - x;
                                break;
                            case TRANS_ROT270:
                                px = w - 1 - y;
                                py = x;
                                break;
                            case TRANS_MIRROR_ROT90:
                                px = w - 1 - y;
                                py = h - 1 - x;
                                break;
                            default:
                                px = y;
                                py = x;
                                break;
                        }
                        int argb = pixels.getRGB(sx + px, sy + py);
                        if (alpha != 255) {
                            int a = ((argb >>> 24) * alpha) / 255;
                            argb = (a << 24) | (argb & 0x00ffffff);
                        }
                        row[x] = argb;
                    }
                    turned.setRGB(0, y, destWidth, 1, row, 0, destWidth);
                }
                g2d.drawImage(turned, dx, dy, null);
                break;
            }
            default:
                // TRANS_NONE with alpha below 255
                g2d.drawImage(pixels, dx, dy, dx + w, dy + h, sx, sy, sx + w, sy + h, null);
                break;
        }

        if (savedComposite != null) {
            g2d.setComposite(savedComposite);
        }
    }

    /** Distance from the left edge of the picture to the anchor point. */
    private static int horizontalAnchor(int anchor, int width) {
        if ((anchor & RIGHT) != 0) {
            return width;
        }
        if ((anchor & HCENTER) != 0) {
            return width / 2;
        }
        return 0;
    }

    /** Distance from the top edge of the picture to the anchor point. */
    private static int verticalAnchor(int anchor, int height) {
        if ((anchor & BOTTOM) != 0) {
            return height;
        }
        if ((anchor & VCENTER) != 0) {
            return height / 2;
        }
        return 0;
    }

    @Override
    public void drawLine(int x1, int y1, int x2, int y2) {
        g2d.drawLine(x1, y1, x2, y2);
    }

    @Override
    public void fillRect(int x, int y, int width, int height) {
        g2d.fillRect(x, y, width, height);
    }

    @Override
    public void drawRect(int x, int y, int width, int height) {
        g2d.drawRect(x, y, width, height);
    }

    @Override
    public void drawRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        g2d.drawRoundRect(x, y, width, height, arcWidth, arcHeight);
    }

    @Override
    public void fillRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        g2d.fillRoundRect(x, y, width, height, arcWidth, arcHeight);
    }

    @Override
    public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        g2d.drawArc(x, y, width, height, startAngle, arcAngle);
    }

    @Override
    public void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        g2d.fillArc(x, y, width, height, startAngle, arcAngle);
    }

    @Override
    public void drawTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        g2d.drawLine(x1, y1, x2, y2);
        g2d.drawLine(x2, y2, x3, y3);
        g2d.drawLine(x3, y3, x1, y1);
    }

    @Override
    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        g2d.fillPolygon(new int[] {x1, x2, x3}, new int[] {y1, y2, y3}, 3);
    }

    /**
     * Baseline Y for a text line placed at y with the given vertical anchor.
     * TOP and VCENTER put the top or middle of the text line at y, BOTTOM puts
     * the bottom there, and BASELINE (or no vertical bit) keeps y as the
     * baseline itself.
     */
    private static int textBaseline(int y, int anchor, FontMetrics fm) {
        int ascent = fm.getAscent();
        if ((anchor & BOTTOM) != 0) {
            return y - fm.getHeight() + ascent;
        }
        if ((anchor & VCENTER) != 0) {
            return y - fm.getHeight() / 2 + ascent;
        }
        if ((anchor & TOP) != 0) {
            return y + ascent;
        }
        return y;
    }

    @Override
    public void drawString(String str, int x, int y, int anchor) {
        if (str == null || str.isEmpty()) {
            return;
        }
        FontMetrics fm = g2d.getFontMetrics();
        int drawX = x - horizontalAnchor(anchor, fm.stringWidth(str));
        g2d.drawString(str, drawX, textBaseline(y, anchor, fm));
    }

    @Override
    public void drawString(String str, int x, int y) {
        drawString(str, x, y, LEFT | BASELINE);
    }

    @Override
    public void drawSubstring(String str, int offset, int len, int x, int y, int anchor) {
        if (str == null || len <= 0 || offset < 0 || offset >= str.length()) {
            return;
        }
        int end = Math.min(str.length(), offset + len);
        drawString(str.substring(offset, end), x, y, anchor);
    }

    @Override
    public void drawChar(char character, int x, int y, int anchor) {
        drawChars(new char[] {character}, 0, 1, x, y, anchor);
    }

    @Override
    public void drawChars(char[] data, int offset, int length, int x, int y, int anchor) {
        if (data == null || length <= 0) {
            return;
        }
        FontMetrics fm = g2d.getFontMetrics();
        int drawX = x - horizontalAnchor(anchor, fm.charsWidth(data, offset, length));
        g2d.drawChars(data, offset, length, drawX, textBaseline(y, anchor, fm));
    }

    /**
     * Blits a rectangle of 0xRRGGBB / 0xAARRGGBB pixels onto the surface.
     * scanlength is the distance between rows in rgbData, which can be bigger
     * or smaller than width.
     */
    private void drawPixels(int[] rgbData, int offset, int scanlength, int x, int y,
            int width, int height, boolean processAlpha) {
        if (rgbData == null || width <= 0 || height <= 0) {
            return;
        }
        BufferedImage img = new BufferedImage(width, height,
                processAlpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
        int[] row = new int[width];
        for (int i = 0; i < height; i++) {
            System.arraycopy(rgbData, offset + i * scanlength, row, 0, width);
            img.setRGB(0, i, width, 1, row, 0, width);
        }
        g2d.drawImage(img, x, y, null);
    }

    @Override
    public void drawRGB(int[] rgbData, int offset, int scanlength, int x, int y,
            int width, int height, boolean processAlpha) {
        drawPixels(rgbData, offset, scanlength, x, y, width, height, processAlpha);
    }

    @Override
    public void fillRGB(int[] rgbData, int offset, int scanlength, int x, int y,
            int width, int height) {
        // fillRGB replaces pixels and ignores the alpha byte.
        drawPixels(rgbData, offset, scanlength, x, y, width, height, false);
    }

    @Override
    public void copyArea(int srcX, int srcY, int width, int height, int destX, int destY, int anchor) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int destLeft = destX - horizontalAnchor(anchor, width);
        int destTop = destY - verticalAnchor(anchor, height);
        g2d.copyArea(srcX, srcY, width, height, destLeft - srcX, destTop - srcY);
    }

    @Override
    public int getDisplayColor(int color) {
        // The desktop screen shows every colour, so nothing is remapped.
        return color & 0x00FFFFFF;
    }
}
