package javax.microedition.lcdui;

/**
 * Stub of the MIDP Command class.
 */
public class Command {

    public static final int SCREEN = 1;
    public static final int BACK = 2;
    public static final int CANCEL = 3;
    public static final int OK = 4;
    public static final int HELP = 5;
    public static final int STOP = 6;
    public static final int EXIT = 7;
    public static final int ITEM = 8;

    public static final int PRIORITY_MIN = 1;
    public static final int PRIORITY_NORMAL = 2;
    public static final int PRIORITY_MAX = 3;

    public Command(String label, int commandType, int priority) {
        throw new UnsupportedOperationException("Command constructor is not implemented yet");
    }

    public String getLabel() {
        throw new UnsupportedOperationException("Command.getLabel is not implemented yet");
    }

    public int getCommandType() {
        throw new UnsupportedOperationException("Command.getCommandType is not implemented yet");
    }

    public int getPriority() {
        throw new UnsupportedOperationException("Command.getPriority is not implemented yet");
    }

    public void setLabel(String label) {
        throw new UnsupportedOperationException("Command.setLabel is not implemented yet");
    }
}
