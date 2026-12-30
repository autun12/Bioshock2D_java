package bioshock.game;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import javax.microedition.lcdui.Image;

// $SF: renamed from: m
public class ResourceLoader {
    // $SF: renamed from: lc
    private static ResourceLoader instance;
    // $SF: renamed from: le
    public static int[] entrySizes;
    // $SF: renamed from: lf
    public static byte[] archiveData;
    // $SF: renamed from: lg
    public static byte[] entryFlags;
    // $SF: renamed from: lh
    public static boolean[] fieldFlags;
    // $SF: renamed from: li
    public static byte[] fieldWidths;
    // $SF: renamed from: lj
    public static short[] frameValues;
    // $SF: renamed from: lk
    private static int chunkOffset;
    // $SF: renamed from: ld
    public static int currentArchive = -1;
    // $SF: renamed from: ll
    private static StringBuffer pathBuffer = new StringBuffer(8);

    // $SF: renamed from: bw
    private static ResourceLoader getInstance() {
        if (instance == null) {
            instance = new ResourceLoader();
        }
        return instance;
    }

    private ResourceLoader() {
    }

    // $SF: renamed from: aa
    public static SpriteFrame[] loadFrames(int resourceId) {
        return ResourceLoader.loadFrames(resourceId, null);
    }

    // $SF: renamed from: a
    public static SpriteFrame[] loadFrames(int resourceId, byte[] patch) {
        SpriteFrame[] v0;
        try {
            DataInputStream v1 = ResourceLoader.openStream(resourceId);
            char v2 = v1.readChar();

            v1.readByte();

            byte[] v3 = new byte[v1.readShort() - 4];
            char v4 = v1.readChar();
            char v5 = v1.readChar();

            v1.readFully(v3);

            if (fieldFlags == null) {
                fieldFlags = new boolean[17];
                fieldWidths = new byte[10];
                frameValues = new short[10];
            }

            fieldFlags[16] = (v5 & 0x8000) != 0;
            int v6 = v5 & 0xfff;
            for (int i = 0; i < 16; i++) {
                fieldFlags[i] = ((v4 >> i) & 1) == 0;
            }

            int v7 = 0;
            int v8 = 5;

            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < (j == 0 ? 2 : 4); k++) {
                    byte[] v9 = fieldWidths;
                    int v10 = v7 + 1;
                    byte v11;

                    if (fieldFlags[j]) {
                        if (fieldFlags[v8++]) {
                            v11 = 2;
                        } else {
                            v11 = 1;
                        }
                    } else {
                        v11 = 0;
                    }

                    v9[v7] = v11;
                    v7 = v10;
                }
            }

            v0 = new SpriteFrame[v6];
            for (int index = 0; index < v6; index++) {
                v0[index] = new SpriteFrame();
            }
            SpriteFrame.applyFrames(v0, v2, patch);

