package bioshock.tools;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Swing viewer for the game's .rp resource archives.
 *
 * Shows one archive at a time: a list of entries on the left and a preview
 * of the selected entry on the right. The type of each entry is detected by
 * RpEntityDump.inspectEntry. Images are shown as pictures, sprite frames as
 * a sheet with frame boxes, animation data with a small sequence player,
 * string tables as text, and level entries with the tile set image.
 *
 * Usage:
 *   RpViewer [file.rp] [entry]
 */
public final class RpViewer {

    private final JFrame frame = new JFrame("RP Viewer");
    private final DefaultListModel<EntryItem> entryModel = new DefaultListModel<>();
    private final JList<EntryItem> entryList = new JList<>(entryModel);
    private final JLabel fileLabel = new JLabel("No archive open");
    private final JLabel headerTitle = new JLabel(" ");
    private final JLabel headerDetail = new JLabel(" ");
    private final JPanel headerPanel = new JPanel();
    private final JPanel contentPanel = new JPanel(new BorderLayout());

    private final Map<Path, RpEntityDump.RpArchive> archiveCache = new HashMap<>();
    private final Map<Integer, BufferedImage> imageCache = new HashMap<>();

    private Path rpFile;
    private RpEntityDump.RpArchive archive;
    private Integer archiveNum;
    private Path resourcesDir = Paths.get("src/main/resources");
    private List<FrameSet> frameSets = new ArrayList<>();
    private Runnable previewStopper;
    private JSplitPane split;

    private RpViewer(String[] args) {
        buildUi();
        if (args.length > 0) {
            int entry = 0;
            if (args.length > 1) {
                try {
                    entry = Integer.parseInt(args[1]);
                } catch (NumberFormatException e) {
                    entry = 0;
                }
            }
            open(Paths.get(args[0]), entry);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RpViewer(args).show());
    }

    private void show() {
        frame.setVisible(true);
        SwingUtilities.invokeLater(() -> split.setDividerLocation(380));
    }

