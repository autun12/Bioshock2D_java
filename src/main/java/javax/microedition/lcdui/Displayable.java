package javax.microedition.lcdui;

import java.util.ArrayList;
import java.util.List;

/**
 * MIDP Displayable base class.
 *
 * It holds the title, the commands, the command listener and the screen size.
 * Display shows the displayable, and calls sizeChanged with the real panel
 * size when the window is created or resized.
 */
public abstract class Displayable {

    /**
     * Size used before Display calls sizeChanged. It matches the window in Main,
     * so the game has a size to read while it starts.
     */
    private static final int DEFAULT_WIDTH = 640;
    private static final int DEFAULT_HEIGHT = 360;

    private String title;
    private int width = DEFAULT_WIDTH;
    private int height = DEFAULT_HEIGHT;
    private final List<Command> commands = new ArrayList<Command>();
    private CommandListener listener;

    protected Displayable() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void addCommand(Command cmd) {
        if (cmd != null && !commands.contains(cmd)) {
            commands.add(cmd);
        }
    }

    public void removeCommand(Command cmd) {
        commands.remove(cmd);
    }

    public void setCommandListener(CommandListener listener) {
        this.listener = listener;
    }

    /**
     * Package access for Display, which sends the command events to this listener.
     */
    CommandListener getCommandListener() {
        return listener;
    }

    /**
     * True when Display shows this displayable.
     */
    public boolean isShown() {
        return Display.getDisplay(null).getCurrent() == this;
    }

    /**
     * The system calls this when the screen size is known or changes.
     */
    public void sizeChanged(int width, int height) {
        this.width = width;
        this.height = height;
    }
}
