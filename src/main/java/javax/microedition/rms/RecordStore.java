package javax.microedition.rms;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.io.IOException;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Stub of the MIDP RecordStore. Stores nothing yet.
 */
public class RecordStore {
    public static final int AUTHMODE_PRIVATE = 0;
    public static final int AUTHMODE_ANY = 1;
    private static final String DIR_PROPERTY = System.getProperty("user.home") + "/.bioshock2d/rms";
    private static final int MAGIC = 0x524D5331;
    private static final int VERSION_FORMAT = 1;

    private static final Map<String, RecordStore> OPEN_STORES = new HashMap<>();

    private final String name;
    private final File file;
    private final TreeMap<Integer, byte[]> records = new TreeMap<>();
    private int nextRecordId = 1;
    private int version = 0;
    private long lastModified = 0L;
    private boolean open = true;
    private final List<RecordListener> listeners = new ArrayList<>();

    private RecordStore(String name, File file) {
        this.name = name;
        this.file = file;
    }

    public static RecordStore openRecordStore(String recordStoreName, boolean createIfNecessary)
            throws RecordStoreException {
        if (recordStoreName == null || recordStoreName.isEmpty()) {
            throw new IllegalArgumentException("RecordStore name cannot be null or empty");
        }

        RecordStore existing = OPEN_STORES.get(recordStoreName);
        if (existing != null) {
            if (!existing.open) {
                existing.open = true;
            }
            return existing;
        }
        File targetFile = storeFileForName(recordStoreName);
        RecordStore store = new RecordStore(recordStoreName, targetFile);

        if (targetFile.exists()) {
            try {
                store.loadFromDisk();
            } catch (IOException e) {
                throw new RecordStoreException(
                        "Failed to load RecordStore '" + recordStoreName + "': " + e.getMessage());
            }
        } else {
            if (!createIfNecessary) {
                throw new RecordStoreNotFoundException("RecordStore not found: " + recordStoreName);
            }
            store.lastModified = System.currentTimeMillis();
            try {
                store.saveToDisk();
            } catch (IOException e) {
                throw new RecordStoreException(
                        "Failed to create RecordStore '" + recordStoreName + "': " + e.getMessage());
            }
        }

        OPEN_STORES.put(recordStoreName, store);
        return store;
    }

    public static RecordStore openRecordStore(String recordStoreName, boolean createIfNecessary,
            int authmode, boolean writable) throws RecordStoreException {
        return openRecordStore(recordStoreName, createIfNecessary);
    }

    public static RecordStore openRecordStore(String recordStoreName, String vendorName,
            String suiteName) throws RecordStoreException {
        return openRecordStore(recordStoreName, true);
    }

    public static void deleteRecordStore(String recordStoreName) throws RecordStoreException {
        if (recordStoreName == null || recordStoreName.isEmpty()) {
            throw new IllegalArgumentException("RecordStore name cannot be null or empty");
        }
        RecordStore openStore = OPEN_STORES.get(recordStoreName);
        if (openStore != null && openStore.open) {
            throw new RecordStoreException("Cannot delete open RecordStore: " + recordStoreName);
        }
        OPEN_STORES.remove(recordStoreName);

        File targetFile = storeFileForName(recordStoreName);
        if (!targetFile.exists()) {
            throw new RecordStoreNotFoundException("RecordStore not found: " + recordStoreName);
        }
        if (!targetFile.delete()) {
            throw new RecordStoreException("Failed to delete RecordStore file: " + targetFile.getAbsolutePath());
        }
    }

    public static String[] listRecordStores() throws RecordStoreException {
        File dir = rmsDirectory();
        if (!dir.exists() || !dir.isDirectory()) {
            return null;
        }
        File[] files = dir.listFiles((d, fname) -> fname.endsWith(".rms"));
        if (files == null || files.length == 0) {
            return null;
        }
        String[] names = new String[files.length];
        for (int i = 0; i < files.length; i++) {
            String base = files[i].getName().substring(0, files[i].getName().length() - 4);
            names[i] = new String(Base64.getUrlDecoder().decode(base), StandardCharsets.UTF_8);
        }
        return names;
    }

    public void closeRecordStore() throws RecordStoreException {
        try {
            saveToDisk();
        } catch (IOException e) {
            throw new RecordStoreException("Failed to flush RecordStore '" + name + "': " + e.getMessage());
        } finally {
            open = false;
            OPEN_STORES.remove(name);
        }
    }

    public String getName() throws RecordStoreNotOpenException {
        return name;
    }

    public int getVersion() throws RecordStoreNotOpenException {
        return version;
    }

    public int getNumRecords() throws RecordStoreNotOpenException {
        return records.size();
    }

