package javax.microedition.lcdui.game;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;

/**
 * Stub of the MIDP 2.0 Sprite class.
 *
 * The game only uses the transform constants, in calls to
 * Graphics.drawRegion. The drawing methods below throw so a missing piece
 * fails loudly instead of drawing nothing.
 */
public class Sprite {
    public static final int TRANS_NONE = 0;
    public static final int TRANS_ROT90 = 5;
    public static final int TRANS_ROT180 = 3;
    public static final int TRANS_ROT270 = 6;
    public static final int TRANS_MIRROR = 2;
    public static final int TRANS_MIRROR_ROT90 = 7;
    public static final int TRANS_MIRROR_ROT180 = 1;
    public static final int TRANS_MIRROR_ROT270 = 4;

    private static UnsupportedOperationException todo(String name) {
        return new UnsupportedOperationException("Sprite." + name + " is not implemented yet");
    }

    public Sprite(Image image) {
        throw todo("Sprite(image)");
    }

    public Sprite(Image image, int frameWidth, int frameHeight) {
        throw todo("Sprite(image, frameWidth, frameHeight)");
    }

    public Sprite(Sprite s) {
        throw todo("Sprite(sprite)");
    }

    public void defineReferencePixel(int x, int y) {
        throw todo("defineReferencePixel");
    }

    public void setRefPixelPosition(int x, int y) {
        throw todo("setRefPixelPosition");
    }

    public int getRefPixelX() {
        throw todo("getRefPixelX");
    }

    public int getRefPixelY() {
        throw todo("getRefPixelY");
    }

    public void setFrame(int sequenceIndex) {
        throw todo("setFrame");
    }

    public int getFrame() {
        throw todo("getFrame");
    }

    public int getRawFrameCount() {
        throw todo("getRawFrameCount");
    }

    public int getFrameSequenceLength() {
        throw todo("getFrameSequenceLength");
    }

    public int getFrameSequenceIndex() {
        throw todo("getFrameSequenceIndex");
    }

    public void setFrameSequence(int[] sequence) {
        throw todo("setFrameSequence");
    }

    public void nextFrame() {
        throw todo("nextFrame");
    }

    public void prevFrame() {
        throw todo("prevFrame");
    }

    public void setPosition(int x, int y) {
        throw todo("setPosition");
    }

    public void move(int dx, int dy) {
        throw todo("move");
    }

    public void setVisible(boolean visible) {
        throw todo("setVisible");
    }

    public boolean isVisible() {
        throw todo("isVisible");
    }

    public void setTransform(int transform) {
        throw todo("setTransform");
    }

    public boolean collidesWith(Sprite s, boolean pixelLevel) {
        throw todo("collidesWith");
    }

    public boolean collidesWith(Image image, int x, int y, boolean pixelLevel) {
        throw todo("collidesWith");
    }

    public void paint(Graphics g) {
        throw todo("paint");
    }

    public int getWidth() {
        throw todo("getWidth");
    }

    public int getHeight() {
        throw todo("getHeight");
    }

    public int getX() {
        throw todo("getX");
    }

    public int getY() {
        throw todo("getY");
    }
}
