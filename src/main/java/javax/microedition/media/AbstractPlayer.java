package javax.microedition.media;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public abstract class AbstractPlayer implements Player {
    private final String contentType;
    private final List<PlayerListener> listeners = new CopyOnWriteArrayList<>();

    protected int state = UNREALIZED;
    protected int loopCount = 1;

    protected AbstractPlayer(String contentType) {
        this.contentType = contentType;
    }

    @Override
    public int getState() {
        return state;
    }

    @Override
    public String getContentType() {
        return contentType;
    }

    @Override
    public void setLoopCount(int count) {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
        if (count == 0) {
            throw new IllegalArgumentException("Loop count cannot be 0");
        }
        this.loopCount = count;
    }

    @Override
    public void addPlayerListener(PlayerListener playerListener) {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
        if (playerListener != null && !listeners.contains(playerListener)) {
            listeners.add(playerListener);
        }
    }

    @Override
    public void removePlayerListener(PlayerListener playerListener) {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
        listeners.remove(playerListener);
    }

    protected void notifyListeners(String event, Object eventData) {
        for (PlayerListener listener : listeners) {
            listener.playerUpdate(this, event, eventData);
        }
    }

    @Override
    public void close() {
        if (state == CLOSED) {
            return;
        }
        try {
            if (state == STARTED) {
                stop();
            }
            deallocate();
        } catch (MediaException ignored) {
        } finally {
            state = CLOSED;
            notifyListeners(PlayerListener.CLOSED, null);
        }
    }
}
