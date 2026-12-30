import bioshock.game.BioShockMIDlet;
import bioshock.game.GameCanvas;
import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import javax.microedition.lcdui.AWTGraphics;
import javax.microedition.lcdui.Display;

/**
 * The desktop window and all input for the game.
 *
 * The game draws on a BufferedImage. This window only copies that image, so
 * all game drawing stays on the game thread. Keys go to the game as MIDP key
 * codes and mouse clicks as touch events, both on the Swing thread.
 */
public class GameWindow {

    /**
     * Game surface size. The game picks 640x360 when the panel is not 360x640.
     */
    private static final int GAME_WIDTH = 640;
    private static final int GAME_HEIGHT = 360;

    private final JFrame frame;
    private final JPanel panel;
    private final BufferedImage screen;
    private final AWTGraphics midpGraphics;
    private boolean paintErrorShown;

    /**
     * Guards the screen image. The game thread draws into it and the Swing
     * thread copies it to the window. One lock means the window never shows a
     * half-drawn frame.
     */
    private final Object frameLock = new Object();

    /**
     * The game clears the direction key at the end of each drawn frame and
     * expects a new keyPressed while the key is held (a phone sends one from
     * its event thread). We send it again right after each frame, so the next
     * game tick sees the held arrow again and the character keeps walking.
     */
    private final java.util.Set<Integer> heldArrows =
            java.util.Collections.synchronizedSet(new java.util.HashSet<Integer>());

    /**
     * Builds the hidden window, the game image and the drawing surface.
     */
    public GameWindow() {
        screen = new BufferedImage(GAME_WIDTH, GAME_HEIGHT, BufferedImage.TYPE_INT_RGB);

        Graphics2D screenGraphics = screen.createGraphics();
        screenGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        midpGraphics = new AWTGraphics(screenGraphics);

        panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                synchronized (frameLock) {
                    g.drawImage(screen, 0, 0, getWidth(), getHeight(), null);
                }
            }
        };
        panel.setBackground(Color.BLACK);
        panel.setPreferredSize(new Dimension(GAME_WIDTH, GAME_HEIGHT));
        panel.setFocusable(true);

        frame = new JFrame("BioShock 2D");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Creates the game, shows it in the window and starts its paint loop.
     */
    public void show() {
        BioShockMIDlet midlet = new BioShockMIDlet();
        final GameCanvas game = new GameCanvas(midlet);
        Display.getDisplay(midlet).setCurrent(game);

        // Keys go to the game as MIDP key codes, on the EDT.
        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int key = toMidpKey(e.getKeyCode());
                if (key != 0) {
                    e.consume();
                    if (isArrowKey(key)) {
                        heldArrows.add(key);
                    }
                    try {
                        game.keyPressed(key);
                    } catch (RuntimeException ex) {
                        ex.printStackTrace();
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int key = toMidpKey(e.getKeyCode());
                if (key != 0) {
                    e.consume();
                    heldArrows.remove(key);
                    try {
                        game.keyReleased(key);
                    } catch (RuntimeException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });
        // Forget held keys when the window loses focus, so keys do not stick.
        panel.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                heldArrows.clear();
            }
        });

        // Mouse clicks become touch events: the game uses them for the
        // on-screen D-pad, the "Tap to collect" hint box, buttons and menus.
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                try {
                    game.pointerPressed(toGameX(e), toGameY(e));
                } catch (RuntimeException ex) {
                    ex.printStackTrace();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                try {
                    game.pointerReleased(toGameX(e), toGameY(e));
                } catch (RuntimeException ex) {
                    ex.printStackTrace();
                }
            }
        });
        panel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                try {
                    game.pointerDragged(toGameX(e), toGameY(e));
                } catch (RuntimeException ex) {
                    ex.printStackTrace();
                }
            }
        });
        panel.requestFocusInWindow();

        // The game calls repaint() on its own thread. Draw one frame here, then
        // ask Swing to copy it to the window.
        game.setRepaintHandler(() -> {
            synchronized (frameLock) {
                try {
                    game.paint(midpGraphics);
                } catch (RuntimeException e) {
                    if (!paintErrorShown) {
                        paintErrorShown = true;
                        e.printStackTrace();
                    }
                }
            }
            // The game cleared its direction key during the draw. Send the
            // held arrows again so the next tick still sees them.
            for (Integer key : heldArrows.toArray(new Integer[0])) {
                try {
                    game.keyPressed(key);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                }
            }
            panel.repaint();
        });

        panel.repaint();
    }

    /** The arrow keys need a fresh press each frame for walking in the game. */
    private static boolean isArrowKey(int midpKey) {
        return midpKey >= -4 && midpKey <= -1;
    }

    /** Mouse X in game pixels (0..GAME_WIDTH-1), scaled from the panel. */
    private int toGameX(MouseEvent e) {
        int w = Math.max(1, panel.getWidth());
        return Math.min(GAME_WIDTH - 1, e.getX() * GAME_WIDTH / w);
    }

    /** Mouse Y in game pixels (0..GAME_HEIGHT-1), scaled from the panel. */
    private int toGameY(MouseEvent e) {
        int h = Math.max(1, panel.getHeight());
        return Math.min(GAME_HEIGHT - 1, e.getY() * GAME_HEIGHT / h);
    }

    /**
     * AWT key code to MIDP key code. The game reads these codes, then maps them
     * to its own actions. 0 means the key is not used.
     */
    private static int toMidpKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
                return -1;
            case KeyEvent.VK_DOWN:
                return -2;
            case KeyEvent.VK_LEFT:
                return -3;
            case KeyEvent.VK_RIGHT:
                return -4;
            case KeyEvent.VK_ENTER:
            case KeyEvent.VK_SPACE:
                return -5;
            case KeyEvent.VK_ESCAPE:
                // Right phone soft key: SKIP a cutscene, BACK out of the map,
                // open the pause menu in play.
                return -7;
            case KeyEvent.VK_F1:
                // Left phone soft key: open the map in play, select in menus.
                return -6;
            case KeyEvent.VK_BACK_SPACE:
            case KeyEvent.VK_DELETE:
                return -8;
            case KeyEvent.VK_0:
                return 48;
            case KeyEvent.VK_1:
                return 49;
            case KeyEvent.VK_2:
                return 50;
            case KeyEvent.VK_3:
                return 51;
            case KeyEvent.VK_4:
                return 52;
            case KeyEvent.VK_5:
                return 53;
            case KeyEvent.VK_6:
                return 54;
            case KeyEvent.VK_7:
                return 55;
            case KeyEvent.VK_8:
                return 56;
            case KeyEvent.VK_9:
                return 57;
            case KeyEvent.VK_ASTERISK:
                return 42;
            default:
                return 0;
        }
    }

    /** Closes the window. */
    public void shutdown() {
        frame.dispose();
    }
}
