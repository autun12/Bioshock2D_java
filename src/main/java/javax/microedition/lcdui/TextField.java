package javax.microedition.lcdui;

/**
 * Stub of the MIDP TextField class. Stores nothing yet.
 */
public class TextField extends Item {

    public static final int ANY = 0;
    public static final int EMAILADDR = 1;
    public static final int NUMERIC = 2;
    public static final int PHONENUMBER = 3;
    public static final int URL = 4;
    public static final int DECIMAL = 5;

    public TextField(String label, String text, int maxSize, int constraints) {
        throw new UnsupportedOperationException("TextField constructor is not implemented yet");
    }

    public String getString() {
        throw new UnsupportedOperationException("TextField.getString is not implemented yet");
    }

    public void setString(String text) {
        throw new UnsupportedOperationException("TextField.setString is not implemented yet");
    }

    public int size() {
        throw new UnsupportedOperationException("TextField.size is not implemented yet");
    }

    public int getMaxSize() {
        throw new UnsupportedOperationException("TextField.getMaxSize is not implemented yet");
    }

    public int getConstraints() {
        throw new UnsupportedOperationException("TextField.getConstraints is not implemented yet");
    }

    public void setConstraints(int constraints) {
        throw new UnsupportedOperationException("TextField.setConstraints is not implemented yet");
    }
}
