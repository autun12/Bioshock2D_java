package javax.microedition.rms;

/**
 * Stub of the MIDP RecordComparator interface.
 */
public interface RecordComparator {

    int EQUIVALENT = 0;
    int PRECEDES = -1;
    int FOLLOWS = 1;

    int compare(byte[] rec1, byte[] rec2);
}
