package javax.microedition.lcdui;

/**
 * MIDP Canvas for the desktop port.
 *
 * The AWT host sets a repaint handler with setRepaintHandler. Every call to
 * repaint draws one frame there, on the thread that calls repaint. That keeps
 * all game drawing on one thread.
 */
public abstract class Canvas extends Displayable {
    public static final int KEY_NUM0 = 48;
    public static final int KEY_NUM1 = 49;
    public static final int KEY_NUM2 = 50;
    public static final int KEY_NUM3 = 51;
    public static final int KEY_NUM4 = 52;
    public static final int KEY_NUM5 = 53;
    public static final int KEY_NUM6 = 54;
    public static final int KEY_NUM7 = 55;
    public static final int KEY_NUM8 = 56;
    public static final int KEY_NUM9 = 57;
    public static final int KEY_STAR = 42;
    public static final int KEY_POUND = 35;

    public static final int KEY_UP = -1;
    public static final int KEY_DOWN = -2;
    public static final int KEY_LEFT = -3;
    public static final int KEY_RIGHT = -4;
    public static final int KEY_FIRE = -5;
    public static final int KEY_GAME_A = -6;
    public static final int KEY_GAME_B = -7;
    public static final int KEY_CLEAR = -8;
    public static final int KEY_SEND = -10;
    public static final int KEY_END = -11;

    public static final int UP = 1;
    public static final int LEFT = 2;
    public static final int RIGHT = 5;
    public static final int DOWN = 6;
    public static final int FIRE = 8;
    public static final int GAME_A = 9;
    public static final int GAME_B = 10;
    public static final int GAME_C = 11;
    public static final int GAME_D = 12;

    private volatile Runnable repaintHandler;

    protected Canvas() {
    }

    /**
     * Port helper, not in MIDP. The AWT host sets this to draw one frame.
     */
    public void setRepaintHandler(Runnable handler) {
        this.repaintHandler = handler;
    }

    public void paint(Graphics g) {
        throw new UnsupportedOperationException("Canvas.paint is not implemented yet");
    }

    public void repaint() {
        Runnable handler = repaintHandler;
        if (handler != null) {
            handler.run();
        }
    }

    public void repaint(int x, int y, int width, int height) {
        repaint();
    }

    /**
     * repaint draws at once in this port, so nothing waits here.
     */
    public void serviceRepaints() {
    }

    public void setFullScreenMode(boolean mode) {
    }

    public boolean hasPointerEvents() {
        return false;
    }

    public boolean hasPointerMotionEvents() {
        return false;
    }

    public boolean hasRepeatEvents() {
        return true;
    }

    public int getGameAction(int keyCode) {
        switch (keyCode) {
            case KEY_UP:
                return UP;
            case KEY_DOWN:
                return DOWN;
            case KEY_LEFT:
                return LEFT;
            case KEY_RIGHT:
                return RIGHT;
            case KEY_FIRE:
                return FIRE;
            case KEY_GAME_A:
                return GAME_A;
            case KEY_GAME_B:
                return GAME_B;
            default:
                return 0;
        }
    }

    public int getKeyCode(int gameAction) {
        switch (gameAction) {
            case UP:
                return KEY_UP;
            case DOWN:
                return KEY_DOWN;
            case LEFT:
                return KEY_LEFT;
            case RIGHT:
                return KEY_RIGHT;
            case FIRE:
                return KEY_FIRE;
            case GAME_A:
                return KEY_GAME_A;
            case GAME_B:
                return KEY_GAME_B;
            default:
                return 0;
        }
    }

    public String getKeyName(int keyCode) {
        switch (keyCode) {
            case KEY_UP:
                return "Up";
            case KEY_DOWN:
                return "Down";
            case KEY_LEFT:
                return "Left";
            case KEY_RIGHT:
                return "Right";
            case KEY_FIRE:
                return "Fire";
            default:
                return String.valueOf(keyCode);
        }
    }

    public boolean isDoubleBuffered() {
        return true;
    }

    protected void keyPressed(int keyCode) {
    }

    protected void keyReleased(int keyCode) {
    }

    protected void keyRepeated(int keyCode) {
    }

    protected void pointerPressed(int x, int y) {
    }

    protected void pointerReleased(int x, int y) {
    }

    protected void pointerDragged(int x, int y) {
    }

    protected void showNotify() {
    }

    protected void hideNotify() {
    }
}
