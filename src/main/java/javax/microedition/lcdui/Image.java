package javax.microedition.lcdui;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * MIDP Image on top of a java.awt.image.BufferedImage.
 *
 * Immutable images come from PNG data or from a file in the class path. A
 * mutable image is a blank buffer that the game draws into, for example a
 * background back buffer.
 */
public class Image {

    private final BufferedImage image;
    private final boolean mutable;

    private Image(BufferedImage image, boolean mutable) {
        this.image = image;
        this.mutable = mutable;
    }

    /**
     * A blank buffer that the game can draw into.
     */
    public static Image createImage(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("bad image size " + width + "x" + height);
        }
        return new Image(new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB), true);
    }

    /**
     * Reads a PNG or JPEG file from the class path, for example "/logo.png".
     */
    public static Image createImage(String name) throws IOException {
        InputStream in = Image.class.getResourceAsStream(name);
        if (in == null) {
            throw new IOException("no resource " + name);
        }
        try {
            return decode(in.readAllBytes());
        } finally {
            in.close();
        }
    }

    public static Image createImage(byte[] imageData, int imageOffset, int imageLength) throws IOException {
        if (imageData == null || imageOffset < 0 || imageLength <= 0
                || imageOffset + imageLength > imageData.length) {
            throw new IllegalArgumentException("bad image data range");
        }
        byte[] data = new byte[imageLength];
        System.arraycopy(imageData, imageOffset, data, 0, imageLength);
        return decode(data);
    }

    private static Image decode(byte[] data) throws IOException {
        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(data));
        if (decoded == null) {
            throw new IOException("the data is not a PNG or JPEG image");
        }
        return new Image(decoded, false);
    }

    /**
     * A copy of one part of another image. The result is immutable.
     */
    public static Image createImage(Image source, int x, int y, int width, int height) {
        if (source == null) {
            throw new NullPointerException("source image is null");
        }
        BufferedImage copy = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(source.image, -x, -y, null);
        g.dispose();
        return new Image(copy, false);
    }

    /**
     * A copy of another image. The result is immutable.
     */
    public static Image createImage(Image source) {
        if (source == null) {
            throw new NullPointerException("source image is null");
        }
        return createImage(source, 0, 0, source.getWidth(), source.getHeight());
    }

    /**
     * A Graphics that draws into this image. Only mutable images have one.
     */
    public Graphics getGraphics() {
        if (!mutable) {
            throw new IllegalStateException("the image is immutable");
        }
        return new AWTGraphics(image.createGraphics());
    }

    public int getWidth() {
        return image.getWidth();
    }

    public int getHeight() {
        return image.getHeight();
    }

    public boolean isMutable() {
        return mutable;
    }

    /**
     * The pixels, for AWTGraphics. Package access only.
     */
    BufferedImage bufferedImage() {
        return image;
    }
}
