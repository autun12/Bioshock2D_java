package javax.microedition.midlet;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

/**
 * Stub of the MIDP MIDlet class. The real port must supply the platform side.
 */
public abstract class MIDlet {
    private static final Map<String, String> COMBINED_PROPERTIES = loadCombinedProperties();
    private final Map<String, String> properties = new TreeMap<>(COMBINED_PROPERTIES);

    protected MIDlet() {
    }

    protected abstract void startApp();

    protected abstract void pauseApp();

    protected abstract void destroyApp(boolean unconditional);

    public final void notifyDestroyed() {
        System.exit(0);
    }

    public final void notifyPaused() {
        throw new UnsupportedOperationException("MIDlet.notifyPaused is not implemented yet");
    }

    public final void resumeRequest() {
        throw new UnsupportedOperationException("MIDlet.resumeRequest is not implemented yet");
    }

    public String getAppProperty(String key) {
        if (key == null) {
            throw new NullPointerException("Property key cannot be null");
        } else {
            return properties.get(key);
        }
    }

    public boolean platformRequest(String url) {
        return false;
    }

    public void checkPermission(String permission) {
        throw new UnsupportedOperationException("MIDlet.checkPermission is not implemented yet");
    }

    private static Map<String, String> loadCombinedProperties() {
        Map<String, String> merged = new TreeMap<>();
        ClassLoader cl = MIDlet.class.getClassLoader();
        if (cl == null) {
            return Collections.unmodifiableMap(merged);
        }

        // 1. Load JAR manifest (META-INF/MANIFEST.MF)
        try (InputStream in = cl.getResourceAsStream("META-INF/MANIFEST.MF")) {
            if (in != null) {
                Manifest manifest = new Manifest(in);
                Attributes mainAttrs = manifest.getMainAttributes();
                for (Map.Entry<Object, Object> entry : mainAttrs.entrySet()) {
                    if (entry.getKey() != null && entry.getValue() != null) {
                        merged.put(entry.getKey().toString(), entry.getValue().toString().trim());
                    }
                }
            }
        } catch (IOException ignored) {
        }

        // 2. Overlay JAD descriptor (*.jad on classpath, if present) so JAD wins on
        // overlap
        try (InputStream jadStream = findJadStream(cl)) {
            if (jadStream != null) {
                parseJadStream(jadStream, merged);
            }
        } catch (IOException ignored) {
        }

        return Collections.unmodifiableMap(merged);
    }

    private static InputStream findJadStream(ClassLoader cl) {
        // Check a standard /app.jad first; extend if your .jad has a specific filename
        InputStream direct = cl.getResourceAsStream("app.jad");
        if (direct != null) {
            return direct;
        }
        return null;
    }

    private static void parseJadStream(InputStream in, Map<String, String> target) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                int colon = line.indexOf(':');
                if (colon > 0) {
                    String k = line.substring(0, colon).trim();
                    String v = line.substring(colon + 1).trim();
                    target.put(k, v);
                }
            }
        }
    }
}
