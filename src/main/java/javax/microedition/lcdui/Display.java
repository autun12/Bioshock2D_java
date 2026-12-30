package javax.microedition.lcdui;

import javax.microedition.midlet.MIDlet;

/**
 * Stub of the MIDP Display class. Shows nothing yet.
 */
public class Display {
    private static final Display INSTANCE = new Display();
    private Displayable current;

    private Display() {
    }

    public static Display getDisplay(MIDlet midlet) {
        return INSTANCE;
    }

    public void setCurrent(Displayable next) {
        if (next == this.current) {
            return;
        }

        Displayable previous = this.current;
        this.current = next;

        if (previous instanceof Canvas) {
            ((Canvas) previous).hideNotify();
        }
        if (next instanceof Canvas) {
            ((Canvas) next).showNotify();
        }
    }

    public Displayable getCurrent() {
        return current;
    }

    public void callSerially(Runnable runnable) {
        new Thread(runnable).start();
    }

    public boolean vibrate(int duration) {
        throw new UnsupportedOperationException("Display.vibrate is not implemented yet");
    }

    public boolean flashBacklight(int duration) {
        throw new UnsupportedOperationException("Display.flashBacklight is not implemented yet");
    }

    public boolean isColor() {
        throw new UnsupportedOperationException("Display.isColor is not implemented yet");
    }

    public int numColors() {
        throw new UnsupportedOperationException("Display.numColors is not implemented yet");
    }
}
