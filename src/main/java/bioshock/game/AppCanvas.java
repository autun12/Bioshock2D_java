package bioshock.game;

import com.nokia.mid.ui.FullCanvas;
import java.io.DataInputStream;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;
import javax.microedition.midlet.MIDlet;
import javax.microedition.rms.RecordStore;

// $SF: renamed from: ag
public abstract class AppCanvas extends FullCanvas implements Runnable {
    // $SF: renamed from: pu
    private static TriangleRenderer triangleRenderer;
    // $SF: renamed from: pv
    public static AppCanvas instance;
    // $SF: renamed from: pw
    public int animationDeltaX;
    // $SF: renamed from: px
    public int animationDeltaY;
    // $SF: renamed from: py
    private long startTime;
    // $SF: renamed from: pz
    public static Thread appThread;
    // $SF: renamed from: pA
    private static volatile byte lifecycleState;
    // $SF: renamed from: pB
    private long lastFrameTime;
    public MIDlet midlet;
    // $SF: renamed from: pC
    private volatile boolean pendingEventReady;
    // $SF: renamed from: pD
    private volatile int pendingEventType;
    // $SF: renamed from: pE
    private volatile byte[] pendingEventData;
    // $SF: renamed from: pF
    private Object eventLock;
    // $SF: renamed from: pG
    public static byte[] inputBuffer;
    // $SF: renamed from: pH
    public static byte[] outputBuffer;
    // $SF: renamed from: pI
    public static int inputBufferPosition;
    // $SF: renamed from: pJ
    public static int outputBufferPosition;
    // $SF: renamed from: pK
    private boolean initialized;
    // $SF: renamed from: pL
    public boolean isRunning;
    // $SF: renamed from: pM
    private boolean isActive;
    // $SF: renamed from: pN
    private boolean isEnabled;
    // $SF: renamed from: pO
    private byte[] stringData;
    // $SF: renamed from: pP
    private char[] stringOffsets;
    // $SF: renamed from: pQ
    private String[] cachedStrings;
    // $SF: renamed from: pR
    private BitmapFont bitmapFont;
    // $SF: renamed from: pS
    private DataInputStream bitInputStream;
    // $SF: renamed from: pT
    private int currentInputByte;
    // $SF: renamed from: pU
    private int inputBitsRemaining;
    // $SF: renamed from: pV
    private short[] loadedResourceIds;
    // $SF: renamed from: pW
    private int[][] frameOffsets;
    // $SF: renamed from: pX
    private byte[][] frameDataBytes;
    // $SF: renamed from: pY
    private int[][] frameDataValues;
    // $SF: renamed from: pZ
    private char[][] animationFrameOffsets;
    // $SF: renamed from: qa
    private int[][] animationFrameData;
    // $SF: renamed from: qb
    private int[][] animationFrameSequences;
    // $SF: renamed from: qc
    private int[][] frameSequenceData;
    // $SF: renamed from: qd
    private char[][] frameSequenceOffsets;
    // $SF: renamed from: qe
    private char[][] additionalFrameData;
    // $SF: renamed from: qf
    private DataInputStream dataInputStream;
    // $SF: renamed from: qg
    private short[] animationStates;
    // $SF: renamed from: qh
    private int currentResourceSlot;
    // $SF: renamed from: qi
    private Object keyLock;
    // $SF: renamed from: qk
    private byte[] keyStateBuffer;
    // $SF: renamed from: ql
    private byte[] keyFlags;
    // $SF: renamed from: qm
    private int unusedKeyMaskA;
    // $SF: renamed from: qn
    private int pressedKeyMask;
    // $SF: renamed from: qo
    private int unusedKeyMaskB;
    // $SF: renamed from: qp
    private boolean keyPressPending;
    // $SF: renamed from: qq
    private boolean anyKeyPressed;
    // $SF: renamed from: qr
    private static int[] specialKeys;
    // $SF: renamed from: qs
    private final Object unusedLock;
    // $SF: renamed from: qu
    private int frameTime;
    // $SF: renamed from: qv
    private int targetFrameTime;
    // $SF: renamed from: qw
    private int maxFrameTime;
    // $SF: renamed from: qx
    private boolean isPaused;
    // $SF: renamed from: qy
    private int screenWidth;
    // $SF: renamed from: qz
    private int screenHeight;
    // $SF: renamed from: qA
    private int leftMargin;
    // $SF: renamed from: qB
    private int topMargin;
    // $SF: renamed from: qE
    private int requestedScreenWidth;
    // $SF: renamed from: qF
    private int requestedScreenHeight;
    // $SF: renamed from: qG
    private volatile int pendingSystemEvent;
    // $SF: renamed from: qH
    private volatile boolean fillScreenMargins;
    // $SF: renamed from: qI
    private volatile boolean repaintPending;
    // $SF: renamed from: qJ
    private volatile boolean paintPending;
    // $SF: renamed from: qK
    private volatile long systemEventTimestamp;
    // $SF: renamed from: qL
    private int lastLifecycleEvent;
    // $SF: renamed from: qM
    private int pendingSleepTime;
    // $SF: renamed from: qj
    private static final int[] keyMappings = new int[64];

    static {
        AppCanvas.keyMappings[1] = -1;
        AppCanvas.keyMappings[2] = -3;
        AppCanvas.keyMappings[3] = 35;
        AppCanvas.keyMappings[4] = -8;
        AppCanvas.keyMappings[5] = -4;
        AppCanvas.keyMappings[6] = -2;
        AppCanvas.keyMappings[8] = -5;
        AppCanvas.keyMappings[9] = -10;
        AppCanvas.keyMappings[10] = 42;
        for (int i = 0; i < 10; i++) {
            AppCanvas.keyMappings[16 + i] = 48 + i;
        }
        AppCanvas.keyMappings[27] = -6;
        AppCanvas.keyMappings[29] = -7;
    }

    // $SF: renamed from: qt
    private static int unusedStaticValue = 1;
    // $SF: renamed from: qC
    private static int originalScreenWidth = 640;
    // $SF: renamed from: qD
    private static int originalScreenHeight = 360;

    // $SF: renamed from: b
    public abstract void draw(Graphics g);

    // $SF: renamed from: d
    public abstract void tick();

    // $SF: renamed from: cg
    public static TriangleRenderer getTriangleRenderer() {
        if (triangleRenderer == null) {
            triangleRenderer = new NokiaTriangleRenderer();
        }
        return triangleRenderer;
    }

    public final MIDlet getMIDlet() {
        return this.midlet;
    }

    // $SF: renamed from: ch
    private Object getEventLock() {
        if (this.eventLock == null) {
            this.eventLock = new Object();
        }
        return this.eventLock;
    }

    // $SF: renamed from: ci
    public void dispatchPendingEvent() {
        if (!this.pendingEventReady) {
            return;
        }

        synchronized (this.getEventLock()) {
            if (this.pendingEventReady) {
                this.pendingEventReady = false;
                this.handlePendingEvent(this.pendingEventType, this.pendingEventData);
                this.pendingEventData = null;
            }
        }
    }

    // $SF: renamed from: ba
    public static void sleep(int duration) {
        if (duration <= 0) {
            return;
        }
        if (duration >= 50) {
            Thread.yield();
        }

        try {
            Thread.sleep(duration);
        } catch (InterruptedException e) {
        }
    }

    // $SF: renamed from: d
    public static void writeBoolean(boolean value) {
        AppCanvas.writeByte((byte) (value ? 1 : 0));
    }

    // $SF: renamed from: j
    public static void writeByte(byte value) {
        outputBuffer[outputBufferPosition] = value;
        outputBufferPosition++;
    }

