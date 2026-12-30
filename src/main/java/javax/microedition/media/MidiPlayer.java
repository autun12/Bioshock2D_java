package javax.microedition.media;

import java.io.ByteArrayInputStream;
import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaEventListener;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;

public class MidiPlayer extends AbstractPlayer {
    private static final int MIDI_END_OF_TRACK_META = 47;

    private final byte[] midiBytes;
    private Sequence sequence;
    private Sequencer sequencer;
    private MetaEventListener endOfTrackListener;

    public MidiPlayer(byte[] midiBytes, String contentType) {
        super(contentType != null ? contentType : "audio/midi");
        if (midiBytes == null) {
            throw new IllegalArgumentException("MIDI data cannot be null");
        }
        this.midiBytes = midiBytes;
    }

    @Override
    public void realize() throws MediaException {
        ensureClosedCheck();
        if (state != UNREALIZED) {
            return;
        }
        try {
            this.sequence = MidiSystem.getSequence(new ByteArrayInputStream(midiBytes));
            this.state = REALIZED;
        } catch (InvalidMidiDataException e) {
            throw new MediaException("Invalid MIDI data: " + e.getMessage());
        } catch (Exception e) {
            throw new MediaException("Failed to realize MIDI player: " + e.getMessage());
        }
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
            if (sequencer == null) {
                sequencer = MidiSystem.getSequencer();
            }
            if (!sequencer.isOpen()) {
                sequencer.open();
            }
            sequencer.setSequence(sequence);
            attachEndOfTrackListener();
            this.state = PREFETCHED;
        } catch (MidiUnavailableException | InvalidMidiDataException e) {
            throw new MediaException("Failed to prefetch MIDI sequencer: " + e.getMessage());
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
        try {
            if (loopCount == -1) {
                sequencer.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
            } else {
                sequencer.setLoopCount(Math.max(0, loopCount - 1));
            }
            sequencer.start();
            this.state = STARTED;
            notifyListeners(PlayerListener.STARTED, Long.valueOf(getMediaTime()));
        } catch (Exception e) {
            throw new MediaException("Failed to start MIDI playback: " + e.getMessage());
        }
    }

    @Override
    public void stop() throws MediaException {
        ensureClosedCheck();
        if (state != STARTED) {
            return;
        }
        if (sequencer != null && sequencer.isRunning()) {
            sequencer.stop();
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
        if (sequencer != null) {
            detachEndOfTrackListener();
            if (sequencer.isOpen()) {
                sequencer.close();
            }
            sequencer = null;
        }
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
        long duration = getDuration();
        if (duration > 0 && clamped > duration) {
            clamped = duration;
        }
        if (sequencer != null && sequencer.isOpen()) {
            sequencer.setMicrosecondPosition(clamped);
        }
        return getMediaTime();
    }

    @Override
    public long getMediaTime() {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
        if (sequencer != null && sequencer.isOpen()) {
            return sequencer.getMicrosecondPosition();
        }
        return 0L;
    }

    @Override
    public long getDuration() {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
        if (sequence != null) {
            long len = sequence.getMicrosecondLength();
            return len >= 0 ? len : TIME_UNKNOWN;
        }
        return TIME_UNKNOWN;
    }

    private void attachEndOfTrackListener() {
        if (sequencer == null || endOfTrackListener != null) {
            return;
        }
        endOfTrackListener = meta -> {
            if (meta.getType() == MIDI_END_OF_TRACK_META && state == STARTED) {
                boolean loopingForever = (loopCount == -1);
                boolean isRunning = sequencer != null && sequencer.isRunning();
                if (!loopingForever && !isRunning) {
                    state = PREFETCHED;
                    notifyListeners(PlayerListener.END_OF_MEDIA, Long.valueOf(getMediaTime()));
                }
            }
        };
        sequencer.addMetaEventListener(endOfTrackListener);
    }

    private void detachEndOfTrackListener() {
        if (sequencer != null && endOfTrackListener != null) {
            sequencer.removeMetaEventListener(endOfTrackListener);
            endOfTrackListener = null;
        }
    }

    private void ensureClosedCheck() {
        if (state == CLOSED) {
            throw new IllegalStateException("Player is CLOSED");
        }
    }
}