    private void buildUi() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 680);
        frame.setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem openItem = new JMenuItem("Open .rp...");
        openItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, java.awt.Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        openItem.addActionListener(e -> chooseFile());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> frame.dispose());
        fileMenu.add(openItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        frame.setJMenuBar(menuBar);

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton openButton = new JButton("Open .rp...");
        openButton.addActionListener(e -> chooseFile());
        topBar.add(openButton);
        topBar.add(fileLabel);
        frame.add(topBar, BorderLayout.NORTH);

        entryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        entryList.setCellRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true);
            if (isSelected) {
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            } else {
                label.setBackground(list.getBackground());
                label.setForeground(list.getForeground());
            }
            label.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            String id = value.resourceId != null ? "resource " + value.resourceId : "entry " + value.index;
            String text = "<html><body style='width:320px'><b>entry " + value.index + "</b> \u00b7 " + id
                    + " \u00b7 " + escapeHtml(value.info.type);
            if (!value.info.detail.isEmpty()) {
                text += "<br><small>" + escapeHtml(value.info.detail) + "</small>";
            }
            label.setText(text + "</body></html>");
            return label;
        });
        entryList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedEntry();
            }
        });

        JScrollPane listScroll = new JScrollPane(entryList);
        listScroll.setPreferredSize(new Dimension(380, 500));
        listScroll.setMinimumSize(new Dimension(200, 0));

        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        headerTitle.setFont(headerTitle.getFont().deriveFont(Font.BOLD, 14f));
        headerPanel.add(headerTitle);
        headerPanel.add(headerDetail);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(headerPanel, BorderLayout.NORTH);
        rightPanel.add(contentPanel, BorderLayout.CENTER);

        rightPanel.setMinimumSize(new Dimension(300, 0));
        split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, listScroll, rightPanel);
        split.setDividerLocation(380);
        split.setResizeWeight(0.0);
        frame.add(split, BorderLayout.CENTER);

        JLabel empty = new JLabel("Open an .rp archive to start.");
        empty.setHorizontalAlignment(JLabel.CENTER);
        contentPanel.add(empty, BorderLayout.CENTER);
    }

    private void chooseFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Open RP archive");
        chooser.setFileFilter(new FileNameExtensionFilter("RP archives (*.rp)", "rp"));
        Path start = resourcesDir;
        if (Files.isDirectory(start)) {
            chooser.setCurrentDirectory(start.toFile());
        }
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            open(chooser.getSelectedFile().toPath(), 0);
        }
    }

    private void open(Path file, int selectEntry) {
        try {
            RpEntityDump.RpArchive loaded = readArchive(file);
            rpFile = file;
            archive = loaded;
            Path parent = file.toAbsolutePath().getParent();
            resourcesDir = parent != null ? parent : Paths.get("src/main/resources");
            archiveNum = RpEntityDump.archiveNumber(file);

            entryModel.clear();
            for (int i = 0; i < loaded.entries.size(); i++) {
                byte[] data = loaded.entries.get(i);
                RpEntityDump.EntryInfo info = RpEntityDump.inspectEntry(file, i, data);
                Integer resourceId = archiveNum != null ? (archiveNum << 10) | i : null;
                entryModel.addElement(new EntryItem(i, resourceId, info));
            }

            frameSets = new ArrayList<>();
            for (int i = 0; i < entryModel.size(); i++) {
                EntryItem item = entryModel.get(i);
                if (!"Sprite frames".equals(item.info.type)) {
                    continue;
                }
                RpEntityDump.FramesData frames = RpEntityDump.parseFrames(loaded.entries.get(i), i);
                int imageId = resolveImageResourceId(frames.imageResourceId);
                BufferedImage sheet = null;
                try {
                    sheet = loadImage(imageId);
                } catch (IOException e) {
                    sheet = null;
                }
                frameSets.add(new FrameSet(i, frames, sheet));
            }

            fileLabel.setText(file.toString());
            frame.setTitle("RP Viewer - " + file.getFileName());
            clearPreview();
            if (!entryModel.isEmpty()) {
                entryList.setSelectedIndex(Math.max(0, Math.min(selectEntry, entryModel.size() - 1)));
                entryList.ensureIndexIsVisible(entryList.getSelectedIndex());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Cannot open " + file + ":\n" + e.getMessage(),
                    "RP Viewer", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearPreview() {
        stopPreview();
        entryList.clearSelection();
        headerTitle.setText(" ");
        headerDetail.setText(" ");
        contentPanel.removeAll();
        contentPanel.add(new JLabel("Select an entry."), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void stopPreview() {
        if (previewStopper != null) {
            previewStopper.run();
            previewStopper = null;
        }
    }

    private void showSelectedEntry() {
        EntryItem item = entryList.getSelectedValue();
        if (item == null || archive == null) {
            clearPreview();
            return;
        }
        stopPreview();
        byte[] data = archive.entries.get(item.index);

        String title = (item.resourceId != null ? "Resource " + item.resourceId + " \u00b7 " : "")
                + "entry " + item.index + " of " + rpFile.getFileName() + " \u00b7 " + item.info.type;
        headerTitle.setText(title);
        String detail = (item.info.detail.isEmpty() ? "No details" : item.info.detail)
                + " \u00b7 " + data.length + " bytes \u00b7 flags " + (archive.entryFlags[item.index] & 0xff);
        headerDetail.setText(detail);

        contentPanel.removeAll();
        try {
            JComponent preview;
            switch (item.info.type) {
                case "PNG image":
                    preview = createPngPreview(data);
                    break;
                case "Sprite frames":
                    preview = createFramesPreview(item.index, data);
                    break;
                case "Sprite animation data":
                    preview = createAnimationPreview(item.index, data);
                    break;
                case "String table":
                    preview = createStringsPreview(item.index, data);
                    break;
                case "Level map data":
                    preview = createLevelPreview(data);
                    break;
                default:
                    preview = messageArea(hexDump(data, 8192));
                    break;
            }
            contentPanel.add(preview, BorderLayout.CENTER);
        } catch (Exception e) {
            contentPanel.add(messageArea("Cannot show this entry:\n" + e.getMessage()), BorderLayout.CENTER);
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ---------------------------------------------------------------------
    // Archive and image loading
    // ---------------------------------------------------------------------

    private RpEntityDump.RpArchive readArchive(Path path) throws IOException {
        Path key = path.toAbsolutePath().normalize();
        RpEntityDump.RpArchive cached = archiveCache.get(key);
        if (cached == null) {
            cached = RpEntityDump.RpArchive.read(path);
            archiveCache.put(key, cached);
        }
        return cached;
    }

    private int resolveImageResourceId(int imageResourceId) {
        if (archiveNum != null && (imageResourceId >>> 10) == 0) {
            return (archiveNum << 10) | (imageResourceId & 0x3ff);
        }
        return imageResourceId;
    }

    private BufferedImage loadImage(int resourceId) throws IOException {
        BufferedImage cached = imageCache.get(resourceId);
        if (cached != null) {
            return cached;
        }
        int arch = resourceId >>> 10;
        int entryIndex = resourceId & 0x3ff;
        if (arch <= 0) {
            throw new IOException("Invalid image resource id " + resourceId);
        }
        Path path = resourcesDir.resolve("RP" + arch + ".rp");
        RpEntityDump.RpArchive arch2 = readArchive(path);
        if (entryIndex >= arch2.entries.size()) {
            throw new IOException("Image entry " + entryIndex + " is out of range in " + path);
        }
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(arch2.entries.get(entryIndex)));
        if (image == null) {
            throw new IOException("Entry " + entryIndex + " of " + path + " is not a PNG image");
        }
        imageCache.put(resourceId, image);
        return image;
    }

    // ---------------------------------------------------------------------
    // Entry previews
    // ---------------------------------------------------------------------

    private JComponent createPngPreview(byte[] data) throws IOException {
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(data));
        if (image == null) {
            throw new IOException("Entry is not a readable PNG image");
        }
        return new ScaledImagePanel(image);
    }

    private JComponent createFramesPreview(int entryIndex, byte[] data) throws IOException {
        RpEntityDump.FramesData frames = RpEntityDump.parseFrames(data, entryIndex);
        int imageId = resolveImageResourceId(frames.imageResourceId);
        String loadError = null;
        BufferedImage sheet;
        try {
            sheet = loadImage(imageId);
        } catch (IOException e) {
            sheet = null;
            loadError = e.getMessage();
        }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JLabel frameLabel = new JLabel("Frame:");
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(0, 0, Math.max(0, frames.frames.size() - 1), 1));
        JLabel metrics = new JLabel();
        frameLabel.setLabelFor(spinner);
        top.add(frameLabel);
        top.add(spinner);
        top.add(metrics);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(top, BorderLayout.NORTH);
        if (sheet == null) {
            panel.add(messageArea("Cannot load the sprite sheet (resource " + imageId + "):\n"
                    + (loadError != null ? loadError : "unknown error")
                    + "\n\nFrames: " + frames.frames.size()), BorderLayout.CENTER);
            return panel;
        }

        SpriteSheetPanel sheetPanel = new SpriteSheetPanel(sheet, frames);
        Runnable update = () -> {
            if (frames.frames.isEmpty()) {
                sheetPanel.setSelectedFrame(-1);
                metrics.setText("0 frames");
                return;
            }
            int index = (Integer) spinner.getValue();
            sheetPanel.setSelectedFrame(index);
            short[] values = frames.frames.get(index);
            metrics.setText(String.format("source (%d, %d)  size %d x %d  offset (%d, %d)",
                    values[2] & 0xffff, values[3] & 0xffff,
                    values[4] & 0xffff, values[5] & 0xffff,
                    values[0], values[1]));
        };
        spinner.addChangeListener(e -> update.run());
        update.run();
        panel.add(sheetPanel, BorderLayout.CENTER);
        return panel;
    }

    private JComponent createStringsPreview(int entryIndex, byte[] data) throws IOException {
        List<String> strings = RpEntityDump.parseStrings(data, entryIndex);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < strings.size(); i++) {
            sb.append(i).append(": ").append(strings.get(i)).append('\n');
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        area.setCaretPosition(0);
        return new JScrollPane(area);
    }

    private JComponent createLevelPreview(byte[] data) throws IOException {
        RpEntityDump.LevelData level = RpEntityDump.parseLevel(data);
        JPanel panel = new JPanel(new BorderLayout());
        String info = "Entities: " + level.entities.size();
        if (level.tileSetImageResourceId >= 0) {
            info += "  \u00b7  Tile set image resource: " + level.tileSetImageResourceId;
        } else {
            info += "  \u00b7  No tile set image";
        }
        JLabel label = new JLabel(info);
        label.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        panel.add(label, BorderLayout.NORTH);
        if (level.tileSetImageResourceId >= 0) {
            try {
                panel.add(new ScaledImagePanel(loadImage(level.tileSetImageResourceId)), BorderLayout.CENTER);
            } catch (IOException e) {
                panel.add(messageArea("Cannot load the tile set image:\n" + e.getMessage()), BorderLayout.CENTER);
            }
        }
        return panel;
    }

    // ---------------------------------------------------------------------
    // Animation preview
    // ---------------------------------------------------------------------

    private JComponent createAnimationPreview(int entryIndex, byte[] data) throws IOException {
        RpEntityDump.AnimationData animation = RpEntityDump.parseAnimationData(data, entryIndex);
        if (frameSets.isEmpty()) {
            return messageArea("No sprite frames entry in this archive.\n\n"
                    + animation.sequences.size() + " sequences, "
                    + animation.drawFrames.size() + " draw frames, "
                    + animation.animationFrames.size() + " animation frames, "
                    + animation.pieces.size() + " pieces, "
                    + animation.hitboxes.size() + " hitboxes.");
        }
        AnimationPreview preview = new AnimationPreview(animation, frameSets);
        previewStopper = preview::stop;
        return preview;
    }

    private final class AnimationPreview extends JPanel {
        private final RpEntityDump.AnimationData animation;
        private final boolean sequencesMode;
        private final JComboBox<FrameSet> framesCombo = new JComboBox<>();
        private final JComboBox<SequenceItem> sequenceCombo = new JComboBox<>();
        private final JSpinner frameSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
        private final JToggleButton playButton = new JToggleButton("Play");
        private final JCheckBox hitboxCheck = new JCheckBox("Show hitboxes");
        private final JLabel statusLabel = new JLabel(" ");
        private final ScaledImagePanel imagePanel = new ScaledImagePanel((BufferedImage) null);
        private final Timer timer;

        private int frameIndex;
        private int loopsLeft;
        private boolean playing;
        private boolean updating;

        AnimationPreview(RpEntityDump.AnimationData animation, List<FrameSet> frameSets) {
            this.animation = animation;
            this.sequencesMode = !animation.sequences.isEmpty();
            setLayout(new BorderLayout());

            timer = new Timer(100, e -> advance());
            timer.setRepeats(false);

            for (FrameSet fs : frameSets) {
                framesCombo.addItem(fs);
            }
            int maxSpriteFrame = -1;
            for (RpEntityDump.FramePiece piece : animation.pieces) {
                maxSpriteFrame = Math.max(maxSpriteFrame, piece.spriteFrame);
            }
            FrameSet guess = null;
            for (FrameSet fs : frameSets) {
                if (fs.frames.frames.size() > maxSpriteFrame
                        && (guess == null || fs.frames.frames.size() < guess.frames.frames.size())) {
                    guess = fs;
                }
            }
            framesCombo.setSelectedItem(guess != null ? guess : frameSets.get(0));

            JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            row1.add(new JLabel("Frames:"));
            row1.add(framesCombo);
            if (sequencesMode) {
                for (int i = 0; i < animation.sequences.size(); i++) {
                    sequenceCombo.addItem(new SequenceItem(i, animation.sequences.get(i)));
                }
                sequenceCombo.setSelectedIndex(0);
                row1.add(new JLabel("Sequence:"));
                row1.add(sequenceCombo);
            } else {
                sequenceCombo.setEnabled(false);
                row1.add(new JLabel("No sequences"));
            }

            JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
            row2.add(new JLabel("Frame:"));
            row2.add(frameSpinner);
            row2.add(playButton);
            row2.add(hitboxCheck);

            JPanel header = new JPanel();
            header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
            row1.setAlignmentX(LEFT_ALIGNMENT);
            row2.setAlignmentX(LEFT_ALIGNMENT);
            statusLabel.setAlignmentX(LEFT_ALIGNMENT);
            statusLabel.setBorder(BorderFactory.createEmptyBorder(2, 8, 4, 8));
            header.add(row1);
            header.add(row2);
            header.add(statusLabel);

            add(header, BorderLayout.NORTH);
            add(imagePanel, BorderLayout.CENTER);

            framesCombo.addActionListener(e -> renderFrame());
            sequenceCombo.addActionListener(e -> onSequenceChanged());
            frameSpinner.addChangeListener(e -> {
                if (!updating) {
                    frameIndex = (Integer) frameSpinner.getValue();
                    renderFrame();
                    if (playing) {
                        scheduleNext();
                    }
                }
            });
            playButton.addActionListener(e -> onPlayButton());
            hitboxCheck.addActionListener(e -> renderFrame());

            onSequenceChanged();
        }

        void stop() {
            setPlaying(false);
            timer.stop();
        }

        private SequenceItem activeSequence() {
            Object item = sequenceCombo.getSelectedItem();
            return item instanceof SequenceItem ? (SequenceItem) item : null;
        }

        private int frameCount() {
            if (sequencesMode) {
                SequenceItem item = activeSequence();
                return item != null ? item.sequence.drawFrameCount : 0;
            }
            return animation.animationFrames.size();
        }

        private void onSequenceChanged() {
            stop();
            frameIndex = 0;
            if (sequencesMode) {
                SequenceItem item = activeSequence();
                playButton.setEnabled(item != null && item.sequence.drawFrameCount > 0
                        && item.sequence.loopCount != 0);
                statusLabel.setText(" ");
            } else {
                playButton.setEnabled(false);
            }
            updateSpinner();
            renderFrame();
        }

        private void updateSpinner() {
            updating = true;
            int count = frameCount();
            int max = Math.max(0, count - 1);
            if (frameIndex > max) {
                frameIndex = max;
            }
            frameSpinner.setModel(new SpinnerNumberModel(frameIndex, 0, max, 1));
            frameSpinner.setEnabled(count > 0);
            updating = false;
        }

        private void scheduleNext() {
            int duration = currentDuration();
            if (duration <= 0) {
                duration = 100;
            }
            timer.setInitialDelay(duration);
            timer.setDelay(duration);
            timer.start();
        }

        private int currentDuration() {
            if (!sequencesMode) {
                return 100;
            }
            SequenceItem item = activeSequence();
            if (item == null || frameIndex < 0 || frameIndex >= item.sequence.drawFrameCount) {
                return 100;
            }
            int dfIndex = item.sequence.drawFrameStart + frameIndex;
            if (dfIndex < 0 || dfIndex >= animation.drawFrames.size()) {
                return 100;
            }
            return animation.drawFrames.get(dfIndex).duration;
        }

        private void advance() {
            if (!playing) {
                return;
            }
            SequenceItem item = activeSequence();
            int count = frameCount();
            if (item == null || count <= 0) {
                setPlaying(false);
                return;
            }
            if (frameIndex + 1 < count) {
                frameIndex++;
            } else {
                int loop = item.sequence.loopCount;
                if (loop == -1) {
                    frameIndex = 0;
                } else if (loop <= 0) {
                    setPlaying(false);
                    return;
                } else {
                    loopsLeft--;
                    if (loopsLeft <= 0) {
                        setPlaying(false);
                        return;
                    }
                    frameIndex = 0;
                }
            }
            updating = true;
            frameSpinner.setValue(frameIndex);
            updating = false;
            renderFrame();
            scheduleNext();
        }

        private void onPlayButton() {
            if (playing) {
                setPlaying(false);
                return;
            }
            SequenceItem item = activeSequence();
            if (!sequencesMode || item == null || frameCount() <= 0) {
                setPlaying(false);
                return;
            }
            int loop = item.sequence.loopCount;
            if (loop == 0) {
                setPlaying(false);
                return;
            }
            if (frameIndex >= frameCount() - 1) {
                frameIndex = 0;
                updating = true;
                frameSpinner.setValue(frameIndex);
                updating = false;
                renderFrame();
            }
            loopsLeft = loop == -1 ? -1 : loop;
            setPlaying(true);
            scheduleNext();
        }

        private void setPlaying(boolean value) {
            playing = value;
            playButton.setSelected(value);
            playButton.setText(value ? "Pause" : "Play");
            if (!value) {
                timer.stop();
            }
        }

        private void renderFrame() {
            FrameSet fs = (FrameSet) framesCombo.getSelectedItem();
            RpEntityDump.FramesData spriteFrames = fs != null ? fs.frames : null;
            BufferedImage sheet = fs != null ? fs.sheet : null;
            int count = frameCount();
            if (count <= 0) {
                imagePanel.setImage(null);
                statusLabel.setText(sequencesMode ? "The sequence has no frames." : "No animation frames.");
                return;
            }
            if (frameIndex < 0 || frameIndex >= count) {
                frameIndex = 0;
            }

            int animationFrameIndex;
            RpEntityDump.DrawFrame drawFrame = null;
            if (sequencesMode) {
                SequenceItem item = activeSequence();
                if (item == null) {
                    imagePanel.setImage(null);
                    return;
                }
                int dfIndex = item.sequence.drawFrameStart + frameIndex;
                if (dfIndex < 0 || dfIndex >= animation.drawFrames.size()) {
                    imagePanel.setImage(null);
                    statusLabel.setText("Draw frame index out of range.");
                    return;
                }
                drawFrame = animation.drawFrames.get(dfIndex);
                animationFrameIndex = drawFrame.animationFrame;
            } else {
                animationFrameIndex = frameIndex;
            }
            if (animationFrameIndex < 0 || animationFrameIndex >= animation.animationFrames.size()) {
                imagePanel.setImage(null);
                statusLabel.setText("Animation frame index out of range: " + animationFrameIndex);
                return;
            }

            BufferedImage composite = renderComposite(animation, animationFrameIndex, spriteFrames, sheet,
                    hitboxCheck.isSelected());
            imagePanel.setImage(composite);

            StringBuilder status = new StringBuilder();
            if (sequencesMode && drawFrame != null) {
                SequenceItem item = activeSequence();
                status.append("frame ").append(frameIndex + 1).append('/').append(count);
                status.append("  \u00b7  animation frame ").append(animationFrameIndex);
                status.append("  \u00b7  duration ").append(Math.max(0, drawFrame.duration)).append(" ms");
                status.append("  \u00b7  offset (").append(drawFrame.offsetX).append(", ")
                        .append(drawFrame.offsetY).append(')');
                status.append("  \u00b7  flags ").append(drawFrame.flags);
                if (item != null) {
                    status.append("  \u00b7  loop ").append(loopText(item.sequence.loopCount));
                }
            } else {
                status.append("animation frame ").append(animationFrameIndex + 1)
                        .append('/').append(animation.animationFrames.size());
            }
            if (sheet == null) {
                status.append("  \u00b7  sprite sheet missing");
            }
            statusLabel.setText(status.toString());
        }
    }

    private static String loopText(int loop) {
        if (loop == -1) {
            return "repeat forever";
        }
        if (loop == 0) {
            return "does not animate";
        }
        if (loop == 1) {
            return "play once";
        }
        return "play " + loop + " times";
    }

    // ---------------------------------------------------------------------
    // Composite animation frame rendering
    // ---------------------------------------------------------------------

    private static BufferedImage renderComposite(RpEntityDump.AnimationData animation, int animationFrameIndex,
            RpEntityDump.FramesData spriteFrames, BufferedImage sheet, boolean showHitboxes) {
        RpEntityDump.AnimationFrame frame = animation.animationFrames.get(animationFrameIndex);
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;

        for (int i = 0; i < frame.pieceCount; i++) {
            int pieceIndex = frame.pieceStart + i;
            if (pieceIndex < 0 || pieceIndex >= animation.pieces.size()) {
                continue;
            }
            RpEntityDump.FramePiece piece = animation.pieces.get(pieceIndex);
            if (spriteFrames == null || piece.spriteFrame < 0
                    || piece.spriteFrame >= spriteFrames.frames.size()) {
                continue;
            }
            short[] values = spriteFrames.frames.get(piece.spriteFrame);
            int w = values[4] & 0xffff;
            int h = values[5] & 0xffff;
            if (w <= 0 || h <= 0) {
                continue;
            }
            int ox = values[0] + piece.offsetX;
            int oy = values[1] + piece.offsetY;
            int dx = pieceOffsetX(ox, oy, w, h, piece.transform);
            int dy = pieceOffsetY(ox, oy, w, h, piece.transform);
            int dw = pieceWidth(w, h, piece.transform);
            int dh = pieceHeight(w, h, piece.transform);
            minX = Math.min(minX, dx);
            minY = Math.min(minY, dy);
            maxX = Math.max(maxX, dx + dw);
            maxY = Math.max(maxY, dy + dh);
        }

        if (showHitboxes) {
            for (int i = 0; i < frame.hitboxCount; i++) {
                int hitboxIndex = frame.hitboxStart + i;
                if (hitboxIndex < 0 || hitboxIndex >= animation.hitboxes.size()) {
                    continue;
                }
                RpEntityDump.Hitbox box = animation.hitboxes.get(hitboxIndex);
                minX = Math.min(minX, box.x);
                minY = Math.min(minY, box.y);
                maxX = Math.max(maxX, box.x + box.width);
                maxY = Math.max(maxY, box.y + box.height);
            }
        }

        if (minX == Integer.MAX_VALUE) {
            return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        }

        int pad = 4;
        int width = Math.max(1, maxX - minX + pad * 2);
        int height = Math.max(1, maxY - minY + pad * 2);
        BufferedImage out = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        if (sheet != null) {
            for (int i = 0; i < frame.pieceCount; i++) {
                int pieceIndex = frame.pieceStart + i;
                if (pieceIndex < 0 || pieceIndex >= animation.pieces.size()) {
                    continue;
                }
                RpEntityDump.FramePiece piece = animation.pieces.get(pieceIndex);
                if (spriteFrames == null || piece.spriteFrame < 0
                        || piece.spriteFrame >= spriteFrames.frames.size()) {
                    continue;
                }
                short[] values = spriteFrames.frames.get(piece.spriteFrame);
                int w = values[4] & 0xffff;
                int h = values[5] & 0xffff;
                if (w <= 0 || h <= 0) {
                    continue;
                }
                int sx = values[2] & 0xffff;
                int sy = values[3] & 0xffff;
                int ox = values[0] + piece.offsetX;
                int oy = values[1] + piece.offsetY;
                int dx = pieceOffsetX(ox, oy, w, h, piece.transform) - minX + pad;
                int dy = pieceOffsetY(ox, oy, w, h, piece.transform) - minY + pad;
                drawRegionPixels(sheet, sx, sy, w, h, piece.transform, out, dx, dy);
            }
        }

        if (showHitboxes) {
            Graphics2D g = out.createGraphics();
            g.setColor(new Color(255, 64, 64, 220));
            for (int i = 0; i < frame.hitboxCount; i++) {
                int hitboxIndex = frame.hitboxStart + i;
                if (hitboxIndex < 0 || hitboxIndex >= animation.hitboxes.size()) {
                    continue;
                }
                RpEntityDump.Hitbox box = animation.hitboxes.get(hitboxIndex);
                g.drawRect(box.x - minX + pad, box.y - minY + pad, box.width, box.height);
            }
            g.dispose();
        }
        return out;
    }

    private static int pieceOffsetX(int ox, int oy, int w, int h, int transform) {
        if ((transform & 4) != 0) {
            return (transform & 1) == 0 ? oy : -(oy + h);
        }
        return (transform & 2) == 0 ? ox : -(ox + w);
    }

    private static int pieceOffsetY(int ox, int oy, int w, int h, int transform) {
        if ((transform & 4) != 0) {
            return (transform & 2) == 0 ? ox : -(ox + w);
        }
        return (transform & 1) == 0 ? oy : -(oy + h);
    }

    private static int pieceWidth(int w, int h, int transform) {
        return (transform & 4) == 0 ? w : h;
    }

    private static int pieceHeight(int w, int h, int transform) {
        return (transform & 4) == 0 ? h : w;
    }

    /**
     * Copies one sprite frame piece into a buffer with the MIDP transform,
     * using the same pixel mapping as AWTGraphics.drawRegion.
     */
    private static void drawRegionPixels(BufferedImage sheet, int sx, int sy, int w, int h,
            int transform, BufferedImage dest, int dx, int dy) {
        boolean quarterTurn = (transform & 4) != 0;
        int dw = quarterTurn ? h : w;
        int dh = quarterTurn ? w : h;
        int sheetW = sheet.getWidth();
        int sheetH = sheet.getHeight();
        int destW = dest.getWidth();
        int destH = dest.getHeight();
        for (int y = 0; y < dh; y++) {
            int ty = dy + y;
            if (ty < 0 || ty >= destH) {
                continue;
            }
            for (int x = 0; x < dw; x++) {
                int tx = dx + x;
                if (tx < 0 || tx >= destW) {
                    continue;
                }
                int px;
                int py;
                switch (transform) {
                    case 2:
                        px = w - 1 - x;
                        py = y;
                        break;
                    case 3:
                        px = w - 1 - x;
                        py = h - 1 - y;
                        break;
                    case 1:
                        px = x;
                        py = h - 1 - y;
                        break;
                    case 5:
                        px = y;
                        py = h - 1 - x;
                        break;
                    case 6:
                        px = w - 1 - y;
                        py = x;
                        break;
                    case 7:
                        px = w - 1 - y;
                        py = h - 1 - x;
                        break;
                    case 4:
                        px = y;
                        py = x;
                        break;
                    default:
                        px = x;
                        py = y;
                        break;
                }
                int ix = sx + px;
                int iy = sy + py;
                if (ix < 0 || ix >= sheetW || iy < 0 || iy >= sheetH) {
                    continue;
                }
                int argb = sheet.getRGB(ix, iy);
                if ((argb >>> 24) != 0) {
                    dest.setRGB(tx, ty, argb);
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // Small data classes and panels
    // ---------------------------------------------------------------------

    private static final class EntryItem {
        final int index;
        final Integer resourceId;
        final RpEntityDump.EntryInfo info;

        EntryItem(int index, Integer resourceId, RpEntityDump.EntryInfo info) {
            this.index = index;
            this.resourceId = resourceId;
            this.info = info;
        }
    }

    private static final class FrameSet {
        final int entryIndex;
        final RpEntityDump.FramesData frames;
        final BufferedImage sheet;

        FrameSet(int entryIndex, RpEntityDump.FramesData frames, BufferedImage sheet) {
            this.entryIndex = entryIndex;
            this.frames = frames;
            this.sheet = sheet;
        }

        @Override
        public String toString() {
            return "entry " + entryIndex + " \u00b7 " + frames.frames.size() + " frames";
        }
    }

    private static final class SequenceItem {
        final int index;
        final RpEntityDump.AnimationSequence sequence;

        SequenceItem(int index, RpEntityDump.AnimationSequence sequence) {
            this.index = index;
            this.sequence = sequence;
        }

        @Override
        public String toString() {
            return "sequence " + index + " \u00b7 " + sequence.drawFrameCount + " frames \u00b7 "
                    + loopText(sequence.loopCount);
        }
    }

    private static class ScaledImagePanel extends JPanel {
        private BufferedImage image;

        ScaledImagePanel(BufferedImage image) {
            this.image = image;
            setBackground(new Color(0x1e1e1e));
            setOpaque(true);
            setPreferredSize(new Dimension(480, 360));
        }

        void setImage(BufferedImage image) {
            this.image = image;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (image == null) {
                return;
            }
            int iw = image.getWidth();
            int ih = image.getHeight();
            if (iw <= 0 || ih <= 0) {
                return;
            }
            double scale = Math.min((getWidth() - 16) / (double) iw, (getHeight() - 16) / (double) ih);
            if (scale >= 1) {
                scale = Math.floor(scale);
            }
            if (scale > 8) {
                scale = 8;
            }
            if (scale <= 0) {
                scale = Math.min(getWidth() / (double) iw, getHeight() / (double) ih);
            }
            if (scale <= 0) {
                scale = 1;
            }
            int dw = Math.max(1, (int) Math.round(iw * scale));
            int dh = Math.max(1, (int) Math.round(ih * scale));
            int ox = (getWidth() - dw) / 2;
            int oy = (getHeight() - dh) / 2;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(image, ox, oy, dw, dh, null);
            paintOverlay(g2, scale, ox, oy);
            g2.dispose();
        }

        protected void paintOverlay(Graphics2D g, double scale, int ox, int oy) {
        }
    }

    private static final class SpriteSheetPanel extends ScaledImagePanel {
        private final RpEntityDump.FramesData frames;
        private int selectedFrame = -1;

        SpriteSheetPanel(BufferedImage sheet, RpEntityDump.FramesData frames) {
            super(sheet);
            this.frames = frames;
        }

        void setSelectedFrame(int index) {
            this.selectedFrame = index;
            repaint();
        }

        @Override
        protected void paintOverlay(Graphics2D g, double scale, int ox, int oy) {
            for (int i = 0; i < frames.frames.size(); i++) {
                if (i == selectedFrame) {
                    continue;
                }
                drawFrameBox(g, i, scale, ox, oy, new Color(255, 255, 0, 70), 1);
            }
            if (selectedFrame >= 0 && selectedFrame < frames.frames.size()) {
                drawFrameBox(g, selectedFrame, scale, ox, oy, new Color(0, 255, 255, 255), 2);
            }
        }

        private void drawFrameBox(Graphics2D g, int index, double scale, int ox, int oy,
                Color color, int strokeWidth) {
            short[] values = frames.frames.get(index);
            int sx = values[2] & 0xffff;
            int sy = values[3] & 0xffff;
            int w = values[4] & 0xffff;
            int h = values[5] & 0xffff;
            if (w <= 0 || h <= 0) {
                return;
            }
            g.setColor(color);
            g.setStroke(new java.awt.BasicStroke(strokeWidth));
            g.drawRect(ox + (int) Math.round(sx * scale), oy + (int) Math.round(sy * scale),
                    Math.max(1, (int) Math.round(w * scale)), Math.max(1, (int) Math.round(h * scale)));
        }
    }

    // ---------------------------------------------------------------------
    // Text helpers
    // ---------------------------------------------------------------------

    private static JComponent messageArea(String text) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        area.setCaretPosition(0);
        return new JScrollPane(area);
    }

    private static String hexDump(byte[] data, int max) {
        StringBuilder sb = new StringBuilder();
        int len = Math.min(data.length, max);
        for (int off = 0; off < len; off += 16) {
            sb.append(String.format("%04x: ", off));
            int lineEnd = Math.min(len, off + 16);
            for (int i = off; i < off + 16; i++) {
                if (i < lineEnd) {
                    sb.append(String.format("%02x ", data[i] & 0xff));
                } else {
                    sb.append("   ");
                }
            }
            sb.append(' ');
            for (int i = off; i < lineEnd; i++) {
                int c = data[i] & 0xff;
                sb.append(c >= 32 && c < 127 ? (char) c : '.');
            }
            sb.append('\n');
        }
        if (data.length > max) {
            sb.append("...\n");
        }
        return sb.toString();
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
