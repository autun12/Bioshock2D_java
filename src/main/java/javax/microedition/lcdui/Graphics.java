package javax.microedition.lcdui;

/**
 * MIDP Graphics base class.
 *
 * Every method is abstract. A real implementation (for example an AWT-backed
 * subclass) must extend this class and draw. Nothing is drawn here, so a
 * missing method shows up as a compile error in the subclass.
 */
public abstract class Graphics {

    public static final int SOLID = 0;
    public static final int DOTTED = 1;

    public static final int HCENTER = 1;
    public static final int VCENTER = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int TOP = 16;
    public static final int BOTTOM = 32;
    public static final int BASELINE = 64;

    public static final int TRANS_NONE = 0;
    public static final int TRANS_MIRROR_ROT180 = 1;
    public static final int TRANS_MIRROR = 2;
    public static final int TRANS_ROT180 = 3;
    public static final int TRANS_MIRROR_ROT270 = 4;
    public static final int TRANS_ROT90 = 5;
    public static final int TRANS_ROT270 = 6;
    public static final int TRANS_MIRROR_ROT90 = 7;

    protected Graphics() {
    }

    public abstract void translate(int x, int y);

    public abstract int getTranslateX();

    public abstract int getTranslateY();

    public abstract int getColor();

    public abstract void setColor(int rgb);

    /**
     * Device-profile overload. It is not in the MIDP 2.0 spec, but the game calls it.
     */
    public abstract void setColor(int red, int green, int blue);

    public abstract int getRedComponent();

    public abstract int getGreenComponent();

    public abstract int getBlueComponent();

    public abstract int getGrayScale();

    public abstract void setGrayScale(int value);

    public abstract void setStrokeStyle(int style);

    public abstract int getStrokeStyle();

    public abstract Font getFont();

    public abstract void setFont(Font font);

    public abstract int getClipX();

    public abstract int getClipY();

    public abstract int getClipWidth();

    public abstract int getClipHeight();

    public abstract void clipRect(int x, int y, int width, int height);

    public abstract void setClip(int x, int y, int width, int height);

    public abstract void drawImage(Image img, int x, int y, int anchor);

    public abstract void drawRegion(Image src, int xSrc, int ySrc, int width, int height,
                                    int transform, int xDest, int yDest, int anchor);

    public abstract void drawRegion(Image src, int xSrc, int ySrc, int width, int height,
                                    int transform, int xDest, int yDest, int anchor, int alpha);

    public abstract void drawLine(int x1, int y1, int x2, int y2);

    public abstract void fillRect(int x, int y, int width, int height);

    public abstract void drawRect(int x, int y, int width, int height);

    public abstract void drawRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight);

    public abstract void fillRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight);

    public abstract void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle);

    public abstract void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle);

    public abstract void drawTriangle(int x1, int y1, int x2, int y2, int x3, int y3);

    public abstract void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3);

    public abstract void drawString(String str, int x, int y, int anchor);

    public abstract void drawString(String str, int x, int y);

    public abstract void drawSubstring(String str, int offset, int len, int x, int y, int anchor);

    public abstract void drawChar(char character, int x, int y, int anchor);

    public abstract void drawChars(char[] data, int offset, int length, int x, int y, int anchor);

    public abstract void drawRGB(int[] rgbData, int offset, int scanlength, int x, int y,
                                 int width, int height, boolean processAlpha);

    public abstract void fillRGB(int[] rgbData, int offset, int scanlength, int x, int y,
                                 int width, int height);

    public abstract void copyArea(int srcX, int srcY, int width, int height, int destX, int destY, int anchor);

    public abstract int getDisplayColor(int color);
}
