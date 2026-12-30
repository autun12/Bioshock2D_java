package javax.microedition.media;

import java.io.IOException;

/**
 * Stub of the MIDP Player interface. Plays nothing yet.
 */
public interface Player {
    int UNREALIZED = 100;
    int REALIZED = 200;
    int PREFETCHED = 300;
    int STARTED = 400;
    int CLOSED = 0;

    long TIME_UNKNOWN = -1L;

    void realize() throws MediaException;

    void prefetch() throws MediaException;

    void start() throws MediaException;

    void stop() throws MediaException;

    void deallocate() throws MediaException;

    void close();

    void setLoopCount(int count);

    long setMediaTime(long now) throws MediaException;

    long getMediaTime();

    long getDuration();

    int getState();

    String getContentType();

    void addPlayerListener(PlayerListener playerListener);

    void removePlayerListener(PlayerListener playerListener);
}
