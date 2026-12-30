package bioshock.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Parser for the game's .rp resource archives and a dumper for level entities.
 *
 * The archive layout follows ResourceLoader.readArchive/openStream.
 * The level bitstream and entity creation follow AppCanvas.loadLevel and
 * GameCanvas.placeObject.
 *
 * Usage:
 *   RpEntityDump <file.rp> <entry> [--out entities.json]
 *   RpEntityDump --level <1-4> [--resources src/main/resources] [--out entities.json]
 *   RpEntityDump --resource <id> [--resources src/main/resources] [--out entities.json]
 *   RpEntityDump <file.rp> <entry> --extract-image [--out image.png]
 *   RpEntityDump --resource <id> --extract-image [--out image.png]
 *   RpEntityDump --level <1-4> --extract-image [--out image.png]
 *   RpEntityDump <file.rp> <entry> --extract-frames [--out frames.json]
 *   RpEntityDump --resource <id> --extract-frames [--resources src/main/resources] [--out frames.json]
 *   RpEntityDump <file.rp> <entry> --extract-strings [--out strings.json]
 *   RpEntityDump --resource <id> --extract-strings [--resources src/main/resources] [--out strings.json]
 *   RpEntityDump <file.rp> <entry> --extract-animations [--out animations.json]
 *   RpEntityDump --resource <id> --extract-animations [--resources src/main/resources] [--out animations.json]
 *   RpEntityDump <file.rp> --list
 *   RpEntityDump <file.rp> <entry> --view
 *   RpEntityDump --resource <id> --view [--resources src/main/resources]
 */
public final class RpEntityDump {
    private static final int ENTITY_LENGTH = 39;

    // EntitySlot constants
    private static final int SLOT_TYPE = 0;
    private static final int SLOT_FRAME = 1;
    private static final int SLOT_X = 2;
    private static final int SLOT_Y = 3;
    private static final int SLOT_STATE = 4;
    private static final int SLOT_ANGLE = 6;
    private static final int SLOT_MODE = 11;
    private static final int SLOT_BOX_LEFT = 12;
    private static final int SLOT_BOX_TOP = 13;
    private static final int SLOT_BOX_RIGHT = 14;
    private static final int SLOT_BOX_BOTTOM = 15;
    private static final int SLOT_DIRECTION = 16;
    private static final int SLOT_KIND = 17;
    private static final int SLOT_TARGET_X = 21;
    private static final int SLOT_TARGET_Y = 22;
    private static final int SLOT_SCREEN_X = 24;
    private static final int SLOT_SCREEN_Y = 25;
    private static final int SLOT_FLAG = 33;

    // Level resources: {archive number, entry index}
    private static final int[][] LEVEL_RESOURCES = {
        {8, 1},
        {17, 1},
        {23, 1},
        {29, 4}
    };

