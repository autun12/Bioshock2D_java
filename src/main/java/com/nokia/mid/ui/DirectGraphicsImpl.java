package com.nokia.mid.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import javax.microedition.lcdui.AWTGraphics;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Nokia DirectGraphics on top of AWTGraphics.
 *
 * The game uses only fillTriangle, for the alpha screen wipes. The shape draws
 * use java.awt.Color with an alpha channel, so the given ARGB colour works.
 * The other calls are stubs and throw if the game ever reaches them.
 */
public class DirectGraphicsImpl implements DirectGraphics {
    private final AWTGraphics graphics;
    private int alpha = 255;

    DirectGraphicsImpl(Graphics g) {
        if (!(g instanceof AWTGraphics)) {
            throw new UnsupportedOperationException("DirectGraphics needs an AWTGraphics");
        }
        this.graphics = (AWTGraphics) g;
    }

    @Override
    public void fillPolygon(int[] xPoints, int xOffset, int[] yPoints, int yOffset, int nPoints, int argbColor) {
        Graphics2D g2 = graphics.awtGraphics();
        Color old = g2.getColor();
        g2.setColor(new Color(argbColor, true));
        int[] xs = new int[nPoints];
        int[] ys = new int[nPoints];
        System.arraycopy(xPoints, xOffset, xs, 0, nPoints);
        System.arraycopy(yPoints, yOffset, ys, 0, nPoints);
        g2.fillPolygon(xs, ys, nPoints);
        g2.setColor(old);
    }

    @Override
    public void drawPolygon(int[] xPoints, int xOffset, int[] yPoints, int yOffset, int nPoints, int argbColor) {
        fillPolygon(xPoints, xOffset, yPoints, yOffset, nPoints, argbColor);
    }

    @Override
    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3, int argbColor) {
        fillPolygon(new int[] { x1, x2, x3 }, 0, new int[] { y1, y2, y3 }, 0, 3, argbColor);
    }

    @Override
    public void drawTriangle(int x1, int y1, int x2, int y2, int x3, int y3, int argbColor) {
        fillTriangle(x1, y1, x2, y2, x3, y3, argbColor);
    }

    @Override
    public int getAlphaComponent() {
        return alpha;
    }

    @Override
    public void setARGBColor(int argbColor) {
        alpha = (argbColor >>> 24) & 0xff;
        graphics.awtGraphics().setComposite(
                AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha / 255f));
    }

    @Override
    public int getNativePixelFormat() {
        return TYPE_INT_8888_ARGB;
    }

    @Override
    public void drawImage(Image img, int x, int y, int anchor, int manipulation) {
        graphics.drawImage(img, x, y, anchor);
    }

    @Override
    public void drawPixels(byte[] pixels, byte[] transparencyMask, int offset, int scanlength,
            int x, int y, int width, int height, int manipulation, int format) {
        throw new UnsupportedOperationException("DirectGraphics.drawPixels is not implemented yet");
    }

    @Override
    public void drawPixels(int[] pixels, boolean transparency, int offset, int scanlength,
            int x, int y, int width, int height, int manipulation, int format) {
        throw new UnsupportedOperationException("DirectGraphics.drawPixels is not implemented yet");
    }

    @Override
    public void drawPixels(short[] pixels, boolean transparency, int offset, int scanlength,
            int x, int y, int width, int height, int manipulation, int format) {
        throw new UnsupportedOperationException("DirectGraphics.drawPixels is not implemented yet");
    }

    @Override
    public void getPixels(byte[] pixels, byte[] transparencyMask, int offset, int scanlength,
            int x, int y, int width, int height, int format) {
        throw new UnsupportedOperationException("DirectGraphics.getPixels is not implemented yet");
    }

    @Override
    public void getPixels(int[] pixels, int offset, int scanlength,
            int x, int y, int width, int height, int format) {
        throw new UnsupportedOperationException("DirectGraphics.getPixels is not implemented yet");
    }

    @Override
    public void getPixels(short[] pixels, int offset, int scanlength,
            int x, int y, int width, int height, int format) {
        throw new UnsupportedOperationException("DirectGraphics.getPixels is not implemented yet");
    }
}