    // $SF: renamed from: g
    public static void writeShort(short value) {
        outputBuffer[outputBufferPosition] = (byte) (value >> 8);
        outputBufferPosition++;
        outputBuffer[outputBufferPosition] = (byte) (value & 0xff);
        outputBufferPosition++;
    }

    // $SF: renamed from: bb
    public static void writeInt(int value) {
        outputBuffer[outputBufferPosition] = (byte) (value >> 24);
        outputBufferPosition++;
        outputBuffer[outputBufferPosition] = (byte) ((value >> 16) & 0xff);
        outputBufferPosition++;
        outputBuffer[outputBufferPosition] = (byte) ((value >> 8) & 0xff);
        outputBufferPosition++;
        outputBuffer[outputBufferPosition] = (byte) (value & 0xff);
        outputBufferPosition++;
    }

    // $SF: renamed from: o
    public static void writeString(String value) {
        int v0 = value.length();
        AppCanvas.writeShort((short) v0);

        for (int i = 0; i < v0; i++) {
            outputBuffer[outputBufferPosition] = (byte) value.charAt(i);
            outputBufferPosition++;
        }
    }

    // $SF: renamed from: cj
    public static boolean readBoolean() {
        return AppCanvas.readByte() != 0;
    }

    // $SF: renamed from: ck
    public static byte readByte() {
        return inputBuffer[inputBufferPosition++];
    }

    // $SF: renamed from: cl
    public static short readShort() {
        return (short) ((inputBuffer[inputBufferPosition++] << 8) | (inputBuffer[inputBufferPosition++] & 0xff));
    }

    // $SF: renamed from: cm
    public static int readInt() {
        return (inputBuffer[inputBufferPosition++] << 24) | ((inputBuffer[inputBufferPosition++] & 0xff) << 16)
                | ((inputBuffer[inputBufferPosition++] & 0xff) << 8) | (inputBuffer[inputBufferPosition++] & 0xff);
    }

    // $SF: renamed from: cn
    public static String readString() {
        short v0 = AppCanvas.readShort();
        char[] v1 = new char[v0];

        for (int i = 0; i < v0; i++) {
            v1[i] = (char) (inputBuffer[inputBufferPosition + i] & 0xff);
        }
        inputBufferPosition += v0;
        return new String(v1);
    }

    public static int parseInt(String text, int defaultValue) {
        return AppCanvas.parseInt(text, defaultValue, 10);
    }

    // $SF: renamed from: c
    public static int parseInt(String text, int defaultValue, int radix) {
        try {
            defaultValue = Integer.parseInt(text, radix);
        } catch (Exception e) {
        }

        return defaultValue;
    }

    // $SF: renamed from: a
    public static void sortIntArray(int[] array, int length) {
        int v0 = length--;
        boolean v1;

        do {
            if (v0 != 1) {
                v0 = (v0 * 197) >> 8;
            }
            v1 = false;

            int v2 = length - v0;
            int v3 = length;

            while (v2 >= 0) {
                if (array[v2] > array[v3]) {
                    int v4 = array[v2];
                    array[v2] = array[v3];
                    array[v3] = v4;
                    v1 = true;
                }

                v2--;
                v3--;
            }
        } while (v1 || v0 > 1);
    }

    // $SF: renamed from: c
    public static boolean intersects(int x1, int y1, int width1, int height1, int x2, int y2, int width2, int height2) {
        return x1 < x2 + width2 && x2 < x1 + width1 && y1 < y2 + height2 && y2 < y1 + height1;
    }

    // $SF: renamed from: a
    public static void appendInteger(StringBuffer buffer, int value) {
        AppCanvas.appendInteger(buffer, value, 0);
    }

    // $SF: renamed from: b
    public static void appendInteger(StringBuffer buffer, int value, int minimumDigits) {
        AppCanvas.appendPaddedInteger(buffer, value, minimumDigits, buffer.length());
    }

    // $SF: renamed from: a
    public static void appendPaddedInteger(StringBuffer buffer, int value, int minimumDigits, int position) {
        if (value < 0) {
            buffer.insert(position, '-');
            value = -value;
            position++;
        }

        if (value < 65536) {
            while (true) {
                int v0 = (value * 52429) >>> 19;
                buffer.insert(position, (char) (48 + (value - ((v0 << 3) + (v0 << 1)))));
                minimumDigits--;
                if (v0 == 0) {
                    break;
                }
                value = v0;
            }

            for (; minimumDigits > 0; minimumDigits--) {
                buffer.insert(position, '0');
            }
            return;
        }

        buffer.insert(position, value);
    }

    // $SF: renamed from: bc
    public boolean deleteRecordStore(int recordStoreId) {
        return this.writeRecordStore(recordStoreId, null);
    }

    // $SF: renamed from: bd
    public byte[] readRecordStore(int storeId) {
        RecordStore v0 = null;
        byte[] v1;

        try {
            v0 = RecordStore.openRecordStore(String.valueOf(storeId), false);

            int v2 = v0.getNumRecords();
            int v3 = 0;

            for (int i = 1; i <= v2; i++) {
                v3 += v0.getRecordSize(i);
            }
            v1 = new byte[v3];
            int v4 = 0;
            for (int j = 1; j <= v2; j++) {
                v4 += v0.getRecord(j, v1, v4);
            }
        } catch (Throwable e) {
            v1 = null;
        }

        try {
            if (v0 != null) {
                v0.closeRecordStore();
            }
        } catch (Throwable e) {
        }

        return v1;
    }