    public int getSize() throws RecordStoreNotOpenException {
        int total = 0;
        for (byte[] data : records.values()) {
            total += data.length;
        }

        return total;
    }

    public int getSizeAvailable() throws RecordStoreNotOpenException {
        return 64 * 1024;
    }

    public long getLastModified() throws RecordStoreNotOpenException {
        return lastModified;
    }

    public synchronized int addRecord(byte[] data, int offset, int numBytes) throws RecordStoreException {
        checkOpen();
        byte[] copy = new byte[Math.max(numBytes, 0)];
        if (data != null && numBytes > 0) {
            if (offset < 0 || offset + numBytes > data.length) {
                throw new ArrayIndexOutOfBoundsException("Invalid offset or length");
            }
            System.arraycopy(data, offset, copy, 0, numBytes);
        }
        int id = nextRecordId++;
        records.put(id, copy);
        commit();
        notifyAdded(id);
        return id;
    }

    public synchronized void setRecord(int recordId, byte[] data, int offset, int numBytes)
            throws RecordStoreException {
        checkOpen();
        if (!records.containsKey(recordId)) {
            throw new InvalidRecordIDException("Invalid record ID: " + recordId);
        }
        byte[] copy = new byte[Math.max(numBytes, 0)];
        if (data != null && numBytes > 0) {
            if (offset < 0 || offset + numBytes > data.length) {
                throw new ArrayIndexOutOfBoundsException("Invalid offset or length");
            }
            System.arraycopy(data, offset, copy, 0, numBytes);
        }
        records.put(recordId, copy);
        commit();
        notifyChanged(recordId);
    }

    public synchronized void deleteRecord(int recordId) throws RecordStoreException {
        checkOpen();
        if (records.remove(recordId) == null) {
            throw new InvalidRecordIDException("Invalid record ID: " + recordId);
        }
        commit();
        notifyDeleted(recordId);
    }

    public synchronized int getNextRecordID() throws RecordStoreException {
        checkOpen();
        return nextRecordId;
    }

