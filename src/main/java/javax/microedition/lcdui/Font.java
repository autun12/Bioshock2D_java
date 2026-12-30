package javax.microedition.lcdui;

import java.awt.image.BufferedImage;

/**
 * MIDP Font, backed by an AWT font for its metrics.
 *
 * Only the parts the game asks for are mapped. The point sizes below are a
 * guess that keeps the desktop text close to a small phone screen.
 */
public class Font {
    public static final int FACE_SYSTEM = 0;
    public static final int FACE_MONOSPACE = 32;
    public static final int FACE_PROPORTIONAL = 64;

    public static final int STYLE_PLAIN = 0;
    public static final int STYLE_BOLD = 1;
    public static final int STYLE_ITALIC = 2;
    public static final int STYLE_UNDERLINED = 4;

    public static final int SIZE_SMALL = 8;
    public static final int SIZE_MEDIUM = 0;
    public static final int SIZE_LARGE = 16;

    public static final int FONT_STATIC_TEXT = 0;
    public static final int FONT_INPUT_TEXT = 1;

    private static final java.awt.Graphics2D METRICS = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB)
            .createGraphics();

    private final int face;
    private final int style;
    private final int size;
    private final java.awt.Font awtFont;

    private Font(int face, int style, int size) {
        this.face = face;
        this.style = style;
        this.size = size;
        this.awtFont = new java.awt.Font(family(face), awtStyle(style), pointSize(size));
    }

    public static Font getFont(int fontSpecifier) {
        if (fontSpecifier == FONT_STATIC_TEXT || fontSpecifier == FONT_INPUT_TEXT) {
            return getFont(FACE_SYSTEM, STYLE_PLAIN, SIZE_MEDIUM);
        }
        throw new IllegalArgumentException("Unknown font specifier: " + fontSpecifier);
    }

    public static Font getFont(int face, int style, int size) {
        return new Font(face, style, size);
    }

    private static String family(int face) {
        if (face == FACE_MONOSPACE) {
            return java.awt.Font.MONOSPACED;
        }
        return java.awt.Font.SANS_SERIF;
    }

    private static int awtStyle(int style) {
        int result = java.awt.Font.PLAIN;
        if ((style & STYLE_BOLD) != 0) {
            result |= java.awt.Font.BOLD;
        }
        if ((style & STYLE_ITALIC) != 0) {
            result |= java.awt.Font.ITALIC;
        }
        return result;
    }

    private static int pointSize(int size) {
        if (size == SIZE_SMALL) {
            return 10;
        }
        if (size == SIZE_LARGE) {
            return 16;
        }
        return 12;
    }

    private java.awt.FontMetrics metrics() {
        synchronized (METRICS) {
            return METRICS.getFontMetrics(this.awtFont);
        }
    }

    public java.awt.Font getAwtFont() {
        return this.awtFont;
    }

    public int getFace() {
        return this.face;
    }

    public int getStyle() {
        return this.style;
    }

    public int getSize() {
        return this.size;
    }

    public boolean isBold() {
        return (this.style & STYLE_BOLD) != 0;
    }

    public boolean isItalic() {
        return (this.style & STYLE_ITALIC) != 0;
    }

    public boolean isUnderlined() {
        return (this.style & STYLE_UNDERLINED) != 0;
    }

    public int getHeight() {
        return metrics().getHeight();
    }

    public int getBaselinePosition() {
        return metrics().getAscent();
    }

    public int charWidth(char c) {
        return metrics().charWidth(c);
    }

    public int charsWidth(char[] ch, int offset, int length) {
        return metrics().charsWidth(ch, offset, length);
    }

    public int stringWidth(String str) {
        return metrics().stringWidth(str);
    }

    public int substringWidth(String str, int offset, int length) {
        return metrics().stringWidth(str.substring(offset, offset + length));
    }

    public static Font getDefaultFont() {
        return getFont(FONT_STATIC_TEXT);
    }
}
