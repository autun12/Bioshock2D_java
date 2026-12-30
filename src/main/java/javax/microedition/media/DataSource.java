package javax.microedition.media;

import java.io.IOException;
import java.io.InputStream;

/**
 * Stub of the MIDP DataSource interface.
 */
public interface DataSource {

    String getContentType();

    InputStream openInputStream() throws IOException;

    InputStream openStream() throws IOException;
}
