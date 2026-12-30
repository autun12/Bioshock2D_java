package javax.microedition.media;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineListener;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

public class WavPlayer extends AbstractPlayer {
    /**
     * One open clip and parsed format per sound file. The game makes a new
     * player and closes the old one on every sound effect. Opening the audio
     * line takes a long time, so a repeated sound reuses the clip that is
     * already open and only seeks back to frame 0.
     */
    private static final Map<String, CachedClip> CACHE = new HashMap<>();

    private static final class CachedClip {
        final AudioFormat format;
        final long lengthMicros;
        Clip clip;

        CachedClip(AudioFormat format, long lengthMicros) {
            this.format = format;
            this.lengthMicros = lengthMicros;
        }
    }

    private final byte[] audioBytes;
    private final String cacheKey;
    private AudioFormat audioFormat;
    private long microsecondLength = TIME_UNKNOWN;
    private Clip clip;
    private LineListener lineListener;

    public WavPlayer(byte[] audioBytes, String contentType) {
        super(contentType != null ? contentType : "audio/x-wav");
        if (audioBytes == null) {
            throw new IllegalArgumentException("Audio data cannot be null");
        }
        this.audioBytes = audioBytes;
        this.cacheKey = audioBytes.length + ":" + Arrays.hashCode(audioBytes);
    }

    @Override
    public void realize() throws MediaException {
        ensureClosedCheck();
        if (state != UNREALIZED) {
            return;
        }
        CachedClip cached;
        synchronized (CACHE) {
            cached = CACHE.get(cacheKey);
        }
        if (cached == null) {
            try (AudioInputStream ais = openAudioInputStream()) {
                AudioFormat format = ais.getFormat();
                long frames = ais.getFrameLength();
                float frameRate = format.getFrameRate();
                long length = TIME_UNKNOWN;
                if (frames > 0 && frameRate > 0f) {
                    length = (long) ((frames / (double) frameRate) * 1_000_000.0);
                }
                cached = new CachedClip(format, length);
                synchronized (CACHE) {
                    CachedClip old = CACHE.putIfAbsent(cacheKey, cached);
                    if (old != null) {
                        cached = old;
                    }
                }
            } catch (UnsupportedAudioFileException e) {
                throw new MediaException("Unsupported sampled audio format: " + e.getMessage());
            } catch (IOException e) {
                throw new MediaException("Failed to read sampled audio stream: " + e.getMessage());
            }
        }
        this.audioFormat = cached.format;
        this.microsecondLength = cached.lengthMicros;
        this.state = REALIZED;
    }

    @Override
    public void prefetch() throws MediaException {
        ensureClosedCheck();
        if (state == UNREALIZED) {
            realize();
        }
        if (state == PREFETCHED || state == STARTED) {
            return;
        }
        try {
            synchronized (CACHE) {
                CachedClip cached = CACHE.get(cacheKey);
                if (cached == null) {
                    throw new MediaException("Audio clip is not realized");
                }
                if (cached.clip == null || !cached.clip.isOpen()) {
                    try (AudioInputStream ais = openAudioInputStream()) {
                        Clip opened = AudioSystem.getClip();
                        opened.open(ais);
                        cached.clip = opened;
                    }
                }
                this.clip = cached.clip;
            }
            attachLineListener();
            this.state = PREFETCHED;
        } catch (UnsupportedAudioFileException e) {
            throw new MediaException("Unsupported sampled audio format: " + e.getMessage());
        } catch (LineUnavailableException | IOException e) {
            throw new MediaException("Failed to prefetch audio clip: " + e.getMessage());
        }
    }

    @Override
    public void start() throws MediaException {
        ensureClosedCheck();
        if (state == UNREALIZED || state == REALIZED) {
            prefetch();
        }
        if (state == STARTED) {
            return;
        }
        if (clip == null) {
            throw new MediaException("Audio clip is not prefetched");
        }
        if (clip.isRunning()) {
            clip.stop();
        }
        clip.setFramePosition(0);
        if (loopCount == -1) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.loop(Math.max(0, loopCount - 1));
        }
        clip.start();
        this.state = STARTED;
        notifyListeners(PlayerListener.STARTED, Long.valueOf(getMediaTime()));
    }

    @Override
    public void stop() throws MediaException {
        ensureClosedCheck();
        if (state != STARTED) {
            return;
        }
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
        this.state = PREFETCHED;
        notifyListeners(PlayerListener.STOPPED, Long.valueOf(getMediaTime()));
    }

    @Override
    public void deallocate() throws MediaException {
        ensureClosedCheck();
        if (state == STARTED) {
            stop();
        }
        // The clip stays open in CACHE so the next player for this sound can
        // start at once. Just take our listener off it.
        detachLineListener();
        this.clip = null;
        if (state == PREFETCHED) {
            this.state = REALIZED;
        }
    }

    @Override
    public long setMediaTime(long now) throws MediaException {
        ensureClosedCheck();
        if (state == UNREALIZED) {
            realize();
        }
        long clamped = Math.max(0L, now);
        if (microsecondLength > 0 && clamped > microsecondLength) {
            clamped = microsecondLength;
        }
        if (clip != null && clip.isOpen()) {
            clip.setMicrosecondPosition(clamped);
        }
        return getMediaTime();
    }

    @Override
    public long getMediaTime() {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
        if (clip != null && clip.isOpen()) {
            return clip.getMicrosecondPosition();
        }
        return 0L;
    }

    @Override
    public long getDuration() {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
        if (clip != null && clip.isOpen() && clip.getMicrosecondLength() > 0) {
            return clip.getMicrosecondLength();
        }
        return microsecondLength;
    }

    private AudioInputStream openAudioInputStream() throws UnsupportedAudioFileException, IOException {
        return AudioSystem.getAudioInputStream(new BufferedInputStream(new ByteArrayInputStream(audioBytes)));
    }

    private void attachLineListener() {
        if (clip == null || lineListener != null) {
            return;
        }
        lineListener = event -> {
            if (event.getType() == LineEvent.Type.STOP && state == STARTED) {
                boolean loopingForever = (loopCount == -1);
                boolean stillRunning = clip != null && clip.isRunning();
                if (!loopingForever && !stillRunning) {
                    state = PREFETCHED;
                    notifyListeners(PlayerListener.END_OF_MEDIA, Long.valueOf(getMediaTime()));
                }
            }
        };
        clip.addLineListener(lineListener);
    }

    private void detachLineListener() {
        if (clip != null && lineListener != null) {
            clip.removeLineListener(lineListener);
            lineListener = null;
        }
    }

    private void ensureClosedCheck() {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
    }
}
