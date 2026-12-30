package javax.microedition.media;

import java.io.IOException;
import java.io.InputStream;

/**
 * Stub of the MIDP Manager class. Creates no player yet.
 */
public class Manager {
    public static final String TONE_DEVICE_LOCATOR = "device://tone";

    private Manager() {
    }

    public static Player createPlayer(String locator) throws IOException, MediaException {
        throw new UnsupportedOperationException("Manager.createPlayer is not implemented yet");
    }

    public static Player createPlayer(InputStream stream, String type) throws IOException, MediaException {
        if (stream == null) {
            throw new IOException("Audio stream is null");
        }

        byte[] bytes = stream.readAllBytes();
        if ("audio/midi".equalsIgnoreCase(type) || "audio/sp-midi".equalsIgnoreCase(type)) {
            return new MidiPlayer(bytes, type);
        } else if ("audio/wav".equalsIgnoreCase(type)) {
            return new WavPlayer(bytes, type);
        }

        return null;
    }

    public static Player createPlayer(DataSource source) throws IOException, MediaException {
        throw new UnsupportedOperationException("Manager.createPlayer is not implemented yet");
    }

    public static String[] getSupportedContentTypes(String protocol) {
        throw new UnsupportedOperationException("Manager.getSupportedContentTypes is not implemented yet");
    }

    public static String[] getSupportedProtocols(String contentType) {
        throw new UnsupportedOperationException("Manager.getSupportedProtocols is not implemented yet");
    }

    public static void playTone(int note, int duration, int volume) throws MediaException {
        throw new UnsupportedOperationException("Manager.playTone is not implemented yet");
    }
}