            for (int index2 = 0; index2 < v6; index2++) {
                int v12 = 0;
                for (int index3 = 0; index3 < frameValues.length; index3++) {
                    byte v13 = 0;
                    int v14 = fieldWidths[index3] - 1;
                    int v15;

                    if (v14 < 0) {
                        v15 = v13;
                    } else {
                        v12 += index2 << v14;

                        if (v14 == 0) {
                            byte v16 = v3[v12];
                            v15 = index3 <= 1 || index3 == 6 || index3 == 7 ? (int) v16 : v16 & 0xff;
                        } else {
                            v15 = ((v3[v12] & 0xff) << 8) | (v3[v12 + 1] & 0xff);
                        }

                        v12 += (v6 - index2) << v14;
                    }

                    frameValues[index3] = (short) v15;
                }

                v0[index2].setMetrics(frameValues);
            }
        } catch (Exception e) {
            v0 = null;
        }

        return v0;
    }

    // $SF: renamed from: a
    public static Image createImage(byte[] data, int offset, int length) {
        try {
            return Image.createImage(data, offset, length);
        } catch (Exception e) {
            return null;
        }
    }

    public static Image getImage(int resourceId) {
        return ResourceLoader.loadImage(resourceId, null);
    }

    // $SF: renamed from: b
    public static Image loadImage(int resourceId, byte[] patch) {
        ResourceLoader.selectArchive(resourceId);

        int v0 = resourceId & 0x3ff;
        int v1 = ResourceLoader.getEntryOffset(v0);

        ResourceLoader.applyPatch(archiveData, v1, patch);
        Image v2 = ResourceLoader.createImage(archiveData, v1, entrySizes[v0]);
        ResourceLoader.applyPatch(archiveData, v1, patch);
        return v2;
    }

    // $SF: renamed from: a
    private static void applyPatch(byte[] data, int offset, byte[] patch) {
        if (patch == null) {
            return;
        }
        DataInputStream v0 = ResourceLoader.openStream(data, offset, data.length - offset);
        try {
            if (ResourceLoader.findPaletteChunk(v0) != -1) {
                int v1 = offset + chunkOffset;
                for (int i = 0; i < patch.length; i++) {
                    byte v2 = data[v1];
                    data[v1] = patch[i];
                    patch[i] = v2;
                    v1++;
                }
            }
        } catch (Exception e) {
        }
    }

    // $SF: renamed from: a
    private static int findPaletteChunk(DataInputStream in) throws IOException {
        in.skip(8L);
        chunkOffset = 8;

        int v0 = -1;
        int v1;

        while (true) {
            v1 = in.readInt();
            int v2 = in.readInt();
            chunkOffset += 8;
            if (1347179589 == v2) {
                break;
            }
            if (1229278788 == v2) {
                return v0;
            }
            in.skip(v1 + 4);
            chunkOffset += v1 + 4;
        }

        return v1;
    }

    // $SF: renamed from: ab
    public static DataInputStream openStream(int resourceId) {
        ResourceLoader.selectArchive(resourceId);
        int v0 = resourceId & 0x3ff;
        return ResourceLoader.openStream(archiveData, ResourceLoader.getEntryOffset(v0), entrySizes[v0]);
    }

    // $SF: renamed from: ac
    public static int getEntryOffset(int index) {
        int v0 = 0;
        while (--index >= 0) {
            v0 += entrySizes[index];
        }
        return v0;
    }

    // $SF: renamed from: t
    private static String archivePath(int archiveIndex, int part) {
        pathBuffer.setLength(0);
        pathBuffer.append('/');
        pathBuffer.append("RP");
        AppCanvas.appendInteger(pathBuffer, archiveIndex);

        if (part != -1) {
            pathBuffer.append("part");
            AppCanvas.appendInteger(pathBuffer, part);
        }

        pathBuffer.append(".rp");
        return pathBuffer.toString();
    }

    // $SF: renamed from: ad
    public static void selectArchive(int archiveId) {
        int v0 = archiveId >> 10;
        if (v0 == 0 || v0 == currentArchive) {
            return;
        }
        ResourceLoader.readArchive(null);

        if (v0 > 0) {
            try {
                String v1 = ResourceLoader.archivePath(v0, -1);
                InputStream v2 = $sf$resource(ResourceLoader.getInstance().getClass(), v1);
                DataInputStream v3 = new DataInputStream(v2);

                ResourceLoader.readArchive(v3);
                v3.close();
            } catch (Exception e) {
            }
        }

        currentArchive = v0;
    }

    // $SF: renamed from: b
    public static boolean readArchive(DataInputStream in) {
        entrySizes = null;
        entryFlags = null;
        archiveData = null;

        if (in == null) {
            currentArchive = -1;
            return false;
        }

        currentArchive = 0;
        boolean v0;
        try {
            int v1 = (1 + (in.read() & 1)) << 1;
            char v2 = in.readChar();
            byte[] v3 = new byte[v1 * v2];

            in.readFully(v3);
            entrySizes = new int[v2];
            int v4 = 0;
            for (int i = 0; i < v2; i++) {
                for (int j = v1 - 1; j >= 0; j--) {
                    entrySizes[i] |= ((0xff & v3[v4]) << (j << 3));
                    v4++;
                }

                int v5 = entrySizes[i];
            }

            entryFlags = new byte[v2];
            in.readFully(entryFlags);
            archiveData = new byte[in.readInt()];
            in.readFully(archiveData);
            v0 = true;
        } catch (Exception e) {
            v0 = false;
        }

        return v0;
    }

    // $SF: renamed from: b
    public static DataInputStream openStream(byte[] data, int offset, int length) {
        return new DataInputStream(new ByteArrayInputStream(data, offset, length));
    }

    private static java.io.InputStream $sf$resource(java.lang.Class owner, java.lang.String path) {
        if (path == null || path.startsWith("/")) return owner.getResourceAsStream(path);
        java.lang.String name = owner.getName();
        int array = 0;
        while (name.charAt(array) == '[') array++;
        if (array != 0 && name.charAt(array) == 'L') name = name.substring(array + 1, name.length() - 1);
        int separator = name.lastIndexOf('.');
        java.lang.String packageName = separator < 0 ? "" : name.substring(0, separator);
        if (packageName.equals("bioshock.game")) return owner.getResourceAsStream("/" + path);
        return owner.getResourceAsStream(path);
    }
}