    private static final byte[] PNG_SIGNATURE = {
        (byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a
    };

    private RpEntityDump() {
    }

    public static void main(String[] args) {
        try {
            run(args);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(String[] args) throws IOException {
        Integer level = null;
        Integer resourceId = null;
        String resourcesDir = "src/main/resources";
        Path out = null;
        boolean extractImage = false;
        boolean extractFrames = false;
        boolean extractStrings = false;
        boolean extractAnimations = false;
        boolean listEntries = false;
        boolean viewEntry = false;
        List<String> positional = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("--help".equals(arg) || "-h".equals(arg)) {
                printUsage();
                return;
            } else if ("--out".equals(arg)) {
                out = Paths.get(requireValue(args, ++i, arg));
            } else if ("--resources".equals(arg)) {
                resourcesDir = requireValue(args, ++i, arg);
            } else if ("--level".equals(arg)) {
                level = Integer.parseInt(requireValue(args, ++i, arg));
            } else if ("--resource".equals(arg)) {
                resourceId = Integer.parseInt(requireValue(args, ++i, arg));
            } else if ("--extract-image".equals(arg)) {
                extractImage = true;
            } else if ("--extract-frames".equals(arg)) {
                extractFrames = true;
            } else if ("--extract-strings".equals(arg)) {
                extractStrings = true;
            } else if ("--extract-animations".equals(arg)) {
                extractAnimations = true;
            } else if ("--list".equals(arg)) {
                listEntries = true;
            } else if ("--view".equals(arg)) {
                viewEntry = true;
            } else if (arg.startsWith("--")) {
                throw new IllegalArgumentException("Unknown option: " + arg);
            } else {
                positional.add(arg);
            }
        }

        int modeCount = (listEntries ? 1 : 0) + (viewEntry ? 1 : 0)
                + (extractImage ? 1 : 0) + (extractFrames ? 1 : 0)
                + (extractStrings ? 1 : 0) + (extractAnimations ? 1 : 0);
        if (modeCount > 1) {
            throw new IllegalArgumentException(
                    "Use only one of --list, --view, --extract-image, --extract-frames, --extract-strings or --extract-animations");
        }

        if (listEntries) {
            if (level != null || resourceId != null) {
                throw new IllegalArgumentException("Do not give --level or --resource with --list");
            }
            if (positional.size() != 1) {
                throw new IllegalArgumentException("Give one .rp file with --list");
            }
            Path listFile = Paths.get(positional.get(0));
            if (!Files.isRegularFile(listFile)) {
                throw new IOException("RP file not found: " + listFile);
            }
            printArchiveList(listFile, RpArchive.read(listFile));
            return;
        }

        Path rpFile;
        int entryIndex;

        if (level != null) {
            if (level < 1 || level > 4) {
                throw new IllegalArgumentException("Level must be 1, 2, 3 or 4");
            }
            if (!positional.isEmpty()) {
                throw new IllegalArgumentException("Do not give a file when you use --level");
            }
            int[] spec = LEVEL_RESOURCES[level - 1];
            rpFile = Paths.get(resourcesDir, "RP" + spec[0] + ".rp");
            entryIndex = spec[1];
        } else if (resourceId != null) {
            if (!positional.isEmpty()) {
                throw new IllegalArgumentException("Do not give a file when you use --resource");
            }
            int archive = resourceId >>> 10;
            if (archive <= 0) {
                throw new IllegalArgumentException("Resource id must have a non-zero archive number");
            }
            rpFile = Paths.get(resourcesDir, "RP" + archive + ".rp");
            entryIndex = resourceId & 0x3ff;
            for (int i = 0; i < LEVEL_RESOURCES.length; i++) {
                if (LEVEL_RESOURCES[i][0] == archive && LEVEL_RESOURCES[i][1] == entryIndex) {
                    level = i + 1;
                    break;
                }
            }
        } else {
            if (positional.size() != 2) {
                printUsage();
                System.exit(1);
                return;
            }
            rpFile = Paths.get(positional.get(0));
            entryIndex = Integer.parseInt(positional.get(1));
        }

        if (!Files.isRegularFile(rpFile)) {
            throw new IOException("RP file not found: " + rpFile);
        }

        if (extractFrames && level != null) {
            throw new IllegalArgumentException("Do not give --level with --extract-frames; use --resource or a file and entry");
        }
        if (extractStrings && level != null) {
            throw new IllegalArgumentException("Do not give --level with --extract-strings; use --resource or a file and entry");
        }
        if (extractAnimations && level != null) {
            throw new IllegalArgumentException("Do not give --level with --extract-animations; use --resource or a file and entry");
        }

        RpArchive archive = RpArchive.read(rpFile);
        if (entryIndex < 0 || entryIndex >= archive.entries.size()) {
            throw new IllegalArgumentException(
                    "Entry " + entryIndex + " is out of range (archive has " + archive.entries.size() + " entries)");
        }

        if (viewEntry) {
            Integer viewId = resourceId;
            if (viewId == null && level != null) {
                int[] spec = LEVEL_RESOURCES[level - 1];
                viewId = (spec[0] << 10) | spec[1];
            }
            if (viewId == null) {
                Integer archiveNum = archiveNumber(rpFile);
                if (archiveNum != null) {
                    viewId = (archiveNum << 10) | entryIndex;
                }
            }
            printEntryView(rpFile, viewId, entryIndex, archive);
            return;
        }

        if (extractStrings) {
            List<String> strings = parseStrings(archive.entries.get(entryIndex), entryIndex);
            String json = stringsToJson(rpFile.toString(), resourceId, entryIndex, strings);
            if (out != null) {
                Path parent = out.toAbsolutePath().getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(out, json, StandardCharsets.UTF_8);
                System.out.println("Wrote " + strings.size() + " strings from " + rpFile
                        + " entry " + entryIndex + " to " + out);
            } else {
                System.out.print(json);
            }
            return;
        }

        if (extractFrames) {
            FramesData framesData = parseFrames(archive.entries.get(entryIndex), entryIndex);
            int imageResourceId = framesData.imageResourceId;
            Integer rpArchiveNumber = archiveNumber(rpFile);
            if (rpArchiveNumber != null && (imageResourceId >>> 10) == 0) {
                imageResourceId = (rpArchiveNumber << 10) | (imageResourceId & 0x3ff);
            }
            String json = framesToJson(rpFile.toString(), resourceId, entryIndex,
                    imageResourceId, framesData);
            if (out != null) {
                Path parent = out.toAbsolutePath().getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(out, json, StandardCharsets.UTF_8);
                System.out.println("Wrote " + framesData.frames.size() + " frames from " + rpFile
                        + " entry " + entryIndex + " to " + out);
            } else {
                System.out.print(json);
            }
            return;
        }

        if (extractAnimations) {
            AnimationData animationData = parseAnimationData(archive.entries.get(entryIndex), entryIndex);
            String json = animationsToJson(rpFile.toString(), resourceId, entryIndex, animationData);
            if (out != null) {
                Path parent = out.toAbsolutePath().getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(out, json, StandardCharsets.UTF_8);
                System.out.println("Wrote " + animationData.sequences.size() + " sequences, "
                        + animationData.drawFrames.size() + " draw frames and "
                        + animationData.animationFrames.size() + " animation frames from " + rpFile
                        + " entry " + entryIndex + " to " + out);
            } else {
                System.out.print(json);
            }
            return;
        }

        if (extractImage) {
            Path imageRpFile = rpFile;
            int imageEntryIndex = entryIndex;
            RpArchive imageArchive = archive;

            if (level != null) {
                LevelData levelData = parseLevel(archive.entries.get(entryIndex));
                int tileSetImageId = levelData.tileSetImageResourceId;
                if (tileSetImageId < 0) {
                    throw new IOException("Level entry " + entryIndex + " has no tile set image");
                }
                int imageArchiveNumber = tileSetImageId >>> 10;
                imageEntryIndex = tileSetImageId & 0x3ff;
                if (imageArchiveNumber == LEVEL_RESOURCES[level - 1][0]) {
                    imageRpFile = rpFile;
                    imageArchive = archive;
                } else {
                    imageRpFile = Paths.get(resourcesDir, "RP" + imageArchiveNumber + ".rp");
                    if (!Files.isRegularFile(imageRpFile)) {
                        throw new IOException("RP file not found: " + imageRpFile);
                    }
                    imageArchive = RpArchive.read(imageRpFile);
                }
            }

            if (imageEntryIndex < 0 || imageEntryIndex >= imageArchive.entries.size()) {
                throw new IllegalArgumentException("Image entry " + imageEntryIndex
                        + " is out of range (archive has " + imageArchive.entries.size() + " entries)");
            }

            byte[] imageData = imageArchive.entries.get(imageEntryIndex);
            validatePng(imageData, imageEntryIndex);

            if (out == null) {
                if (level != null) {
                    out = Paths.get("level" + level + "-tileset.png");
                } else if (resourceId != null) {
                    out = Paths.get("resource" + resourceId + ".png");
                } else {
                    out = Paths.get(defaultPngName(rpFile, entryIndex));
                }
            }

            Path parent = out.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(out, imageData);
            System.out.println("Wrote image from " + imageRpFile + " entry " + imageEntryIndex
                    + " to " + out);
            return;
        }

        LevelData levelData = parseLevel(archive.entries.get(entryIndex));
        Integer effectiveResourceId = resourceId;
        if (effectiveResourceId == null && level != null) {
            int[] spec = LEVEL_RESOURCES[level - 1];
            effectiveResourceId = (spec[0] << 10) | spec[1];
        }
        String json = toJson(rpFile.toString(), level, effectiveResourceId, entryIndex, levelData);

        if (out != null) {
            Path parent = out.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(out, json, StandardCharsets.UTF_8);
            System.out.println("Wrote " + levelData.entities.size() + " entities from " + rpFile
                    + " entry " + entryIndex + " to " + out);
        } else {
            System.out.print(json);
        }
    }

    private static String defaultPngName(Path rpFile, int entryIndex) {
        String name = rpFile.getFileName().toString();
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            name = name.substring(0, dot);
        }
        return name + "-entry" + entryIndex + ".png";
    }

    private static void validatePng(byte[] data, int entryIndex) throws IOException {
        boolean isPng = data.length >= PNG_SIGNATURE.length;
        if (isPng) {
            for (int i = 0; i < PNG_SIGNATURE.length; i++) {
                if (data[i] != PNG_SIGNATURE[i]) {
                    isPng = false;
                    break;
                }
            }
        }
        if (!isPng) {
            throw new IOException("Entry " + entryIndex + " is not a PNG image");
        }
    }

    private static String requireValue(String[] args, int index, String option) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Option " + option + " needs a value");
        }
        return args[index];
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  RpEntityDump <file.rp> <entry> [--out entities.json]");
        System.out.println("  RpEntityDump --level <1-4> [--resources src/main/resources] [--out entities.json]");
        System.out.println("  RpEntityDump --resource <id> [--resources src/main/resources] [--out entities.json]");
        System.out.println("  RpEntityDump <file.rp> <entry> --extract-image [--out image.png]");
        System.out.println("  RpEntityDump --resource <id> --extract-image [--out image.png]");
        System.out.println("  RpEntityDump --level <1-4> --extract-image [--out image.png]");
        System.out.println("  RpEntityDump <file.rp> <entry> --extract-frames [--out frames.json]");
        System.out.println("  RpEntityDump --resource <id> --extract-frames [--resources src/main/resources] [--out frames.json]");
        System.out.println("  RpEntityDump <file.rp> <entry> --extract-strings [--out strings.json]");
        System.out.println("  RpEntityDump --resource <id> --extract-strings [--resources src/main/resources] [--out strings.json]");
        System.out.println("  RpEntityDump <file.rp> <entry> --extract-animations [--out animations.json]");
        System.out.println("  RpEntityDump --resource <id> --extract-animations [--resources src/main/resources] [--out animations.json]");
        System.out.println("  RpEntityDump <file.rp> --list");
        System.out.println("  RpEntityDump <file.rp> <entry> --view");
        System.out.println("  RpEntityDump --resource <id> --view [--resources src/main/resources]");
        System.out.println();
        System.out.println("Level resources: 1=RP8.rp[1], 2=RP17.rp[1], 3=RP23.rp[1], 4=RP29.rp[4]");
        System.out.println("With --level and --extract-image, the tile set image of the level is written.");
        System.out.println("With --extract-frames, a sprite frames resource is decoded to JSON like entities.");
        System.out.println("With --extract-strings, a string table resource is decoded to JSON like entities.");
        System.out.println("With --extract-animations, a sprite animation data resource is decoded to JSON.");
        System.out.println("With --list, the entries of one archive are listed with the detected type.");
        System.out.println("With --view, one entry is shown with the detected type and details.");
        System.out.println("Without --out, the JSON goes to standard output, and an image goes to a .png file.");
    }

    // ---------------------------------------------------------------------
    // RP archive
    // ---------------------------------------------------------------------

    static final class RpArchive {
        final int[] entrySizes;
        final byte[] entryFlags;
        final List<byte[]> entries;

        private RpArchive(int[] entrySizes, byte[] entryFlags, List<byte[]> entries) {
            this.entrySizes = entrySizes;
            this.entryFlags = entryFlags;
            this.entries = entries;
        }

        static RpArchive read(Path path) throws IOException {
            byte[] raw = Files.readAllBytes(path);
            if (raw.length < 6) {
                throw new IOException("File is too small to be an RP archive: " + path);
            }

            int first = raw[0] & 0xff;
            int sizeWidth = (1 + (first & 1)) << 1;
            int count = ((raw[1] & 0xff) << 8) | (raw[2] & 0xff);
            int pos = 3;

            long tableEnd = (long) pos + (long) sizeWidth * count + count + 4L;
            if (tableEnd > raw.length) {
                throw new IOException("RP header is cut off: " + path);
            }

            int[] sizes = new int[count];
            for (int i = 0; i < count; i++) {
                int size = 0;
                for (int j = 0; j < sizeWidth; j++) {
                    size = (size << 8) | (raw[pos++] & 0xff);
                }
                sizes[i] = size;
            }

            byte[] flags = Arrays.copyOfRange(raw, pos, pos + count);
            pos += count;

            int dataLength = ((raw[pos] & 0xff) << 24)
                    | ((raw[pos + 1] & 0xff) << 16)
                    | ((raw[pos + 2] & 0xff) << 8)
                    | (raw[pos + 3] & 0xff);
            pos += 4;

            if (dataLength < 0 || (long) pos + dataLength > raw.length) {
                throw new IOException("RP data length does not fit in the file: " + path);
            }

            List<byte[]> entries = new ArrayList<>(count);
            int offset = pos;
            int dataEnd = pos + dataLength;
            for (int i = 0; i < count; i++) {
                int size = sizes[i];
                if (size < 0 || offset + size > dataEnd) {
                    throw new IOException("RP entry " + i + " is outside the archive data");
                }
                entries.add(Arrays.copyOfRange(raw, offset, offset + size));
                offset += size;
            }

            return new RpArchive(sizes, flags, entries);
        }
    }

    // ---------------------------------------------------------------------
    // Archive listing and entry view
    // ---------------------------------------------------------------------

    static final class EntryInfo {
        final String type;
        final String detail;

        EntryInfo(String type, String detail) {
            this.type = type;
            this.detail = detail;
        }
    }

    private static void printArchiveList(Path rpFile, RpArchive archive) {
        Integer archiveNum = archiveNumber(rpFile);
        System.out.println(rpFile + ": " + archive.entries.size() + " entries");
        for (int i = 0; i < archive.entries.size(); i++) {
            byte[] data = archive.entries.get(i);
            EntryInfo info = inspectEntry(rpFile, i, data);
            StringBuilder line = new StringBuilder("  entry ").append(i);
            if (archiveNum != null) {
                line.append("  resource ").append((archiveNum << 10) | i);
            }
            line.append("  size ").append(data.length);
            line.append("  flags ").append(archive.entryFlags[i] & 0xff);
            line.append("  ").append(info.type);
            if (!info.detail.isEmpty()) {
                line.append(": ").append(info.detail);
            }
            System.out.println(line);
        }
    }

    private static void printEntryView(Path rpFile, Integer resourceId, int entryIndex, RpArchive archive) {
        byte[] data = archive.entries.get(entryIndex);
        EntryInfo info = inspectEntry(rpFile, entryIndex, data);
        System.out.println("Entry " + entryIndex + " of " + rpFile
                + (resourceId != null ? " (resource " + resourceId + ")" : ""));
        System.out.println("  type: " + info.type);
        System.out.println("  size: " + data.length + " bytes");
        System.out.println("  flags: " + (archive.entryFlags[entryIndex] & 0xff));
        if (!info.detail.isEmpty()) {
            System.out.println("  details: " + info.detail);
        }
        if ("Unknown".equals(info.type)) {
            System.out.println("  first bytes: " + hexPreview(data, 16));
        }
    }

    static EntryInfo inspectEntry(Path rpFile, int entryIndex, byte[] data) {
        Integer archiveNum = archiveNumber(rpFile);
        if (isPng(data)) {
            if (data.length >= 24 && data[12] == 'I' && data[13] == 'H'
                    && data[14] == 'D' && data[15] == 'R') {
                return new EntryInfo("PNG image", readInt32(data, 16) + " x " + readInt32(data, 20));
            }
            return new EntryInfo("PNG image", "");
        }
        if (isLevelResource(archiveNum, entryIndex)) {
            try {
                LevelData level = parseLevel(data);
                String detail = level.entities.size() + " entities";
                if (level.tileSetImageResourceId >= 0) {
                    detail += ", tile set image resource " + level.tileSetImageResourceId;
                }
                return new EntryInfo("Level map data", detail);
            } catch (IOException e) {
                // Fall through to the other checks.
            }
        }
        if (isFramesResource(data)) {
            try {
                FramesData frames = parseFrames(data, entryIndex);
                int imageResourceId = frames.imageResourceId;
                if (archiveNum != null && (imageResourceId >>> 10) == 0) {
                    imageResourceId = (archiveNum << 10) | (imageResourceId & 0x3ff);
                }
                return new EntryInfo("Sprite frames", frames.frames.size()
                        + " frames, image resource " + imageResourceId);
            } catch (IOException e) {
                // Fall through to the other checks.
            }
        }
        if (isStringTable(data)) {
            try {
                List<String> strings = parseStrings(data, entryIndex);
                return new EntryInfo("String table", strings.size() + " strings");
            } catch (IOException e) {
                // Fall through to the other checks.
            }
        }
        try {
            AnimationData animation = parseAnimationData(data, entryIndex, true);
            return new EntryInfo("Sprite animation data", animation.sequences.size() + " sequences, "
                    + animation.drawFrames.size() + " draw frames, "
                    + animation.animationFrames.size() + " animation frames");
        } catch (IOException e) {
            // Fall through to Unknown.
        }
        return new EntryInfo("Unknown", "");
    }

    private static int readInt32(byte[] data, int offset) {
        return ((data[offset] & 0xff) << 24)
                | ((data[offset + 1] & 0xff) << 16)
                | ((data[offset + 2] & 0xff) << 8)
                | (data[offset + 3] & 0xff);
    }

    private static boolean isPng(byte[] data) {
        if (data.length < PNG_SIGNATURE.length) {
            return false;
        }
        for (int i = 0; i < PNG_SIGNATURE.length; i++) {
            if (data[i] != PNG_SIGNATURE[i]) {
                return false;
            }
        }
        return true;
    }

    private static boolean isLevelResource(Integer archiveNum, int entryIndex) {
        if (archiveNum == null) {
            return false;
        }
        for (int[] spec : LEVEL_RESOURCES) {
            if (spec[0] == archiveNum && spec[1] == entryIndex) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFramesResource(byte[] data) {
        if (data.length < 9) {
            return false;
        }
        int payloadSize = ((data[3] & 0xff) << 8) | (data[4] & 0xff);
        int payloadLength = payloadSize - 4;
        if (payloadLength < 0 || 9 + payloadLength != data.length) {
            return false;
        }
        int flags = ((data[5] & 0xff) << 8) | (data[6] & 0xff);
        int v5 = ((data[7] & 0xff) << 8) | (data[8] & 0xff);
        int frameCount = v5 & 0xfff;
        if (frameCount == 0 && payloadLength != 0) {
            return false;
        }
        int widthTotal = 0;
        int flagIndex = 5;
        for (int group = 0; group < 3; group++) {
            int groupFields = group == 0 ? 2 : 4;
            for (int k = 0; k < groupFields; k++) {
                if (((flags >> group) & 1) == 0) {
                    widthTotal += ((flags >> flagIndex++) & 1) == 0 ? 2 : 1;
                }
            }
        }
        return widthTotal > 0 && frameCount * widthTotal == payloadLength;
    }

    private static boolean isStringTable(byte[] data) {
        if (data.length < 2) {
            return false;
        }
        int count = ((data[0] & 0xff) << 8) | (data[1] & 0xff);
        if (count > 0x7fff) {
            return false;
        }
        int offset = 2;
        for (int i = 0; i < count; i++) {
            if (offset + 2 > data.length) {
                return false;
            }
            int length = ((data[offset] & 0xff) << 8) | (data[offset + 1] & 0xff);
            offset += 2;
            if (length > 0x7fff || offset + length > data.length) {
                return false;
            }
            offset += length;
        }
        return offset == data.length;
    }

    private static String hexPreview(byte[] data, int max) {
        StringBuilder sb = new StringBuilder();
        int count = Math.min(data.length, max);
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(String.format("%02x", data[i] & 0xff));
        }
        if (data.length > max) {
            sb.append(" ...");
        }
        return sb.toString();
    }

    // ---------------------------------------------------------------------
    // Bit reader (same bit order as AppCanvas.readBits)
    // ---------------------------------------------------------------------

    static final class BitReader {
        private final byte[] data;
        private int bytePos;
        private int bitsRemaining;
        private int currentByte;

        BitReader(byte[] data) {
            this.data = data;
        }

        int bitPosition() {
            return bytePos * 8 - bitsRemaining;
        }

        int readBits(int bitCount) throws IOException {
            int value = 0;
            while (bitCount > 0) {
                if (bitsRemaining == 0) {
                    if (bytePos >= data.length) {
                        throw new IOException("Unexpected end of resource data at bit " + bitPosition()
                                + " (resource size " + data.length + " bytes)");
                    }
                    currentByte = data[bytePos++] & 0xff;
                    bitsRemaining = 8;
                }
                int take = Math.min(bitCount, bitsRemaining);
                int shift = bitsRemaining - take;
                value |= ((currentByte >> shift) & ((1 << take) - 1)) << (bitCount - take);
                bitsRemaining -= take;
                bitCount -= take;
            }
            return value;
        }
    }

    // ---------------------------------------------------------------------
    // Sprite frames parser
    // ---------------------------------------------------------------------

    static final class FramesData {
        final int imageResourceId;
        final List<short[]> frames;

        FramesData(int imageResourceId, List<short[]> frames) {
            this.imageResourceId = imageResourceId;
            this.frames = frames;
        }
    }

    /**
     * Mirrors ResourceLoader.loadFrames. It reads the image resource ID,
     * the field layout, and the metrics of each sprite frame.
     */
    static FramesData parseFrames(byte[] data, int entryIndex) throws IOException {
        if (data.length < 9) {
            throw new IOException("Entry " + entryIndex + " is too small to be a frames resource");
        }

        int imageResourceId = ((data[0] & 0xff) << 8) | (data[1] & 0xff);
        int payloadSize = ((data[3] & 0xff) << 8) | (data[4] & 0xff);
        int payloadLength = payloadSize - 4;
        if (payloadLength < 0 || 9L + payloadLength > data.length) {
            throw new IOException("Entry " + entryIndex + " frames payload does not fit in the entry");
        }

        int flags = ((data[5] & 0xff) << 8) | (data[6] & 0xff);
        int v5 = ((data[7] & 0xff) << 8) | (data[8] & 0xff);
        int frameCount = v5 & 0xfff;
        byte[] payload = Arrays.copyOfRange(data, 9, 9 + payloadLength);

        boolean[] fieldFlags = new boolean[17];
        fieldFlags[16] = (v5 & 0x8000) != 0;
        for (int i = 0; i < 16; i++) {
            fieldFlags[i] = ((flags >> i) & 1) == 0;
        }

        int[] fieldWidths = new int[10];
        int field = 0;
        int flagIndex = 5;
        for (int group = 0; group < 3; group++) {
            int groupFields = group == 0 ? 2 : 4;
            for (int k = 0; k < groupFields; k++) {
                int width;
                if (fieldFlags[group]) {
                    width = fieldFlags[flagIndex++] ? 2 : 1;
                } else {
                    width = 0;
                }
                fieldWidths[field++] = width;
            }
        }

        List<short[]> frames = new ArrayList<>(frameCount);
        for (int index = 0; index < frameCount; index++) {
            int offset = 0;
            short[] values = new short[10];
            for (int f = 0; f < 10; f++) {
                int width = fieldWidths[f];
                if (width == 0) {
                    values[f] = 0;
                    continue;
                }
                int shift = width - 1;
                offset += index << shift;
                int value;
                if (shift == 0) {
                    if (offset >= payload.length) {
                        throw new IOException("Entry " + entryIndex + " frames data is cut off at frame " + index);
                    }
                    int raw = payload[offset] & 0xff;
                    if (f <= 1 || f == 6 || f == 7) {
                        value = (byte) raw;
                    } else {
                        value = raw;
                    }
                    offset += frameCount - index;
                } else {
                    if (offset + 1 >= payload.length) {
                        throw new IOException("Entry " + entryIndex + " frames data is cut off at frame " + index);
                    }
                    value = ((payload[offset] & 0xff) << 8) | (payload[offset + 1] & 0xff);
                    offset += (frameCount - index) << 1;
                }
                values[f] = (short) value;
            }
            frames.add(values);
        }

        return new FramesData(imageResourceId, frames);
    }

    static Integer archiveNumber(Path rpFile) {
        String name = rpFile.getFileName().toString();
        if (name.startsWith("RP") && name.endsWith(".rp")) {
            try {
                return Integer.parseInt(name.substring(2, name.length() - 3));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private static String framesToJson(String source, Integer resourceId, int entryIndex,
            int imageResourceId, FramesData framesData) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("{\n");
        sb.append("  \"source\": \"").append(escape(source)).append("\",\n");
        if (resourceId != null) {
            sb.append("  \"resourceId\": ").append(resourceId).append(",\n");
        }
        sb.append("  \"entry\": ").append(entryIndex).append(",\n");
        sb.append("  \"imageResourceId\": ").append(imageResourceId).append(",\n");
        sb.append("  \"frameCount\": ").append(framesData.frames.size()).append(",\n");
        sb.append("  \"frames\": [");

        String[] names = {
            "offsetX", "offsetY", "sourceX", "sourceY", "width", "height",
            "characterCode", "characterCodeHighByte", "advanceWidth", "fontMetric"
        };
        for (int i = 0; i < framesData.frames.size(); i++) {
            short[] values = framesData.frames.get(i);
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            for (int f = 0; f < values.length; f++) {
                appendInt(sb, "      ", names[f], values[f], true);
            }
            sb.append("      \"data\": [");
            for (int f = 0; f < values.length; f++) {
                if (f > 0) {
                    sb.append(", ");
                }
                sb.append(values[f]);
            }
            sb.append("]\n");
            sb.append("    }");
        }

        if (!framesData.frames.isEmpty()) {
            sb.append("\n  ");
        }
        sb.append("]\n");
        sb.append("}\n");
        return sb.toString();
    }

    // ---------------------------------------------------------------------
    // Animation data parser
    // ---------------------------------------------------------------------

    /**
     * Reader for the animation data encoding. It mirrors the DataInputStream
     * calls in AppCanvas.loadResource, including AppCanvas.readUnsignedVarInt16
     * and AppCanvas.readSignedVarInt16.
     */
    static final class VarReader {
        private final byte[] data;
        private final int entryIndex;
        private int pos;

        VarReader(byte[] data, int entryIndex) {
            this.data = data;
            this.entryIndex = entryIndex;
        }

        int position() {
            return pos;
        }

        private int readByte() throws IOException {
            if (pos >= data.length) {
                throw new IOException("Entry " + entryIndex + " animation data is cut off at byte "
                        + pos + " (resource size " + data.length + " bytes)");
            }
            return data[pos++] & 0xff;
        }

        int readUnsignedByte() throws IOException {
            return readByte();
        }

        int readChar() throws IOException {
            int high = readByte();
            return (high << 8) | readByte();
        }

        int readUnsignedVarInt16() throws IOException {
            int value = readByte();
            if (value == 255) {
                int high = readByte();
                return (high << 8) | readByte();
            }
            return value;
        }

        int readSignedVarInt16() throws IOException {
            byte value = (byte) readByte();
            if (value == -128) {
                int high = readByte();
                return (short) ((high << 8) | readByte());
            }
            return value;
        }
    }

    static final class AnimationSequence {
        final int drawFrameStart;
        final int drawFrameCount;
        final int loopCount;

        AnimationSequence(int drawFrameStart, int drawFrameCount, int loopCount) {
            this.drawFrameStart = drawFrameStart;
            this.drawFrameCount = drawFrameCount;
            this.loopCount = loopCount;
        }
    }

    static final class DrawFrame {
        final int animationFrame;
        final int offsetX;
        final int offsetY;
        final int flags;
        final int level;
        final int durationIndex;
        final int duration;
        final int rawByte;
        final int rawValue;

        DrawFrame(int animationFrame, int offsetX, int offsetY, int flags, int level,
                int durationIndex, int duration, int rawByte, int rawValue) {
            this.animationFrame = animationFrame;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.flags = flags;
            this.level = level;
            this.durationIndex = durationIndex;
            this.duration = duration;
            this.rawByte = rawByte;
            this.rawValue = rawValue;
        }
    }

    static final class FramePiece {
        final int spriteFrame;
        final int offsetX;
        final int offsetY;
        final int transform;

        FramePiece(int spriteFrame, int offsetX, int offsetY, int transform) {
            this.spriteFrame = spriteFrame;
            this.offsetX = offsetX;
            this.offsetY = offsetY;
            this.transform = transform;
        }
    }

    static final class Hitbox {
        final int x;
        final int y;
        final int width;
        final int height;
        final int type;

        Hitbox(int x, int y, int width, int height, int type) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.type = type;
        }
    }

    static final class AnimationFrame {
        final int pieceStart;
        final int pieceCount;
        final int hitboxStart;
        final int hitboxCount;

        AnimationFrame(int pieceStart, int pieceCount, int hitboxStart, int hitboxCount) {
            this.pieceStart = pieceStart;
            this.pieceCount = pieceCount;
            this.hitboxStart = hitboxStart;
            this.hitboxCount = hitboxCount;
        }
    }

    static final class AnimationData {
        final int headerByte;
        final List<AnimationSequence> sequences;
        final List<DrawFrame> drawFrames;
        final List<AnimationFrame> animationFrames;
        final List<FramePiece> pieces;
        final List<Hitbox> hitboxes;
        final int[] durations;

        AnimationData(int headerByte, List<AnimationSequence> sequences, List<DrawFrame> drawFrames,
                List<AnimationFrame> animationFrames, List<FramePiece> pieces, List<Hitbox> hitboxes,
                int[] durations) {
            this.headerByte = headerByte;
            this.sequences = sequences;
            this.drawFrames = drawFrames;
            this.animationFrames = animationFrames;
            this.pieces = pieces;
            this.hitboxes = hitboxes;
            this.durations = durations;
        }
    }

    /**
     * Mirrors AppCanvas.loadResource. A sprite animation data resource holds
     * the sequences that setAnimation selects, the draw frames they advance
     * through, the composite animation frames, their sprite pieces and
     * hitboxes, and the frame duration table.
     */
    static AnimationData parseAnimationData(byte[] data, int entryIndex) throws IOException {
        return parseAnimationData(data, entryIndex, false);
    }

    private static AnimationData parseAnimationData(byte[] data, int entryIndex, boolean requireAll)
            throws IOException {
        VarReader in = new VarReader(data, entryIndex);
        int headerByte = in.readUnsignedByte();

        // Sequences: the game's frameOffsets array.
        int sequenceCount = in.readChar();
        if (sequenceCount > data.length) {
            throw new IOException("Entry " + entryIndex + " is too small to be an animation data resource");
        }
        int[] sequenceStarts = new int[sequenceCount];
        int[] sequenceCounts = new int[sequenceCount];
        int drawFrameCount = 0;
        for (int i = 0; i < sequenceCount; i++) {
            int count = in.readUnsignedVarInt16();
            sequenceStarts[i] = drawFrameCount;
            sequenceCounts[i] = count;
            drawFrameCount += count;
        }
        if (drawFrameCount < 0 || drawFrameCount > data.length) {
            throw new IOException("Entry " + entryIndex + " animation sequences reference too many draw frames");
        }
        int[] sequenceLoops = new int[sequenceCount];
        for (int i = 0; i < sequenceCount; i++) {
            sequenceLoops[i] = (in.readSignedVarInt16() << 26) >> 26;
        }

        // Draw frames: the game's frameDataBytes and frameDataValues arrays.
        // The animationFrame value indexes animationFrames.
        byte[] frameDataBytes = new byte[drawFrameCount];
        int[] frameDataValues = new int[drawFrameCount];
        for (int i = 0; i < drawFrameCount; i++) {
            int value = in.readUnsignedVarInt16();
            frameDataBytes[i] = (byte) value;
            frameDataValues[i] = value >> 8;
        }
        readAnimationFrameData(in, frameDataValues);

        // Composite animation frames: the game's animationFrameData array.
        int animationFrameCount = in.readChar();
        if (animationFrameCount > data.length) {
            throw new IOException("Entry " + entryIndex + " animation data is cut off at byte " + in.position());
        }
        int[] animationFramePieceStarts = new int[animationFrameCount];
        int[] animationFramePieceCounts = new int[animationFrameCount];
        int pieceCount = 0;
        for (int i = 0; i < animationFrameCount; i++) {
            int count = in.readUnsignedVarInt16();
            animationFramePieceStarts[i] = pieceCount;
            animationFramePieceCounts[i] = count;
            pieceCount += count;
        }
        if (pieceCount < 0 || pieceCount > data.length) {
            throw new IOException("Entry " + entryIndex + " animation frames reference too many pieces");
        }

        // Pieces: the game's animationFrameSequences array.
        int[] pieceValues = new int[pieceCount];
        int bitBuffer = 0;
        int bitsLeft = 0;
        for (int i = 0; i < pieceCount; i++) {
            if (bitsLeft == 0) {
                bitBuffer = in.readUnsignedVarInt16();
                bitsLeft = 8;
            }
            bitsLeft -= 2;
            pieceValues[i] = 3 & (bitBuffer >> bitsLeft);
        }
        readAnimationFrameData(in, pieceValues);

        // Hitbox counts per animation frame.
        int[] animationFrameHitboxStarts = new int[animationFrameCount];
        int[] animationFrameHitboxCounts = new int[animationFrameCount];
        int hitboxCount = 0;
        for (int i = 0; i < animationFrameCount; i++) {
            int count = in.readUnsignedVarInt16();
            animationFrameHitboxStarts[i] = hitboxCount;
            animationFrameHitboxCounts[i] = count & 0xff;
            hitboxCount += count;
        }
        if (hitboxCount < 0 || hitboxCount > data.length) {
            throw new IOException("Entry " + entryIndex + " animation frames reference too many hitboxes");
        }

        // Hitboxes: the game's frameSequenceData and frameSequenceOffsets arrays.
        int[] hitboxValues = new int[hitboxCount];
        int[] hitboxOffsets = new int[hitboxCount];
        for (int i = 0; i < hitboxCount; i++) {
            hitboxValues[i] = in.readSignedVarInt16() << 21;
        }
        for (int i = 0; i < hitboxCount; i++) {
            hitboxValues[i] |= (in.readSignedVarInt16() << 21) >>> 11;
        }
        for (int i = 0; i < hitboxCount; i++) {
            hitboxValues[i] |= in.readUnsignedVarInt16();
        }
        for (int i = 0; i < hitboxCount; i++) {
            hitboxOffsets[i] = (in.readUnsignedVarInt16() << 6) & 0xffff;
        }
        for (int i = 0; i < hitboxCount; i++) {
            hitboxOffsets[i] = (hitboxOffsets[i] | in.readUnsignedVarInt16()) & 0xffff;
        }

        // Frame duration table: the game's additionalFrameData array.
        int durationCount = in.readChar();
        if (durationCount > data.length) {
            throw new IOException("Entry " + entryIndex + " animation data is cut off at byte " + in.position());
        }
        int[] durations = new int[durationCount];
        for (int i = 0; i < durationCount; i++) {
            durations[i] = in.readUnsignedVarInt16();
        }
        if (requireAll && in.position() != data.length) {
            throw new IOException("Entry " + entryIndex + " has "
                    + (data.length - in.position()) + " trailing bytes after animation data");
        }

        List<AnimationSequence> sequences = new ArrayList<>(sequenceCount);
        for (int i = 0; i < sequenceCount; i++) {
            sequences.add(new AnimationSequence(sequenceStarts[i], sequenceCounts[i], sequenceLoops[i]));
        }

        List<DrawFrame> drawFrames = new ArrayList<>(drawFrameCount);
        for (int i = 0; i < drawFrameCount; i++) {
            int value = frameDataValues[i];
            int rawByte = frameDataBytes[i] & 0xff;
            int durationIndex = rawByte & 0x3f;
            int duration = durationIndex < durationCount ? durations[durationIndex] : -1;
            drawFrames.add(new DrawFrame(
                    value >>> 22,
                    value << 10 >> 22,
                    value << 20 >> 22,
                    value & 3,
                    (rawByte >> 6) & 3,
                    durationIndex,
                    duration,
                    rawByte,
                    value));
        }

        List<FramePiece> pieces = new ArrayList<>(pieceCount);
        for (int i = 0; i < pieceCount; i++) {
            int value = pieceValues[i];
            pieces.add(new FramePiece(
                    value >>> 22,
                    value << 10 >> 22,
                    value << 20 >> 22,
                    value & 3));
        }

        List<Hitbox> hitboxes = new ArrayList<>(hitboxCount);
        for (int i = 0; i < hitboxCount; i++) {
            int value = hitboxValues[i];
            int offset = hitboxOffsets[i];
            hitboxes.add(new Hitbox(
                    value >> 21,
                    value << 11 >> 21,
                    value & 0x3ff,
                    offset >> 6,
                    offset & 0x3f));
        }

        List<AnimationFrame> animationFrames = new ArrayList<>(animationFrameCount);
        for (int i = 0; i < animationFrameCount; i++) {
            animationFrames.add(new AnimationFrame(
                    animationFramePieceStarts[i],
                    animationFramePieceCounts[i],
                    animationFrameHitboxStarts[i],
                    animationFrameHitboxCounts[i]));
        }

        return new AnimationData(headerByte, sequences, drawFrames, animationFrames, pieces,
                hitboxes, durations);
    }

    private static void readAnimationFrameData(VarReader in, int[] frameData) throws IOException {
        for (int i = 0; i < frameData.length; i++) {
            frameData[i] |= in.readUnsignedVarInt16() << 22;
        }
        for (int i = 0; i < frameData.length; i++) {
            frameData[i] |= (in.readSignedVarInt16() << 22) >>> 10;
        }
        for (int i = 0; i < frameData.length; i++) {
            frameData[i] |= (in.readSignedVarInt16() << 22) >>> 20;
        }
    }

    private static String animationsToJson(String source, Integer resourceId, int entryIndex,
            AnimationData animation) {
        StringBuilder sb = new StringBuilder(8192);
        sb.append("{\n");
        sb.append("  \"source\": \"").append(escape(source)).append("\",\n");
        if (resourceId != null) {
            sb.append("  \"resourceId\": ").append(resourceId).append(",\n");
        }
        sb.append("  \"entry\": ").append(entryIndex).append(",\n");
        appendInt(sb, "  ", "headerByte", animation.headerByte, true);
        appendInt(sb, "  ", "sequenceCount", animation.sequences.size(), true);
        appendInt(sb, "  ", "drawFrameCount", animation.drawFrames.size(), true);
        appendInt(sb, "  ", "animationFrameCount", animation.animationFrames.size(), true);
        appendInt(sb, "  ", "pieceCount", animation.pieces.size(), true);
        appendInt(sb, "  ", "hitboxCount", animation.hitboxes.size(), true);
        sb.append("  \"durations\": [");
        for (int i = 0; i < animation.durations.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(animation.durations[i]);
        }
        sb.append("],\n");

        sb.append("  \"sequences\": [");
        for (int i = 0; i < animation.sequences.size(); i++) {
            AnimationSequence sequence = animation.sequences.get(i);
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            appendInt(sb, "      ", "drawFrameStart", sequence.drawFrameStart, true);
            appendInt(sb, "      ", "drawFrameCount", sequence.drawFrameCount, true);
            appendInt(sb, "      ", "loopCount", sequence.loopCount, false);
            sb.append("    }");
        }
        appendArrayEnd(sb, animation.sequences.isEmpty(), "  ", true);

        sb.append("  \"drawFrames\": [");
        for (int i = 0; i < animation.drawFrames.size(); i++) {
            DrawFrame frame = animation.drawFrames.get(i);
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            appendInt(sb, "      ", "animationFrame", frame.animationFrame, true);
            appendInt(sb, "      ", "offsetX", frame.offsetX, true);
            appendInt(sb, "      ", "offsetY", frame.offsetY, true);
            appendInt(sb, "      ", "flags", frame.flags, true);
            appendInt(sb, "      ", "level", frame.level, true);
            appendInt(sb, "      ", "durationIndex", frame.durationIndex, true);
            appendInt(sb, "      ", "duration", frame.duration, true);
            appendInt(sb, "      ", "rawByte", frame.rawByte, true);
            appendInt(sb, "      ", "rawValue", frame.rawValue, false);
            sb.append("    }");
        }
        appendArrayEnd(sb, animation.drawFrames.isEmpty(), "  ", true);

        sb.append("  \"animationFrames\": [");
        for (int i = 0; i < animation.animationFrames.size(); i++) {
            AnimationFrame frame = animation.animationFrames.get(i);
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            appendInt(sb, "      ", "pieceStart", frame.pieceStart, true);
            appendInt(sb, "      ", "pieceCount", frame.pieceCount, true);
            appendInt(sb, "      ", "hitboxStart", frame.hitboxStart, true);
            appendInt(sb, "      ", "hitboxCount", frame.hitboxCount, false);
            sb.append("    }");
        }
        appendArrayEnd(sb, animation.animationFrames.isEmpty(), "  ", true);

        sb.append("  \"pieces\": [");
        for (int i = 0; i < animation.pieces.size(); i++) {
            FramePiece piece = animation.pieces.get(i);
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            appendInt(sb, "      ", "spriteFrame", piece.spriteFrame, true);
            appendInt(sb, "      ", "offsetX", piece.offsetX, true);
            appendInt(sb, "      ", "offsetY", piece.offsetY, true);
            appendInt(sb, "      ", "transform", piece.transform, false);
            sb.append("    }");
        }
        appendArrayEnd(sb, animation.pieces.isEmpty(), "  ", true);

        sb.append("  \"hitboxes\": [");
        for (int i = 0; i < animation.hitboxes.size(); i++) {
            Hitbox box = animation.hitboxes.get(i);
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            appendInt(sb, "      ", "x", box.x, true);
            appendInt(sb, "      ", "y", box.y, true);
            appendInt(sb, "      ", "width", box.width, true);
            appendInt(sb, "      ", "height", box.height, true);
            appendInt(sb, "      ", "type", box.type, false);
            sb.append("    }");
        }
        appendArrayEnd(sb, animation.hitboxes.isEmpty(), "  ", false);
        sb.append("}\n");
        return sb.toString();
    }

    private static void appendArrayEnd(StringBuilder sb, boolean empty, String indent, boolean comma) {
        if (!empty) {
            sb.append("\n").append(indent);
        }
        sb.append("]");
        if (comma) {
            sb.append(",");
        }
        sb.append("\n");
    }

    // ---------------------------------------------------------------------
    // String table parser
    // ---------------------------------------------------------------------

    /**
     * Mirrors AppCanvas.loadStringTable. The entry is a 16-bit count followed
     * by that many (16-bit byte length, UTF-8 bytes) records.
     */
    static List<String> parseStrings(byte[] data, int entryIndex) throws IOException {
        if (data.length < 2) {
            throw new IOException("Entry " + entryIndex + " is too small to be a string table");
        }

        int count = ((data[0] & 0xff) << 8) | (data[1] & 0xff);
        if (count > 0x7fff) {
            throw new IOException("Entry " + entryIndex + " has an invalid string count: " + count);
        }

        List<String> strings = new ArrayList<>(count);
        int offset = 2;
        for (int i = 0; i < count; i++) {
            if (offset + 2 > data.length) {
                throw new IOException("Entry " + entryIndex + " string table is cut off at string " + i);
            }
            int length = ((data[offset] & 0xff) << 8) | (data[offset + 1] & 0xff);
            offset += 2;
            if (length > 0x7fff) {
                throw new IOException("Entry " + entryIndex + " has a negative string length at string " + i);
            }
            if (offset + length > data.length) {
                throw new IOException("Entry " + entryIndex + " string data is cut off at string " + i);
            }
            strings.add(new String(data, offset, length, StandardCharsets.UTF_8));
            offset += length;
        }
        return strings;
    }

    private static String stringsToJson(String source, Integer resourceId, int entryIndex,
            List<String> strings) {
        StringBuilder sb = new StringBuilder(4096);
        sb.append("{\n");
        sb.append("  \"source\": \"").append(escape(source)).append("\",\n");
        if (resourceId != null) {
            sb.append("  \"resourceId\": ").append(resourceId).append(",\n");
        }
        sb.append("  \"entry\": ").append(entryIndex).append(",\n");
        sb.append("  \"stringCount\": ").append(strings.size()).append(",\n");
        sb.append("  \"strings\": [");

        for (int i = 0; i < strings.size(); i++) {
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            sb.append("      \"text\": \"").append(escape(strings.get(i))).append("\"\n");
            sb.append("    }");
        }

        if (!strings.isEmpty()) {
            sb.append("\n  ");
        }
        sb.append("]\n");
        sb.append("}\n");
        return sb.toString();
    }

    // ---------------------------------------------------------------------
    // Level parser and entity extraction
    // ---------------------------------------------------------------------

    static final class Entity {
        final int mapObjectType;
        final short[] data;

        Entity(int mapObjectType, short[] data) {
            this.mapObjectType = mapObjectType;
            this.data = data;
        }
    }

    static final class LevelData {
        final List<Entity> entities;
        final int tileSetImageResourceId;

        LevelData(List<Entity> entities, int tileSetImageResourceId) {
            this.entities = entities;
            this.tileSetImageResourceId = tileSetImageResourceId;
        }
    }

    static LevelData parseLevel(byte[] data) throws IOException {
        BitReader bits = new BitReader(data);
        List<Entity> entities = new ArrayList<>();
        int tileSetImageResourceId = -1;

        int firstByte = bits.readBits(8);
        boolean extended = (firstByte & 0x80) != 0;

        if (bits.readBits(1) != 0) {
            bits.readBits(10); // level header
            if (extended) {
                bits.readBits(6);
            }
        }

        if (bits.readBits(1) != 0) {
            // Tile set
            bits.readBits(8); // tile format
            int tilesPerRow = bits.readBits(12);
            tileSetImageResourceId = bits.readBits(17);
            bits.readBits(10); // tile width
            bits.readBits(10); // tile height
            if (bits.readBits(1) != 0) {
                bits.readBits(10); // extra resource id
            }
            int tileTypeCount = bits.readBits(12);

            int bitsPerTileType = bits.readBits(4);
            for (int i = 0; i < tileTypeCount; i++) {
                int value = bits.readBits(bitsPerTileType) - 1;
                // The tile type table is not needed for entities. The modulo
                // below keeps the same range check as AppCanvas.loadLevel.
                if (tilesPerRow == 0 && value != -1) {
                    throw new IOException("Tile set has zero tiles per row");
                }
            }

            if (extended) {
                bits.readBits(6);
            }

            int columns = bits.readBits(12);
            int rows = bits.readBits(12);

            int tileIndexBits = 0;
            for (int v = tileTypeCount; v > 0; v >>= 1) {
                tileIndexBits++;
            }
            if (tileIndexBits > 0) {
                for (int row = 0; row < rows; row++) {
                    for (int column = 0; column < columns; column++) {
                        bits.readBits(tileIndexBits);
                    }
                }
            }
        }

        if (bits.readBits(1) != 0) {
            // Object groups
            int width = bits.readBits(16);
            int baseX = bits.readBits(10);
            int baseY = bits.readBits(10);
            int groupCount = bits.readBits(10);
            int deltaBits = bits.readBits(5);

            if (width == 0 && groupCount > 0) {
                throw new IOException("Object group width is zero");
            }

            for (int g = 0; g < groupCount; g++) {
                int objectType = bits.readBits(10);
                int count = bits.readBits(12);

                int[] positions = new int[count];
                int sum = 0;
                for (int i = 0; i < count; i++) {
                    sum += bits.readBits(deltaBits);
                    positions[i] = sum;
                }

                for (int i = 0; i < count; i++) {
                    int x = baseX + (width == 0 ? 0 : positions[i] % width);
                    int y = baseY + (width == 0 ? 0 : positions[i] / width);
                    try {
                        placeObject(bits, entities, objectType, x, y);
                    } catch (IOException e) {
                        throw new IOException("Object type " + objectType + " at group " + g
                                + ", item " + i + ": " + e.getMessage());
                    }
                }

                if (extended) {
                    bits.readBits(6);
                }
            }
        }

        return new LevelData(entities, tileSetImageResourceId);
    }

    /**
     * Mirrors GameCanvas.placeObject. It creates an entity for the object
     * types that make entities and consumes the same extra 16-bit values for
     * all other object types, so the bitstream stays aligned.
     */
    private static void placeObject(BitReader bits, List<Entity> entities,
            int objectType, int x, int y) throws IOException {
        int commonType = commonEntityType(objectType);
        if (commonType >= 0) {
            short[] e = addEntity(entities, objectType);
            e[SLOT_TYPE] = (short) commonType;
            e[SLOT_X] = (short) x;
            e[SLOT_Y] = (short) y;
            e[SLOT_STATE] = -1;
            e[SLOT_DIRECTION] = (short) commonDirection(objectType);
            e[18] = 0;
            e[19] = 0;
            e[20] = 0;
            e[SLOT_ANGLE] = 500;
            e[SLOT_TARGET_X] = -1;
            e[SLOT_TARGET_Y] = -1;
            e[23] = -1;
            e[SLOT_SCREEN_X] = 0;
            e[SLOT_SCREEN_Y] = 0;
            e[26] = 0;
            e[27] = 0;
            e[28] = -1;
            e[29] = -1;
            e[30] = -1;
            e[31] = -1;
            e[SLOT_BOX_LEFT] = 0;
            e[SLOT_BOX_TOP] = 0;
            e[SLOT_BOX_RIGHT] = 0;
            e[SLOT_BOX_BOTTOM] = 0;
            e[10] = 0;

            e[5] = readShort(bits);
            e[SLOT_KIND] = readShort(bits);
            e[32] = readShort(bits);
            e[SLOT_MODE] = readShort(bits);
            if (commonType != 12) {
                e[7] = readShort(bits);
                e[8] = readShort(bits);
                e[9] = readShort(bits);
            }
            e[SLOT_FLAG] = readShort(bits);
            if (commonType <= 9) {
                e[35] = 1000;
            }
            if (commonType <= 11) {
                e[34] = readShort(bits);
            }
            return;
        }

        switch (objectType) {
            case 117:
            case 118:
            case 119:
            case 120:
            case 121:
            case 122: {
                int type;
                switch (objectType) {
                    case 117:
                        type = 26;
                        break;
                    case 118:
                        type = 25;
                        break;
                    case 119:
                        type = 23;
                        break;
                    case 120:
                        type = 24;
                        break;
                    case 121:
                        type = 22;
                        break;
                    default:
                        type = 21;
                        break;
                }
                short[] e = addEntity(entities, objectType);
                e[SLOT_TYPE] = (short) type;
                e[SLOT_X] = (short) x;
                e[SLOT_Y] = (short) y;
                e[SLOT_STATE] = 4;
                e[5] = 100;
                e[7] = 0;
                e[9] = readShort(bits);
                e[8] = readShort(bits);
                e[10] = readShort(bits);
                e[SLOT_MODE] = readShort(bits);
                e[SLOT_ANGLE] = (short) (Math.abs(e[10] + e[SLOT_MODE]) / 2);
                e[SLOT_BOX_LEFT] = readShort(bits);
                e[SLOT_BOX_TOP] = readShort(bits);
                return;
            }
            case 226: {
                short[] e = addEntity(entities, objectType);
                e[SLOT_TYPE] = 27;
                e[SLOT_X] = 0;
                e[SLOT_Y] = 0;
                e[SLOT_STATE] = 0;
                e[5] = 100;
                e[9] = -1;
                e[SLOT_MODE] = readShort(bits);
                e[SLOT_BOX_LEFT] = readShort(bits);
                if (readShort(bits) == 0) {
                    e[34] = 2;
                    e[SLOT_X] = (short) x;
                    e[SLOT_Y] = (short) y;
                    e[SLOT_STATE] = 11;
                }
                return;
            }
            case 285:
            case 286:
            case 287:
            case 288:
            case 289:
            case 290:
            case 291:
            case 292: {
                int type;
                switch (objectType) {
                    case 285:
                        type = 15;
                        break;
                    case 286:
                        type = 16;
                        break;
                    case 287:
                        type = 14;
                        break;
                    case 288:
                        type = 13;
                        break;
                    case 289:
                        type = 19;
                        break;
                    case 290:
                        type = 20;
                        break;
                    case 291:
                        type = 18;
                        break;
                    default:
                        type = 17;
                        break;
                }
                short[] e = addEntity(entities, objectType);
                e[SLOT_TYPE] = (short) type;
                e[SLOT_X] = (short) x;
                e[SLOT_Y] = (short) y;
                e[SLOT_STATE] = 4;
                e[5] = 100;
                e[7] = readShort(bits);
                e[8] = readShort(bits);
                e[9] = readShort(bits);
                e[SLOT_MODE] = readShort(bits);
                e[SLOT_BOX_LEFT] = readShort(bits);
                e[34] = readShort(bits);
                return;
            }
            default:
                break;
        }

        int shorts = nonEntityShortCount(objectType);
        for (int i = 0; i < shorts; i++) {
            bits.readBits(16);
        }
    }

    private static short readShort(BitReader bits) throws IOException {
        return (short) bits.readBits(16);
    }

    private static short[] addEntity(List<Entity> entities, int objectType) {
        short[] data = new short[ENTITY_LENGTH];
        entities.add(new Entity(objectType, data));
        return data;
    }

    private static int commonEntityType(int objectType) {
        if (objectType >= 96 && objectType <= 99) {
            return 10;
        }
        if (objectType >= 101 && objectType <= 104) {
            return 11;
        }
        if (objectType >= 156 && objectType <= 159) {
            return 3;
        }
        if (objectType >= 160 && objectType <= 163) {
            return 4;
        }
        if (objectType >= 164 && objectType <= 167) {
            return 1;
        }
        if (objectType >= 168 && objectType <= 171) {
            return 2;
        }
        if (objectType >= 172 && objectType <= 175) {
            return 5;
        }
        if (objectType >= 176 && objectType <= 179) {
            return 6;
        }
        if (objectType >= 185 && objectType <= 188) {
            return 12;
        }
        if (objectType >= 193 && objectType <= 196) {
            return 8;
        }
        if (objectType >= 249 && objectType <= 252) {
            return 7;
        }
        if (objectType >= 265 && objectType <= 268) {
            return 0;
        }
        if (objectType >= 302 && objectType <= 305) {
            return 9;
        }
        return -1;
    }

    private static int commonDirection(int objectType) {
        switch (objectType) {
            case 268:
            case 159:
            case 163:
            case 167:
            case 171:
            case 175:
            case 179:
            case 196:
            case 99:
            case 188:
            case 252:
            case 305:
                return 0;
            case 265:
            case 156:
            case 160:
            case 164:
            case 168:
            case 172:
            case 176:
            case 193:
            case 96:
            case 185:
            case 249:
            case 302:
                return 2;
            case 266:
            case 157:
            case 161:
            case 165:
            case 169:
            case 173:
            case 177:
            case 194:
            case 97:
            case 186:
            case 250:
            case 303:
                return 3;
            case 267:
            case 158:
            case 162:
            case 166:
            case 170:
            case 174:
            case 178:
            case 195:
            case 98:
            case 187:
            case 251:
            case 304:
                return 1;
            default:
                return 0;
        }
    }

    /**
     * Number of 16-bit values read by placeObject for object types that do
     * not create an entity.
     */
    private static int nonEntityShortCount(int objectType) {
        switch (objectType) {
            case 6:
            case 76:
            case 81:
            case 85:
            case 109:
            case 123:
            case 183:
            case 133:
            case 140:
            case 192:
            case 261:
            case 269:
            case 270:
            case 294:
            case 301:
                return 1;
            case 78:
            case 84:
            case 107:
            case 108:
            case 115:
            case 141:
            case 142:
            case 181:
            case 220:
            case 227:
            case 231:
            case 232:
            case 234:
            case 235:
            case 236:
            case 238:
            case 248:
            case 259:
            case 368:
                return 2;
            case 89:
            case 138:
            case 149:
            case 180:
            case 190:
            case 295:
            case 300:
            case 308:
            case 313:
            case 339:
                return 3;
            case 93:
            case 139:
            case 218:
            case 233:
            case 257:
            case 258:
            case 262:
            case 263:
            case 271:
                return 4;
            case 237:
            case 293:
                return 5;
            case 216:
            case 225:
                return 6;
            default:
                return 0;
        }
    }

    private static String toJson(String source, Integer level, Integer resourceId,
            int entryIndex, LevelData levelData) {
        List<Entity> entities = levelData.entities;
        StringBuilder sb = new StringBuilder(4096);
        sb.append("{\n");
        sb.append("  \"source\": \"").append(escape(source)).append("\",\n");
        if (resourceId != null) {
            sb.append("  \"resourceId\": ").append(resourceId).append(",\n");
        }
        if (level != null) {
            sb.append("  \"level\": ").append(level).append(",\n");
        }
        if (levelData.tileSetImageResourceId >= 0) {
            sb.append("  \"tileSetImageResourceId\": ")
                    .append(levelData.tileSetImageResourceId).append(",\n");
        }
        sb.append("  \"entry\": ").append(entryIndex).append(",\n");
        sb.append("  \"entityCount\": ").append(entities.size()).append(",\n");
        sb.append("  \"entities\": [");

        for (int i = 0; i < entities.size(); i++) {
            Entity entity = entities.get(i);
            short[] e = entity.data;
            sb.append(i == 0 ? "\n" : ",\n");
            sb.append("    {\n");
            appendInt(sb, "      ", "index", i, true);
            appendInt(sb, "      ", "mapObjectType", entity.mapObjectType, true);
            appendInt(sb, "      ", "type", e[SLOT_TYPE], true);
            appendInt(sb, "      ", "frame", e[SLOT_FRAME], true);
            appendInt(sb, "      ", "x", e[SLOT_X], true);
            appendInt(sb, "      ", "y", e[SLOT_Y], true);
            appendInt(sb, "      ", "state", e[SLOT_STATE], true);
            appendInt(sb, "      ", "field5", e[5], true);
            appendInt(sb, "      ", "angle", e[SLOT_ANGLE], true);
            appendInt(sb, "      ", "field7", e[7], true);
            appendInt(sb, "      ", "field8", e[8], true);
            appendInt(sb, "      ", "field9", e[9], true);
            appendInt(sb, "      ", "field10", e[10], true);
            appendInt(sb, "      ", "mode", e[SLOT_MODE], true);
            appendInt(sb, "      ", "direction", e[SLOT_DIRECTION], true);
            appendInt(sb, "      ", "kind", e[SLOT_KIND], true);
            appendInt(sb, "      ", "boxLeft", e[SLOT_BOX_LEFT], true);
            appendInt(sb, "      ", "boxTop", e[SLOT_BOX_TOP], true);
            appendInt(sb, "      ", "boxRight", e[SLOT_BOX_RIGHT], true);
            appendInt(sb, "      ", "boxBottom", e[SLOT_BOX_BOTTOM], true);
            appendInt(sb, "      ", "targetX", e[SLOT_TARGET_X], true);
            appendInt(sb, "      ", "targetY", e[SLOT_TARGET_Y], true);
            appendInt(sb, "      ", "screenX", e[SLOT_SCREEN_X], true);
            appendInt(sb, "      ", "screenY", e[SLOT_SCREEN_Y], true);
            appendInt(sb, "      ", "flag", e[SLOT_FLAG], true);
            appendInt(sb, "      ", "field34", e[34], true);
            appendInt(sb, "      ", "field35", e[35], true);
            sb.append("      \"data\": [");
            for (int j = 0; j < e.length; j++) {
                if (j > 0) {
                    sb.append(", ");
                }
                sb.append(e[j]);
            }
            sb.append("]\n");
            sb.append("    }");
        }

        if (!entities.isEmpty()) {
            sb.append("\n  ");
        }
        sb.append("]\n");
        sb.append("}\n");
        return sb.toString();
    }

    private static void appendInt(StringBuilder sb, String indent, String name, int value, boolean comma) {
        sb.append(indent).append('"').append(name).append("\": ").append(value);
        if (comma) {
            sb.append(',');
        }
        sb.append('\n');
    }

    private static String escape(String text) {
        StringBuilder sb = new StringBuilder(text.length() + 8);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '"':
                    sb.append("\\\"");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}