    public void addRecordListener(RecordListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeRecordListener(RecordListener listener) {
        listeners.remove(listener);
    }

    public int getRecordSize(int recordId) throws RecordStoreException {
        byte[] data = records.get(recordId);
        if (data == null) {
            throw new InvalidRecordIDException("Invalid record ID: " + recordId);
        }
        return data.length;
    }

    public byte[] getRecord(int recordId) throws RecordStoreException {
        byte[] data = records.get(recordId);
        if (data == null) {
            throw new InvalidRecordIDException("Invalid record ID: " + recordId);
        }
        byte[] copy = new byte[data.length];
        System.arraycopy(data, 0, copy, 0, data.length);
        return copy;
    }

    public int getRecord(int recordId, byte[] buffer, int offset) throws RecordStoreException {
        byte[] data = records.get(recordId);
        if (data == null) {
            throw new InvalidRecordIDException("Invalid record ID: " + recordId);
        }
        if (buffer == null) {
            throw new NullPointerException("Target buffer cannot be null");
        }
        if (offset < 0 || buffer.length - offset < data.length) {
            throw new ArrayIndexOutOfBoundsException("Buffer too small for record size " + data.length);
        }
        System.arraycopy(data, 0, buffer, offset, data.length);
        return data.length;
    }

    public RecordEnumeration enumerateRecords(RecordFilter filter, RecordComparator comparator,
            boolean keepUpdated) throws RecordStoreNotOpenException {
        checkOpen();
        return new StoreEnumeration(filter, comparator, keepUpdated);
    }

    private void checkOpen() throws RecordStoreNotOpenException {
        if (!open) {
            throw new RecordStoreNotOpenException("RecordStore is closed: " + name);
        }
    }

    private void commit() throws RecordStoreException {
        version++;
        lastModified = System.currentTimeMillis();
        try {
            saveToDisk();
        } catch (IOException e) {
            throw new RecordStoreException("Failed to save RecordStore '" + name + "': " + e.getMessage());
        }
    }

    private void notifyAdded(int id) {
        for (RecordListener l : new ArrayList<>(listeners)) {
            l.recordAdded(this, id);
        }
    }

    private void notifyChanged(int id) {
        for (RecordListener l : new ArrayList<>(listeners)) {
            l.recordChanged(this, id);
        }
    }

    private void notifyDeleted(int id) {
        for (RecordListener l : new ArrayList<>(listeners)) {
            l.recordDeleted(this, id);
        }
    }

    private final class StoreEnumeration implements RecordEnumeration {
        private final RecordFilter filter;
        private final RecordComparator comparator;
        private final List<Integer> ids = new ArrayList<>();
        private boolean keepUpdated;
        private boolean destroyed;
        private int cursor = -1;

        StoreEnumeration(RecordFilter filter, RecordComparator comparator, boolean keepUpdated) {
            this.filter = filter;
            this.comparator = comparator;
            this.keepUpdated = keepUpdated;
            rebuildIds();
        }

        private synchronized void rebuildIds() {
            ids.clear();
            for (Map.Entry<Integer, byte[]> e : records.entrySet()) {
                if (filter == null || filter.matches(e.getValue())) {
                    ids.add(e.getKey());
                }
            }
            if (comparator != null) {
                Collections.sort(ids, new Comparator<Integer>() {
                    public int compare(Integer a, Integer b) {
                        int r = comparator.compare(records.get(a), records.get(b));
                        return r < 0 ? -1 : (r > 0 ? 1 : 0);
                    }
                });
            }
            if (cursor >= ids.size()) {
                cursor = ids.size() - 1;
            }
        }

        public synchronized int numRecords() {
            return ids.size();
        }

        public synchronized byte[] nextRecord() throws InvalidRecordIDException, RecordStoreException {
            int id = nextRecordId();
            return getRecord(id);
        }

        public synchronized int nextRecordId() throws InvalidRecordIDException {
            if (cursor + 1 >= ids.size()) {
                throw new InvalidRecordIDException("No next record");
            }
            cursor++;
            return ids.get(cursor);
        }

        public synchronized byte[] previousRecord() throws InvalidRecordIDException, RecordStoreException {
            int id = previousRecordId();
            return getRecord(id);
        }

        public synchronized int previousRecordId() throws InvalidRecordIDException {
            if (cursor - 1 < 0) {
                throw new InvalidRecordIDException("No previous record");
            }
            cursor--;
            return ids.get(cursor);
        }

        public synchronized boolean hasNextElement() {
            return cursor + 1 < ids.size();
        }

        public synchronized boolean hasPreviousElement() {
            return cursor - 1 >= 0;
        }

        public synchronized void reset() {
            cursor = -1;
        }

        public synchronized void rebuild() {
            rebuildIds();
            reset();
        }

        public synchronized void keepUpdated(boolean keepUpdated) {
            this.keepUpdated = keepUpdated;
        }

        public synchronized boolean isKeptUpdated() {
            return keepUpdated;
        }

        public synchronized void destroy() {
            destroyed = true;
            ids.clear();
        }
    }

    private void loadFromDisk() throws IOException {
        records.clear();
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            int magic = in.readInt();
            if (magic != MAGIC) {
                throw new IOException("Corrupt RMS header");
            }
            int fmtVersion = in.readInt();
            if (fmtVersion != VERSION_FORMAT) {
                throw new IOException("Unsupported RMS file version: " + fmtVersion);
            }
            this.nextRecordId = in.readInt();
            this.version = in.readInt();
            this.lastModified = in.readLong();
            int count = in.readInt();
            for (int i = 0; i < count; i++) {
                int id = in.readInt();
                int len = in.readInt();
                if (len < 0) {
                    throw new EOFException("Negative record length");
                }
                byte[] payload = new byte[len];
                in.readFully(payload);
                records.put(id, payload);
            }
        }
    }

    private void saveToDisk() throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create RMS directory: " + parent.getAbsolutePath());
        }
        File tempFile = new File(parent, file.getName() + ".tmp");
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tempFile)))) {
            out.writeInt(MAGIC);
            out.writeInt(VERSION_FORMAT);
            out.writeInt(nextRecordId);
            out.writeInt(version);
            out.writeLong(lastModified);
            out.writeInt(records.size());
            for (Map.Entry<Integer, byte[]> entry : records.entrySet()) {
                byte[] payload = entry.getValue();
                out.writeInt(entry.getKey());
                out.writeInt(payload.length);
                out.write(payload);
            }
        }
        if (file.exists() && !file.delete()) {
            throw new IOException("Could not replace existing RMS file: " + file.getAbsolutePath());
        }
        if (!tempFile.renameTo(file)) {
            throw new IOException("Could not move temp RMS file into place: " + file.getAbsolutePath());
        }
    }

    private static File rmsDirectory() {
        String customDir = System.getProperty(DIR_PROPERTY);
        if (customDir != null && !customDir.isBlank()) {
            return new File(customDir);
        }
        String home = System.getProperty("user.home", ".");
        return new File(home, ".bioshock2d/rms");
    }

    private static File storeFileForName(String recordStoreName) {
        String encoded = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(recordStoreName.getBytes(StandardCharsets.UTF_8));
        return new File(rmsDirectory(), encoded + ".rms");
    }
}
