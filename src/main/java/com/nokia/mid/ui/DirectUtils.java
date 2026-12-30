package com.nokia.mid.ui;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Nokia DirectUtils for the desktop port.
 */
public class DirectUtils {

    protected DirectUtils() {
    }

    /**
     * Wraps an AWTGraphics so the Nokia shape calls (fillTriangle and friends)
     * can draw with an ARGB colour.
     */
    public static DirectGraphics getDirectGraphics(Graphics g) {
        return new DirectGraphicsImpl(g);
    }

    public static Image createImage(byte[] data, int offset, int length) {
        try {
            return Image.createImage(data, offset, length);
        } catch (Exception e) {
            return null;
        }
    }

    public static Image createImage(int width, int height) {
        return Image.createImage(width, height);
    }
}