    // $SF: renamed from: c
    public boolean writeRecordStore(int storeId, byte[] data) {
        String v0 = String.valueOf(storeId);
        RecordStore v1 = null;
        boolean v2 = true;

        try {
            String[] v3 = RecordStore.listRecordStores();
            if (v3 != null) {
                for (int i = 0; i < v3.length; i++) {
                    if (v0.equals(v3[i])) {
                        RecordStore.deleteRecordStore(v0);
                        break;
                    }
                }
            }

            if (data != null) {
                v1 = RecordStore.openRecordStore(v0, true);

                int v4 = (data.length + 4095) / 4096;
                int v5 = 0;

                for (int j = 1; j <= v4; j++) {
                    int v6 = data.length - v5;
                    if (v6 > 4096) {
                        v6 = 4096;
                    }
                    v1.addRecord(data, v5, v6);
                    v5 += v6;
                }
            }
        } catch (Throwable e) {
            v2 = false;
        }

        try {
            if (v1 != null) {
                v1.closeRecordStore();
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }

        return v2;
    }

    // $SF: renamed from: e
    public synchronized void initialize(boolean value) {
        if (!this.initialized) {
            this.initialized = true;
            this.isRunning = true;
            this.isActive = true;
            this.isEnabled = true;
        }
    }

    // $SF: renamed from: co
    public final boolean isActive() {
        this.initialize(false);
        return this.isActive;
    }

    // $SF: renamed from: be
    public final void vibrate(int duration) {
        if (this.isActive()) {
            try {
                Display.getDisplay(this.midlet).vibrate(duration);
            } catch (Throwable e) {
            }
        }
    }

    // $SF: renamed from: bf
    public final String getString(int index) {
        if (this.cachedStrings != null) {
            return this.cachedStrings[index];
        }

        char v0 = this.stringOffsets[index];
        int v1 = this.stringOffsets[index + 1] - v0;

        if (this.stringOffsets[0] != '\000') {
            v1 -= 2;
        }
        String v2 = null;
        try {
            v2 = new String(this.stringData, v0, v1, "UTF-8");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return v2;
    }

    // $SF: renamed from: bg
    public final void loadStringTable(int resourceId) {
        this.cachedStrings = null;
        this.stringData = null;
        this.stringOffsets = null;
        if (resourceId == -1) {
            return;
        }

        try {
            DataInputStream v0 = ResourceLoader.openStream(resourceId);
            this.stringOffsets = new char[v0.readShort() + 1];
            this.stringData = new byte[ResourceLoader.entrySizes[resourceId & 0x3ff]
                    - (this.stringOffsets.length << 1)];

            char v1 = '\000';
            int v2;

            for (v2 = 0; v2 < this.stringOffsets.length - 1; v2++) {
                this.stringOffsets[v2] = v1;
                short v3 = v0.readShort();
                if (v3 > 0) {
                    v0.readFully(this.stringData, v1, v3);
                }
                v1 += v3;
            }

            this.stringOffsets[v2] = v1;
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.decodeStringTable();
    }

    // $SF: renamed from: cp
    private void decodeStringTable() {
        this.cachedStrings = null;
        if (this.stringData == null) {
            return;
        }
        String[] v0 = new String[this.stringOffsets.length - 1];
        for (int i = 0; i < v0.length; i++) {
            v0[i] = this.getString(i);
        }
        this.cachedStrings = v0;
        this.stringData = null;
        this.stringOffsets = null;
    }

    // $SF: renamed from: b
    public void drawFilledTriangle(Graphics g, int x1, int y1, int x2, int y2, int x3, int y3, int alpha) {
        AppCanvas.getTriangleRenderer().fillTriangle(g, x1, y1, x2, y2, x3, y3, alpha);
    }

    // $SF: renamed from: cq
    public BitmapFont getBitmapFont() {
        if (this.bitmapFont == null) {
            this.bitmapFont = new BitmapFont();
        }
        return this.bitmapFont;
    }

    // $SF: renamed from: b
    public void setGlyphs(SpriteFrame[] glyphs) {
        this.getBitmapFont().setGlyphs(glyphs);
    }

    // $SF: renamed from: cr
    public int getFontHeight() {
        return this.getBitmapFont().getHeight();
    }

    // $SF: renamed from: p
    public int stringWidth(String text) {
        return this.stringWidth(text, 0, text.length());
    }

    // $SF: renamed from: d
    public int stringWidth(String text, int offset, int length) {
        return this.getBitmapFont().stringWidth(text, offset, length);
    }

    // $SF: renamed from: c
    public int charWidth(char character) {
        return this.getBitmapFont().charWidth(character);
    }

    // $SF: renamed from: b
    public void drawString(Graphics g, String text, int x, int y, int anchor) {
        this.getBitmapFont().drawString(g, text, x, y, anchor);
    }

    // $SF: renamed from: b
    public void drawString(Graphics g, StringBuffer text, int x, int y, int anchor) {
        this.getBitmapFont().drawString(g, text, x, y, anchor);
    }

    // $SF: renamed from: a
    public static void drawImageRegion(
            Image img,
            int sourceX,
            int sourceY,
            int regionWidth,
            int regionHeight,
            Graphics g,
            int destinationX,
            int destinationY) {
        g.drawRegion(
                img,
                sourceX,
                sourceY,
                regionWidth,
                regionHeight,
                Sprite.TRANS_NONE,
                destinationX,
                destinationY,
                Graphics.LEFT | Graphics.TOP);
    }

    // $SF: renamed from: bh
    public final void loadLevel(int resourceId) {
        this.bitInputStream = ResourceLoader.openStream(resourceId);
        this.currentInputByte = 0;
        this.inputBitsRemaining = 0;
        boolean v0 = this.readBits(8) << 24 < 0;
        if (this.readBitAsBoolean()) {
            this.setLevelHeader(this.readBits(10));
            if (v0) {
                this.skipSixBits();
            }
        }

        if (this.readBitAsBoolean()) {
            int v1 = this.readBits(8);
            int v2 = this.readBits(12);
            int v3 = this.readSignedBits(17);
            int v4 = this.readBits(10);
            int v5 = this.readBits(10);
            int v6 = this.readBitAsBoolean() ? this.readBits(10) : -1;
            int v7 = this.readBits(12);

            this.configureTileSet(v1, v2, v3, v4, v5, v6, v7);

            char[] v8 = new char[v7 + 1];
            int v9 = this.readBits(4);
            int v10 = 0;

            while (v10 < v7) {
                int v11 = this.readBits(v9) - 1;
                v10++;
                v8[v10] = (char) ((v11 % v2 + 1) | ((v11 / v2) << 12));
            }

            int v12 = 0;
            while (v12 < v7) {
                v12++;
                this.setTileGraphic(v6, v8[v12]);
            }

            if (v0) {
                this.skipSixBits();
            }

            int v13 = this.readBits(12);
            int v14 = this.readBits(12);

            this.createTileMap(v13, v14);
            int v15 = 0;
            for (; v7 > 0; v7 >>= 1) {
                v15++;
            }

            for (int i = 0; i < v14; i++) {
                for (int j = 0; j < v13; j++) {
                    this.setTile(j, i, v8[this.readBits(v15)]);
                }
            }
        }

        if (this.readBitAsBoolean()) {
            int v16 = this.readBits(16);
            int v17 = this.readBits(10);
            int v18 = this.readBits(10);
            int v19 = this.readBits(10);
            int v20 = this.readBits(5);

            for (int k = 0; k < v19; k++) {
                int v21 = this.readBits(10);
                int v22 = this.readBits(12);

                this.configureObjectGroup(v21, v22);

                int[] v23 = new int[v22];
                int v24 = 0;
                int v25 = 0;

                for (; v24 < v22; v24++) {
                    v25 += this.readBits(v20);
                    v23[v24] = v25;
                }

                for (int index = 0; index < v22; index++) {
                    this.placeObject(v21, v17 + v23[index] % v16, v18 + v23[index] / v16);
                }
                if (v0) {
                    this.skipSixBits();
                }
            }
        }

        this.bitInputStream = null;
    }

    // $SF: renamed from: cs
    private void skipSixBits() {
        this.readBits(6);
    }

    // $SF: renamed from: bi
    public final int readBits(int bitCount) {
        int v0 = 0;
        while (bitCount > 0) {
            if (this.inputBitsRemaining == 0) {
                try {
                    this.currentInputByte = this.bitInputStream.read();
                } catch (Exception e) {
                    e.printStackTrace();
                }

                this.inputBitsRemaining = 8;
            }

            int v1 = Math.min(bitCount, this.inputBitsRemaining);
            int v2 = this.currentInputByte;
            int v3 = this.inputBitsRemaining - v1;

            this.inputBitsRemaining = v3;
            bitCount -= v1;
            v0 |= (((v2 >> v3) & ~(-1 << v1)) << bitCount);
        }

        return v0;
    }

    // $SF: renamed from: bj
    public final int readSignedBits(int bitCount) {
        return this.readBits(bitCount) << (32 - bitCount) >> (32 - bitCount);
    }

    // $SF: renamed from: ct
    public final boolean readBitAsBoolean() {
        return this.readBits(1) == 1;
    }

    // $SF: renamed from: bk
    public void setLevelHeader(int value) {
    }

    // $SF: renamed from: d
    public void configureTileSet(
            int tileFormat,
            int tilesPerRow,
            int imageResourceId,
            int tileWidth,
            int tileHeight,
            int extraResourceId,
            int tileTypeCount) {
    }

    // $SF: renamed from: x
    public void setTileGraphic(int resourceId, int tileCoordinate) {
    }

    // $SF: renamed from: m
    public void createTileMap(int columnCount, int rowCount) {
    }

    // $SF: renamed from: b
    public void setTile(int column, int row, int tileId) {
    }

    // $SF: renamed from: n
    public void configureObjectGroup(int objectType, int count) {
    }

    // $SF: renamed from: c
    public void placeObject(int objectType, int x, int y) {
    }

    // $SF: renamed from: a
    public static int binarySearch(int[] sortedValues, int lastIndex, int key) {
        int v0 = 0;
        while (v0 <= lastIndex) {
            int v1 = (v0 + lastIndex) >> 1;
            int v2 = sortedValues[v1];

            if (v2 < key) {
                v0 = v1 + 1;
            } else if (v2 > key) {
                lastIndex = v1 - 1;
            } else {
                return v1;
            }
        }

        return lastIndex + 1;
    }

    // $SF: renamed from: bl
    public void loadResource(int resourceId) {
        if (this.loadedResourceIds != null) {
            for (int i = 0; i < this.loadedResourceIds.length; i++) {
                if (resourceId == (this.loadedResourceIds[i] & 0x7fff)) {
                    return;
                }
            }
        }

        this.loadedResourceIds = this.appendShort(this.loadedResourceIds, (short) resourceId);
        int v0 = this.loadedResourceIds.length - 1;
        try {
            this.dataInputStream = ResourceLoader.openStream(resourceId);
            this.dataInputStream.read();
            char v1 = this.dataInputStream.readChar();
            this.frameOffsets = this.appendIntArray(this.frameOffsets, v1);

            int[] v2 = this.frameOffsets[v0];
            int v3 = this.readFrameOffsets(v2);

            for (int j = 0; j < v1; j++) {
                v2[j] |= ((0x3f & this.readSignedVarInt16()) << 10);
            }
            this.frameDataBytes = this.appendByteArray(this.frameDataBytes, v3);
            byte[] v4 = this.frameDataBytes[v0];
            this.frameDataValues = this.appendIntArray(this.frameDataValues, v3);

            int[] v5 = this.frameDataValues[v0];
            int v6 = 0;
            int v7 = v1;

            for (; v6 < v3; v6++) {
                v7 = this.readUnsignedVarInt16();
                v4[v6] = (byte) v7;
                v5[v6] = v7 >> 8;
            }

            this.readFrameData(v5);
            char v8 = this.dataInputStream.readChar();
            this.animationFrameOffsets = this.appendCharArray(this.animationFrameOffsets, v8);
            this.animationFrameData = this.appendIntArray(this.animationFrameData, v8);
            int v9 = this.readFrameOffsets(this.animationFrameData[v0]);
            this.animationFrameSequences = this.appendIntArray(this.animationFrameSequences, v9);

            int[] v10 = this.animationFrameSequences[v0];
            int v11 = 0;
            int v12 = 0;

            for (; v11 < v9; v11++) {
                if (v12 == 0) {
                    v7 = this.readUnsignedVarInt16();
                    v12 = 8;
                }

                v12 -= 2;
                v10[v11] = 3 & (v7 >> v12);
            }

            this.readFrameData(v10);
            int v13 = 0;
            for (int k = 0; k < v8; k++) {
                int v14 = this.readUnsignedVarInt16();
                this.animationFrameData[v0][k] |= (v14 << 8);
                this.animationFrameOffsets[v0][k] = (char) v13;
                v13 += v14;
            }

            this.frameSequenceData = this.appendIntArray(this.frameSequenceData, v13);
            this.frameSequenceOffsets = this.appendCharArray(this.frameSequenceOffsets, v13);

            int[] v15 = this.frameSequenceData[v0];
            char[] v16 = this.frameSequenceOffsets[v0];

            for (int index = 0; index < v13; index++) {
                v15[index] = this.readSignedVarInt16() << 21;
            }
            for (int index2 = 0; index2 < v13; index2++) {
                v15[index2] |= (this.readSignedVarInt16() << 21 >>> 11);
            }
            for (int index3 = 0; index3 < v13; index3++) {
                v15[index3] |= this.readUnsignedVarInt16();
            }
            for (int index4 = 0; index4 < v13; index4++) {
                v16[index4] = (char) (this.readUnsignedVarInt16() << 6);
            }
            for (int index5 = 0; index5 < v13; index5++) {
                v16[index5] |= (char) this.readUnsignedVarInt16();
            }
            char v17 = this.dataInputStream.readChar();
            this.additionalFrameData = this.appendCharArray(this.additionalFrameData, v17);
            for (int index6 = 0; index6 < v17; index6++) {
                this.additionalFrameData[v0][index6] = (char) this.readUnsignedVarInt16();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        this.dataInputStream = null;
    }

    // $SF: renamed from: a
    private int readFrameOffsets(int[] frameOffsets) throws Exception {
        int v0 = 0;
        for (int i = 0; i < frameOffsets.length; i++) {
            int v1 = this.readUnsignedVarInt16();
            frameOffsets[i] = (v0 << 16) | v1;
            v0 += v1;
        }

        return v0;
    }

    // $SF: renamed from: b
    private void readFrameData(int[] frameData) throws Exception {
        int v0 = frameData.length;
        for (int i = 0; i < v0; i++) {
            frameData[i] |= (this.readUnsignedVarInt16() << 22);
        }
        for (int j = 0; j < v0; j++) {
            frameData[j] |= (this.readSignedVarInt16() << 22 >>> 10);
        }
        for (int k = 0; k < v0; k++) {
            frameData[k] |= (this.readSignedVarInt16() << 22 >>> 20);
        }
    }

    // $SF: renamed from: cu
    private int readUnsignedVarInt16() throws Exception {
        int v0 = this.dataInputStream.read();
        return v0 == 255 ? this.dataInputStream.readChar() : v0;
    }

    // $SF: renamed from: cv
    private int readSignedVarInt16() throws Exception {
        byte v0 = this.dataInputStream.readByte();
        return v0 == -128 ? this.dataInputStream.readShort() : v0;
    }

    // $SF: renamed from: a
    private short[] appendShort(short[] array, short length) {
        if (array == null) {
            array = new short[0];
        }
        short[] v0 = new short[array.length + 1];
        System.arraycopy(array, 0, v0, 0, array.length);
        v0[array.length] = length;
        return v0;
    }

    // $SF: renamed from: a
    private int[][] appendIntArray(int[][] array, int length) {
        if (array == null) {
            array = new int[0][];
        }
        int[][] v0 = new int[array.length + 1][];
        System.arraycopy(array, 0, v0, 0, array.length);
        v0[array.length] = new int[length];
        return v0;
    }

    // $SF: renamed from: a
    private byte[][] appendByteArray(byte[][] array, int length) {
        if (array == null) {
            array = new byte[0][];
        }
        byte[][] v0 = new byte[array.length + 1][];
        System.arraycopy(array, 0, v0, 0, array.length);
        v0[array.length] = new byte[length];
        return v0;
    }

    // $SF: renamed from: a
    private char[][] appendCharArray(char[][] array, int length) {
        if (array == null) {
            array = new char[0][];
        }
        char[][] v0 = new char[array.length + 1][];
        System.arraycopy(array, 0, v0, 0, array.length);
        v0[array.length] = new char[length];
        return v0;
    }

    // $SF: renamed from: a
    private short[] ensureShortArrayCapacity(short[] array, int minCapacity) {
        if (array == null) {
            array = new short[0];
        }

        if (minCapacity > array.length) {
            short[] v0 = new short[minCapacity];
            System.arraycopy(array, 0, v0, 0, array.length);
            array = v0;
        }

        return array;
    }

    // $SF: renamed from: d
    public void setResourceLoadedState(int resourceId, boolean loaded) {
        int v0;
        for (v0 = 0; resourceId != (this.loadedResourceIds[v0] & 0x7fff); v0++) {
        }
        if (loaded) {
            this.loadedResourceIds[v0] |= 0x8000;
        } else {
            this.loadedResourceIds[v0] &= 0x7fff;
        }
    }

    // $SF: renamed from: h
    public void setAnimation(int animationId, int resourceId, int frameIndex) {
        int v0;
        for (v0 = 0; resourceId != (this.loadedResourceIds[v0] & 0x7fff); v0++) {
        }
        int v1 = animationId * 8;
        this.animationStates = this.ensureShortArrayCapacity(this.animationStates, v1 + 8);
        this.animationStates[v1] = (short) v0;
        this.animationStates[v1 + 1] = (short) frameIndex;
        this.animationStates[v1 + 2] = 0;
        this.animationStates[v1 + 3] = (short) (this.frameOffsets[v0][frameIndex] << 16 >> 26);
        this.animationStates[v1 + 4] = 0;
        this.animationStates[v1 + 5] = 0;
        this.animationStates[v1 + 6] = 0;
        this.animationStates[v1 + 7] = 0;
    }

    // $SF: renamed from: bm
    public int getCurrentFrameIndex(int animationId) {
        return this.animationStates[animationId * 8 + 2];
    }

    // $SF: renamed from: y
    public void setCurrentFrameIndex(int animationId, int frameIndex) {
        int v0 = animationId * 8;
        short v1 = this.animationStates[v0];
        int v2 = this.frameDataValues[v1][(this.frameOffsets[v1][this.animationStates[v0 + 1]] >>> 16) + frameIndex];
        int v3 = v2 << 10 >> 22;
        int v4 = v2 << 20 >> 22;

        this.animationStates[v0 + 2] = (short) frameIndex;
        this.animationStates[v0 + 4] = 0;
        this.animationDeltaX = v3 - this.animationStates[v0 + 5];
        this.animationDeltaY = v4 - this.animationStates[v0 + 6];
        this.animationStates[v0 + 5] = (short) v3;
        this.animationStates[v0 + 6] = (short) v4;
        this.animationStates[v0 + 7] = (short) frameIndex;
    }

    // $SF: renamed from: bn
    public int getAnimationElapsedTime(int animationId) {
        int v0 = animationId * 8;
        int v1 = this.animationStates[v0 + 4];

        if (this.getAnimationFrameCount(animationId) > 0) {
            short v2 = this.animationStates[v0];
            int v3 = this.frameOffsets[v2][this.animationStates[v0 + 1]] >>> 16;
            short v4 = this.animationStates[v0 + 2];
            int v5 = v4;

            while (--v5 >= 0) {
                v1 += this.additionalFrameData[v2][this.frameDataBytes[v2][v3 + v5] & 0x3f];
            }
        }

        return v1;
    }

    // $SF: renamed from: z
    public boolean updateAnimation(int animationId, int elapsedTime) {
        int v0 = animationId * 8;
        short v1 = this.animationStates[v0 + 3];

        if (v1 == 0) {
            this.animationDeltaX = 0;
            this.animationDeltaY = 0;
            return false;
        }

        short v2 = this.animationStates[v0];
        short v3 = this.animationStates[v0 + 2];
        int v4 = elapsedTime + (this.animationStates[v0 + 4] & 0xffff);
        short v5 = this.animationStates[v0 + 5];
        short v6 = this.animationStates[v0 + 6];
        int v7 = this.frameOffsets[v2][this.animationStates[v0 + 1]];
        int v8 = v7 >>> 16;
        int v9 = v7 & 0x3ff;
        int v10 = v3 == this.animationStates[v0 + 7] ? 0 : (this.frameDataBytes[v2][v8 + v3] >> 6) & 3;
        int v11 = v1;
        int v12 = v3;
        int v13 = v5;
        int v14 = v6;
        int v15 = v3;
        char v16;

        while (true) {
            v16 = this.additionalFrameData[v2][this.frameDataBytes[v2][v8 + v12] & 0x3f];
            if (v4 < v16) {
                break;
            }
            v4 -= v16;
            v12++;

            if (v12 == v9) {
                if (v11 > 0) {
                    v11--;

                    if (v11 == 0) {
                        v4 = v16;
                        v12--;
                        break;
                    }
                }

                int v17 = this.frameDataValues[v2][v8 + (v9 - 1)];
                v12 = 0;
                v13 -= v17 << 10 >> 22;
                v14 -= v17 << 20 >> 22;
            }

            int v18 = (this.frameDataBytes[v2][v8 + v12] >> 6) & 3;
            if (v18 < v10) {
                continue;
            }

            if (v18 == 3) {
                v15 = v12;
                break;
            }

            v15 = v12;
            v10 = v18;
        }

        int v19 = this.frameDataValues[v2][v8 + v12];
        int v20 = v19 << 10 >> 22;
        int v21 = v19 << 20 >> 22;

        if ((v19 & 3) > 0 && v11 != 0 && (v12 + 1 != v9 || v11 != 1)) {
            int v22;
            int v23;
            int v24;

            if (v12 + 1 == v9) {
                int v25 = this.frameDataValues[v2][v8 + v12];
                v22 = 0;
                v23 = v25 << 10 >> 22;
                v24 = v25 << 20 >> 22;
            } else {
                v22 = v12 + 1;
                v23 = 0;
                v24 = 0;
            }

            v22 = this.frameDataValues[v2][v8 + v22];
            int v26 = (v4 << 12) / v16;
            v20 += ((v23 + (v22 << 10 >> 22) - v20) * v26) >> 12;
            v21 += ((v24 + (v22 << 20 >> 22) - v21) * v26) >> 12;
        }

        this.animationDeltaX = v20 - v13;
        this.animationDeltaY = v21 - v14;
        this.animationStates[v0 + 2] = (short) v12;
        this.animationStates[v0 + 3] = (short) v11;
        this.animationStates[v0 + 4] = (short) v4;
        this.animationStates[v0 + 5] = (short) v20;
        this.animationStates[v0 + 6] = (short) v21;
        this.animationStates[v0 + 7] = (short) v15;
        return v11 != 0;
    }

    // $SF: renamed from: a
    public void getAnimationBounds(
            SpriteFrame[] spriteFrames,
            int animationId,
            int offsetX,
            int offsetY,
            int transformFlags,
            int[] bounds) {
        if (this.getAnimationFrameCount(animationId) > 0) {
            this.calculateFrameBounds(spriteFrames, this.getCurrentDrawFrameIndex(animationId), transformFlags, bounds);
            bounds[0] += offsetX;
            bounds[1] += offsetY;
        }
    }

    // $SF: renamed from: a
    public void getFrameBounds(
            SpriteFrame[] spriteFrames,
            int resourceId,
            int frameIndex,
            int transformFlags,
            int[] bounds) {
        this.currentResourceSlot = this.findResourceSlot(resourceId);
        this.calculateFrameBounds(spriteFrames, frameIndex, transformFlags, bounds);
    }

    // $SF: renamed from: a
    private void calculateFrameBounds(SpriteFrame[] spriteFrames, int frameIndex, int transformFlags, int[] bounds) {
        int v0 = this.animationFrameData[this.currentResourceSlot][frameIndex];
        int v1 = v0 >>> 16;
        int[] v2 = this.animationFrameSequences[this.currentResourceSlot];
        int v3 = v1 + (v0 & 0xff);
        int v4 = Integer.MAX_VALUE;
        int v5 = Integer.MAX_VALUE;
        int v6 = Integer.MIN_VALUE;
        int v7 = Integer.MIN_VALUE;

        for (; v1 < v3; v1++) {
            int v8 = v2[v1];
            int v9 = (v8 & 3) ^ transformFlags;
            SpriteFrame v10 = spriteFrames[v8 >>> 22];
            int v11 = v10.offsetX + (v8 << 10 >> 22);
            int v12 = v10.offsetY + (v8 << 20 >> 22);
            int v13 = this.getAnchorX(v11, v12, v10.width, v10.height, v9);
            int v14 = this.getAnchorY(v11, v12, v10.width, v10.height, v9);
            int v15 = v13 + ((v9 & 4) == 0 ? v10.width : v10.height);
            int v16 = v14 + ((v9 & 4) == 0 ? v10.height : v10.width);

            v4 = Math.min(v4, v13);
            v5 = Math.min(v5, v14);
            v6 = Math.max(v6, v15);
            v7 = Math.max(v7, v16);
        }

        bounds[0] = v4;
        bounds[1] = v5;
        bounds[2] = v6 - v4;
        bounds[3] = v7 - v5;
    }

    // $SF: renamed from: a
    public void drawAnimation(
            Graphics g,
            SpriteFrame[] spriteFrames,
            int animationId,
            int x,
            int y,
            int transformFlags) {
        if (this.getAnimationFrameCount(animationId) == 0) {
            return;
        }
        this.drawFramePieces(g, spriteFrames, this.getCurrentDrawFrameIndex(animationId), x, y, transformFlags);
    }

    // $SF: renamed from: bo
    private int findResourceSlot(int resourceId) {
        int v0 = -1;
        for (int i = 0; i < this.loadedResourceIds.length; i++) {
            if (resourceId == (this.loadedResourceIds[i] & 0x7fff)) {
                return i;
            }
        }

        return v0;
    }

    // $SF: renamed from: a
    public void drawAnimationFrame(
            Graphics g,
            SpriteFrame[] spriteFrames,
            int resourceId,
            int frameIndex,
            int screenX,
            int screenY,
            int transformFlags) {
        this.currentResourceSlot = this.findResourceSlot(resourceId);
        this.drawFramePieces(g, spriteFrames, frameIndex, screenX, screenY, transformFlags);
    }

    // $SF: renamed from: b
    private void drawFramePieces(
            Graphics g,
            SpriteFrame[] spriteFrames,
            int frameIndex,
            int xPos,
            int yPos,
            int transformFlags) {
        int v0 = this.animationFrameData[this.currentResourceSlot][frameIndex];
        int v1 = v0 >>> 16;
        int[] v2 = this.animationFrameSequences[this.currentResourceSlot];
        int v3 = v1 + (v0 & 0xff);

        for (; v1 < v3; v1++) {
            int v4 = v2[v1];
            int v5 = v4 << 10 >> 22;
            int v6 = v4 << 20 >> 22;
            SpriteFrame v7 = spriteFrames[v4 >>> 22];

            v7.offsetX += v5;
            v7.offsetY += v6;
            v7.draw(g, xPos, yPos, (v4 & 3) ^ transformFlags);
            v7.offsetX -= v5;
            v7.offsetY -= v6;
        }
    }

    // $SF: renamed from: a
    public int getAnimationHitboxes(short[] boxes, int animationId, int transformFlags) {
        return this.getAnimationFrameCount(animationId) <= 0
                ? 0
                : this.collectFrameHitboxes(boxes, this.getCurrentDrawFrameIndex(animationId), transformFlags, false,
                        0);
    }

    // $SF: renamed from: a
    public int getAnimationHitboxesByType(short[] boxes, int animationId, int transformFlags, int boxType) {
        return this.getAnimationFrameCount(animationId) <= 0
                ? 0
                : this.collectFrameHitboxes(
                        boxes,
                        this.getCurrentDrawFrameIndex(animationId),
                        transformFlags,
                        true,
                        boxType);
    }

    // $SF: renamed from: b
    public int getFrameHitboxes(short[] boxes, int resourceId, int frameIndex, int transformFlags) {
        this.currentResourceSlot = this.findResourceSlot(resourceId);
        return this.collectFrameHitboxes(boxes, frameIndex, transformFlags, false, 0);
    }

    // $SF: renamed from: a
    private int collectFrameHitboxes(
            short[] boxes,
            int frameIndex,
            int transformFlags,
            boolean filterByType,
            int boxType) {
        char v0 = this.animationFrameOffsets[this.currentResourceSlot][frameIndex];
        int v1 = v0 + ((this.animationFrameData[this.currentResourceSlot][frameIndex] >> 8) & 0xff);
        int v2 = v0;
        int v3 = 0;
        int v4 = 0;

        while (v2 < v1 && v4 + 4 < boxes.length) {
            int v5 = this.frameSequenceData[this.currentResourceSlot][v2];
            int v6 = v5 >> 21;
            int v7 = v5 << 11 >> 21;
            int v8 = v5 & 0x3ff;
            int v9 = v2 + 1;
            char v10 = this.frameSequenceOffsets[this.currentResourceSlot][v2];
            int v11 = v10 >> 6;
            int v12 = v10 & 0x3f;

            if (filterByType && v12 != boxType) {
                v2 = v9;
                continue;
            }

            v3++;

            int v13;
            int v14;

            if ((transformFlags & 4) != 0) {
                boxes[v4] = (short) this.getAnchorX(v6, v7, v8, v11, transformFlags);
                boxes[v4 + 1] = (short) this.getAnchorY(v6, v7, v8, v11, transformFlags);
                v13 = v4 + 2;
                v14 = v11;
            } else {
                if ((transformFlags & 2) != 0) {
                    v6 = -(v6 + v8);
                }
                if ((transformFlags & 1) != 0) {
                    v7 = -(v7 + v11);
                }
                boxes[v4] = (short) v6;
                boxes[v4 + 1] = (short) v7;
                v13 = v4 + 2;
                v14 = v8;
                v8 = v11;
            }

            boxes[v13] = (short) v14;
            boxes[v13 + 1] = (short) v8;
            boxes[v13 + 2] = (short) v12;
            v2 = v9;
            v4 = v13 + 3;
        }

        return v3;
    }

    // $SF: renamed from: bp
    private int getCurrentDrawFrameIndex(int animationId) {
        int v0 = animationId * 8;
        this.currentResourceSlot = this.animationStates[v0];

        short v1 = this.animationStates[v0 + 1];
        int v2 = (this.frameOffsets[this.currentResourceSlot][v1] >>> 16) + this.animationStates[v0 + 7];

        return this.frameDataValues[this.currentResourceSlot][v2] >>> 22;
    }

    // $SF: renamed from: bq
    public int getAnimationFrameCount(int animationId) {
        int v0 = animationId * 8;
        short v1 = this.animationStates[v0];
        short v2 = this.animationStates[v0 + 1];

        return this.frameOffsets[v1][v2] & 0x3ff;
    }

    // $SF: renamed from: br
    public int getAnimationIndex(int animationId) {
        return this.animationStates[animationId * 8 + 1];
    }

    // $SF: renamed from: bs
    public int getAnchoredX(int anchor) {
        return this.getAnchorX(this.animationDeltaX, this.animationDeltaY, 0, 0, anchor);
    }

    // $SF: renamed from: bt
    public int getAnchoredY(int anchor) {
        return this.getAnchorY(this.animationDeltaX, this.animationDeltaY, 0, 0, anchor);
    }

    // $SF: renamed from: d
    private int getAnchorX(int x, int y, int width, int height, int anchor) {
        return (anchor & 4) != 0 ? (anchor & 1) == 0 ? y : -(y + height) : (anchor & 2) == 0 ? x : -(x + width);
    }

    // $SF: renamed from: e
    private int getAnchorY(int x, int y, int width, int height, int anchor) {
        return (anchor & 4) != 0 ? (anchor & 2) == 0 ? x : -(x + width) : (anchor & 1) == 0 ? y : -(y + height);
    }

    // $SF: renamed from: cw
    public void updateKeyStates() {
        synchronized (this.keyLock) {
            this.beforeKeyStateUpdate();
            byte[] v0 = this.keyStateBuffer;
            this.keyStateBuffer = this.keyFlags;
            this.keyFlags = v0;

            for (int i = 0; i < 64; i++) {
                this.keyFlags[i] = (byte) (this.keyStateBuffer[i] & 0x40);
                if ((this.keyStateBuffer[i] & 0x3f) != 0) {
                    this.keyStateBuffer[i] |= 0x40;
                }
            }

            this.anyKeyPressed = this.keyPressPending;
            this.keyPressPending = false;
            this.unusedKeyMaskA = 1;
            this.pressedKeyMask = 1;
            this.unusedKeyMaskB = 1;
            this.afterKeyStateUpdate();
        }
    }

    // $SF: renamed from: cx
    public void clearKeyStates() {
        synchronized (this.keyLock) {
            for (int i = 1; i < 64; i++) {
                if ((this.keyStateBuffer[i] & 0x40) != 0) {
                    this.keyFlags[i] = -128;
                } else {
                    this.keyFlags[i] = 0;
                }
                this.keyStateBuffer[i] = 0;
            }

            this.keyPressPending = false;
            this.anyKeyPressed = false;
            this.unusedKeyMaskA = 1;
            this.pressedKeyMask = 1;
            this.unusedKeyMaskB = 1;
        }
    }

    // $SF: renamed from: k
    public boolean isActionDown(byte action) {
        return this.isKeyFlagSet(action, (byte) 64);
    }

    // $SF: renamed from: bu
    private int validateKeyIndex(int keyIndex) {
        if (keyIndex == 0 || keyIndex >= 64 || keyIndex < 0) {
            keyIndex = -1;
        }
        return keyIndex;
    }

    // $SF: renamed from: b
    private boolean isKeyFlagSet(byte keyIndex, byte flag) {
        return (this.getKeyState(keyIndex) & flag) != 0;
    }

    // $SF: renamed from: l
    private byte getKeyState(byte keyIndex) {
        int v0 = this.validateKeyIndex(keyIndex);
        return v0 < 0 ? 0 : this.keyStateBuffer[v0];
    }

    public void keyPressed(int keyCode) {
        this.updateKeyState(this.mapKeyCode(keyCode), true);
    }

    public void keyReleased(int keyCode) {
        this.updateKeyState(this.mapKeyCode(keyCode), false);
    }

    public void keyRepeated(int keyCode) {
    }

    // $SF: renamed from: e
    private void updateKeyState(int mappedKey, boolean pressed) {
        if (mappedKey == 0) {
            return;
        }

        synchronized (this.keyLock) {
            if (pressed) {
                boolean v0 = false;
                if (specialKeys != null) {
                    for (int i = specialKeys.length - 1; i >= 0; i--) {
                        if (mappedKey == specialKeys[i]) {
                            v0 = true;
                            break;
                        }
                    }
                }

                if (!v0) {
                    this.keyPressPending = true;
                }
            }

            for (int j = 1; j < 64; j++) {
                if (keyMappings[j] == mappedKey && (!pressed || (this.keyFlags[j] & 0x40) == 0)) {
                    this.setKeyState(j, pressed);
                }
            }
        }
    }

    // $SF: renamed from: f
    private void setKeyState(int keyIndex, boolean pressed) {
        byte v0 = (byte) (this.keyFlags[keyIndex] & 0x3f);
        if (pressed) {
            if (v0 < 63) {
                v0++;
            }
            this.keyFlags[keyIndex] = (byte) (0x40 | v0);
            this.keyPressPending = true;
        } else if ((this.keyFlags[keyIndex] & 0x40) != 0) {
            this.keyFlags[keyIndex] = (byte) (0xffffff80 | v0);
        }
    }

    // $SF: renamed from: bv
    private int mapKeyCode(int keyCode) {
        return keyCode;
    }

    // $SF: renamed from: cy
    private void beforeKeyStateUpdate() {
    }

    // $SF: renamed from: cz
    private void afterKeyStateUpdate() {
    }

    // $SF: renamed from: cA
    public int getPressedKeyMask() {
        if (this.pressedKeyMask == 1) {
            this.pressedKeyMask = this.getKeyStateMask((byte) 64);
        }
        return this.pressedKeyMask;
    }

    // $SF: renamed from: m
    private int getKeyStateMask(byte flag) {
        int v0 = 0;
        for (int i = 1; i < 32; i++) {
            if ((this.keyStateBuffer[i] & flag) != 0) {
                v0 |= (1 << i);
            }
        }

        return v0;
    }

    // $SF: renamed from: cB
    private void onStartupComplete() {
    }

    // $SF: renamed from: cC
    private void onThreadStart() {
    }

    // $SF: renamed from: cD
    private void onScreenSizeChanged() {
    }

    public void pointerPressed(int x, int y) {
        this.handlePointerPressed(x, y, 0, 0L);
        super.pointerPressed(x, y);
    }

    public void pointerReleased(int x, int y) {
        this.handlePointerReleased(x, y, 0, 0L);
        super.pointerReleased(x, y);
    }

    public void pointerDragged(int x, int y) {
        this.handlePointerDragged(x, y, 0, 0L);
        super.pointerDragged(x, y);
    }

    // $SF: renamed from: a
    public final void handlePointerPressed(int x, int y, int flags, long timestamp) {
    }

    // $SF: renamed from: b
    public final void handlePointerReleased(int x, int y, int flags, long timestamp) {
    }

    // $SF: renamed from: c
    public final void handlePointerDragged(int x, int y, int flags, long timestamp) {
    }

    // $SF: renamed from: bw
    public void setTargetFrameTime(int milliseconds) {
        this.targetFrameTime = milliseconds;
    }

    // $SF: renamed from: cE
    public int getFrameTime() {
        return this.frameTime;
    }

    // $SF: renamed from: cF
    private void onConstructed() {
    }

    // $SF: renamed from: cG
    private void onBeforeTick() {
    }

    // $SF: renamed from: cH
    private void onApplicationStart() {
    }

    public final void paint(Graphics g) {
        if (!this.isShown() || g == null) {
            this.repaintPending = true;
            return;
        }

        if (!this.paintPending) {
            return;
        }
        this.getOriginalScreenWidth();
        this.getOriginalScreenHeight();

        if (originalScreenWidth != this.screenWidth || originalScreenHeight != this.screenHeight) {
            if (this.fillScreenMargins) {
                int v0 = (originalScreenHeight - this.screenHeight + 1) >>> 1;
                g.setColor(0xFF000000);

                if (v0 > 0) {
                    if (this.topMargin > 0) {
                        g.fillRect(0, 0, originalScreenWidth, this.topMargin);
                    }
                    g.fillRect(0, originalScreenHeight - v0, originalScreenWidth, v0);
                }

                int v1 = (originalScreenWidth - this.screenWidth + 1) >>> 1;
                if (v1 > 0) {
                    if (this.leftMargin > 0) {
                        g.fillRect(0, this.topMargin, this.leftMargin, this.screenHeight);
                    }
                    g.fillRect(originalScreenWidth - v1, this.topMargin, v1, this.screenHeight);
                }
            }

            g.translate(this.leftMargin, this.topMargin);
        }

        this.setFullScreenClip(g);
        this.draw(g);
        this.paintPending = false;
    }

    // $SF: renamed from: A
    public void setScreenSize(int width, int height) {
        this.repaintPending = true;
        this.requestedScreenWidth = width;
        this.requestedScreenHeight = height;

        int v0 = originalScreenWidth;
        int v1 = originalScreenHeight;

        if (width <= 0) {
            width = v0;
        }
        if (height <= 0) {
            height = v1;
        }
        this.screenWidth = width;
        this.screenHeight = height;
        this.leftMargin = v0 - width;
        this.topMargin = v1 - height;
        if (this.leftMargin < 0) {
            this.leftMargin++;
        }
        if (this.topMargin < 0) {
            this.topMargin++;
        }
        this.leftMargin >>= 1;
        this.topMargin >>= 1;
        this.onScreenSizeChanged();
    }

    // $SF: renamed from: l
    public void setFullScreenClip(Graphics g) {
        g.setClip(0, 0, this.screenWidth, this.screenHeight);
    }

    // $SF: renamed from: cI
    public int getOriginalScreenWidth() {
        return originalScreenWidth;
    }

    // $SF: renamed from: cJ
    public int getOriginalScreenHeight() {
        return originalScreenHeight;
    }

    // $SF: renamed from: cK
    public int getScreenHeight() {
        return this.screenHeight;
    }

    // $SF: renamed from: cL
    public void requestRepaint() {
        this.repaintPending = true;
    }

    // $SF: renamed from: c
    public void handleSystemEvent(int eventType) {
        if (eventType == 3) {
            if (lifecycleState == 4) {
                return;
            }
            lifecycleState = 4;
            appThread = null;
            this.midlet.notifyDestroyed();
        }

        if (eventType == 0 || eventType == 1 || eventType == 2) {
            this.repaintPending = true;
            this.isPaused = true;
            this.clearKeyStates();
        }
    }

    public final void hideNotify() {
        this.onSystemEvent(1);
    }

    public final void showNotify() {
        this.onSystemEvent(2);
        if (lifecycleState < 2) {
            lifecycleState = 2;
        }
    }

    // $SF: renamed from: b
    public void onSystemEvent(int eventType) {
        if (lifecycleState == 4) {
            return;
        }

        if (eventType == 3) {
            this.handleSystemEvent(eventType);
            return;
        }

        if (eventType == 1 || eventType == 2) {
            if (lifecycleState != 3) {
                return;
            }

            if (appThread == null) {
                this.pendingSystemEvent = eventType;
                this.systemEventTimestamp = System.currentTimeMillis();
            } else {
                synchronized (appThread) {
                    this.pendingSystemEvent = eventType;
                    this.systemEventTimestamp = System.currentTimeMillis();
                }
            }
        } else {
            this.handleSystemEvent(eventType);
        }
    }

    // $SF: renamed from: cM
    private void processPendingSystemEvents() {
        while (this.pendingSystemEvent != -1) {
            if (this.lastLifecycleEvent != 1) {
                this.handleSystemEvent(1);
                this.lastLifecycleEvent = 1;
            }

            synchronized (appThread) {
                if (this.pendingSystemEvent == 1) {
                    this.pendingSystemEvent = -1;
                }
            }

            while (this.pendingSystemEvent == 2 && !this.isShown()) {
                AppCanvas.sleep(50);
            }

            while (this.pendingSystemEvent == 2 && this.isShown()) {
                if ((int) (System.currentTimeMillis() - this.systemEventTimestamp) < 750) {
                    AppCanvas.sleep(250);
                } else {
                    synchronized (appThread) {
                        if (this.pendingSystemEvent != 2) {
                            continue;
                        }
                        this.pendingSystemEvent = -1;
                    }

                    this.handleSystemEvent(2);
                    this.lastLifecycleEvent = 2;
                    this.handleSystemEvent(5);
                }
            }
        }
    }

    public boolean platformRequest(String url) {
        return this.handlePlatformRequest(url);
    }

    // $SF: renamed from: q
    public boolean handlePlatformRequest(String url) {
        boolean v0 = true;
        try {
            if (this.getMIDlet().platformRequest(url)) {
                this.onSystemEvent(3);
            }
        } catch (Throwable e) {
            v0 = false;
        }

        return v0;
    }

    // $SF: renamed from: cN
    private final void onLoopStart() {
    }

    // $SF: renamed from: cO
    private final void onFrameStart() {
    }

    public void sizeChanged(int width, int height) {
        this.requestRepaint();
    }

    // $SF: renamed from: d
    public void handlePendingEvent(int eventType, byte[] eventData) {
    }

    // $SF: renamed from: cP
    private boolean updateOriginalScreenSize() {
        boolean v0;
        if (this.getWidth() == 360 && this.getHeight() == 640) {
            v0 = originalScreenWidth != 360 || originalScreenHeight != 640;

            if (v0) {
                originalScreenWidth = 360;
                originalScreenHeight = 640;
            }
        } else {
            v0 = originalScreenWidth != 640 || originalScreenHeight != 360;

            if (v0) {
                originalScreenWidth = 640;
                originalScreenHeight = 360;
            }
        }

        if (v0) {
            this.setScreenSize(this.requestedScreenWidth, this.requestedScreenHeight);
        }
        return v0;
    }

    public final void run() {
        lifecycleState = 1;
        while (lifecycleState == 1) {
            AppCanvas.sleep(50);
        }
        this.onThreadStart();
        this.onApplicationStart();
        this.onStartupComplete();
        lifecycleState = 3;
        this.handleSystemEvent(0);

        while (lifecycleState != 4) {
            if ((this.getWidth() != originalScreenWidth || this.getHeight() != originalScreenHeight)
                    && this.updateOriginalScreenSize()) {
                this.handleSystemEvent(4);
            }
            this.onLoopStart();
            this.processPendingSystemEvents();

            if (this.isShown()) {
                long v0 = System.currentTimeMillis();
                if (this.isPaused) {
                    this.isPaused = false;
                    this.frameTime = this.targetFrameTime;
                } else {
                    int v1 = (int) (v0 - this.lastFrameTime);
                    if (v1 > this.maxFrameTime || v1 < 0) {
                        v1 = this.maxFrameTime;
                    }
                    this.frameTime = v1;
                    int v2 = this.targetFrameTime - this.frameTime;
                    if (v2 > 0) {
                        this.frameTime = this.targetFrameTime;
                        this.pendingSleepTime += v2;
                        AppCanvas.sleep(this.pendingSleepTime);
                    } else {
                        this.pendingSleepTime = 0;
                    }
                }

                this.lastFrameTime = v0;
                this.onFrameStart();
                this.onBeforeTick();
                this.dispatchPendingEvent();
                this.tick();
                if (lifecycleState == 4 || lifecycleState == 4) {
                    return;
                }

                if (this.isShown()) {
                    this.fillScreenMargins = this.repaintPending;
                    this.repaintPending = false;
                    this.paintPending = true;
                    long v3 = System.currentTimeMillis();
                    do {
                        this.repaint();
                        this.serviceRepaints();

                        if (this.paintPending) {
                            if ((int) (System.currentTimeMillis() - v3) > 250 || !this.isShown()) {
                                this.repaintPending = true;
                                break;
                            }

                            Thread.yield();
                            if (!this.paintPending) {
                                break;
                            }
                            AppCanvas.sleep(20);
                        }
                    } while (this.paintPending);

                    this.paintPending = false;
                }
            } else {
                AppCanvas.sleep(100);
                this.isPaused = true;
            }

            Thread.yield();
        }

        if (lifecycleState == 4) {
            instance = null;
        }
    }

    public AppCanvas(MIDlet midlet) {
        this.keyLock = new Object();
        this.keyStateBuffer = new byte[64];
        this.keyFlags = new byte[64];
        this.unusedKeyMaskA = 1;
        this.pressedKeyMask = 1;
        this.unusedKeyMaskB = 1;
        this.unusedLock = new Object();
        this.frameTime = 10;
        this.targetFrameTime = 10;
        this.maxFrameTime = 100;
        this.requestedScreenWidth = -1;
        this.requestedScreenHeight = -1;
        this.pendingSystemEvent = -1;
        this.lastLifecycleEvent = 2;
        this.startTime = System.currentTimeMillis();
        instance = this;
        this.midlet = midlet;
        lifecycleState = 0;
        appThread = new Thread(this);
        appThread.start();
        while (lifecycleState == 0) {
            AppCanvas.sleep(50);
        }
        this.onConstructed();
        originalScreenWidth = 0;
        this.updateOriginalScreenSize();
    }
}
