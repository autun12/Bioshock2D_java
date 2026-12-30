package javax.microedition.lcdui;

/**
 * Stub of the MIDP Item class.
 */
public abstract class Item {

    public static final int LAYOUT_DEFAULT = 0;
    public static final int LAYOUT_LEFT = 1;
    public static final int LAYOUT_RIGHT = 2;
    public static final int LAYOUT_CENTER = 3;
    public static final int LAYOUT_NEWLINE_BEFORE = 256;
    public static final int LAYOUT_NEWLINE_AFTER = 512;
    public static final int LAYOUT_2 = 16384;

    protected Item() {
    }

    public String getLabel() {
        throw new UnsupportedOperationException("Item.getLabel is not implemented yet");
    }

    public void setLabel(String label) {
        throw new UnsupportedOperationException("Item.setLabel is not implemented yet");
    }

    public int getLayout() {
        throw new UnsupportedOperationException("Item.getLayout is not implemented yet");
    }

    public void setLayout(int layout) {
        throw new UnsupportedOperationException("Item.setLayout is not implemented yet");
    }

    public void addCommand(Command cmd) {
        throw new UnsupportedOperationException("Item.addCommand is not implemented yet");
    }

    public void setItemCommandListener(ItemCommandListener l) {
        throw new UnsupportedOperationException("Item.setItemCommandListener is not implemented yet");
    }
}
