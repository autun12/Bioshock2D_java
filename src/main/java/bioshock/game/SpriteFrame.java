package bioshock.game;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

// $SF: renamed from: ad
public class SpriteFrame extends Renderable {
    // $SF: renamed from: ph
    public short offsetX;
    // $SF: renamed from: pi
    public short offsetY;
    // $SF: renamed from: pj
    public short width;
    // $SF: renamed from: pk
    public short height;
    // $SF: renamed from: pl
    public short characterCode;
    // $SF: renamed from: pm
    public short characterCodeHighByte;
    // $SF: renamed from: pn
    public short advanceWidth;
    // $SF: renamed from: po
    public short fontMetric;
    // $SF: renamed from: pp
    public short sourceX;
    // $SF: renamed from: pq
    public short sourceY;
    // $SF: renamed from: ps
    public Image image;
    public static final short[] pg = new short[] { 0, 16384, 8192, 24576, 16474, 270, 90, 16654 };
    private static int pr = 55524;

    // $SF: renamed from: aY
    public static boolean isQuarterTurn(int transform) {
        return (transform & 4) != 0;
    }

    // $SF: renamed from: aU
    public int getOffsetX(int transform) {
        if ((transform & 4) != 0) {
            return (transform & 1) == 0 ? this.offsetY : -(this.offsetY + this.height);
        }
        return (transform & 2) == 0 ? this.offsetX : -(this.offsetX + this.width);
    }

    // $SF: renamed from: aV
    public int getOffsetY(int transform) {
        if ((transform & 4) != 0) {
            return (transform & 2) == 0 ? this.offsetX : -(this.offsetX + this.width);
        }
        return (transform & 1) == 0 ? this.offsetY : -(this.offsetY + this.height);
    }

    // $SF: renamed from: aW
    public int getWidth(int transform) {
        return (transform & 4) == 0 ? this.width : this.height;
    }

    // $SF: renamed from: aX
    public int getHeight(int transform) {
        return (transform & 4) == 0 ? this.height : this.width;
    }

    // $SF: renamed from: a
    public void draw(Graphics g, int x, int y, int transform) {
        int v0 = x + this.getOffsetX(transform);
        int v1 = y + this.getOffsetY(transform);
        short v2 = this.width;
        short v3 = this.height;
        short v4 = this.sourceX;
        short v5 = this.sourceY;

        if (v2 > 0 && v3 > 0) {
            g.drawRegion(this.image, v4, v5, v2, v3, transform, v0, v1, Graphics.LEFT | Graphics.TOP);
        }
    }

    // $SF: renamed from: a
    public static void applyFrames(SpriteFrame[] frames, int imageId, byte[] patch) {
        Image v0 = ResourceLoader.loadImage(imageId, patch);
        for (int i = 0; i < frames.length; i++) {
            frames[i].image = v0;
        }
    }

    // $SF: renamed from: b
    public void setMetrics(short[] values) {
        this.offsetX = values[0];
        this.offsetY = values[1];
        this.sourceX = values[2];
        this.sourceY = values[3];
        this.width = values[4];
        this.height = values[5];
        this.characterCode = values[6];
        this.characterCodeHighByte = values[7];
        this.advanceWidth = values[8];
        this.fontMetric = values[9];
    }

    public SpriteFrame() {
    }
}
