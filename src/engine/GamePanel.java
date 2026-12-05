package engine;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** The game window's drawing surface and the 60-updates-per-second game loop. Owner: Zrs. */
public class GamePanel extends JPanel implements Runnable {

    public static final int TILE_SIZE = 16;       // size of a tile in the art, in pixels
    public static final int SCALE = 3;            // everything is drawn 3x bigger
    public static final int SCALED_TILE_SIZE = TILE_SIZE * SCALE; // 48 pixels on screen
    public static final int SCREEN_COLUMNS = 16;
    public static final int SCREEN_ROWS = 12;
    public static final int SCREEN_WIDTH = SCREEN_COLUMNS * SCALED_TILE_SIZE;  // 768
    public static final int SCREEN_HEIGHT = SCREEN_ROWS * SCALED_TILE_SIZE;    // 576

    private static final int UPDATES_PER_SECOND = 60;
    private static final int UPDATES_PER_RENDER = 2; // 60 Hz logic/input, 30 FPS painting so screen recorders don't contend
    // Use VALUE_INTERPOLATION_NEAREST_NEIGHBOR for sharp pixels or BICUBIC for the smoothest (slowest) look.
    public static final Object SCALING_QUALITY = RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;

    private final InputHandler input = new InputHandler();
    private final MouseInput mouse = new MouseInput();
    private final StateManager stateManager = new StateManager(input, mouse);
    private Thread gameThread;
    private volatile boolean running;

    public GamePanel() {
        setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true); // needed to receive key events
        addKeyListener(input);
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
        stateManager.setState(new TitleState(stateManager));
    }

    /** Starts the game loop on its own thread so the window stays responsive. */
    public void start() {
        running = true;
        gameThread = new Thread(this, "game-loop");
        gameThread.setDaemon(true);
        gameThread.start();
    }

    /**
     * Fixed-timestep loop: measure how much time passed, run one update for every 1/60 s owed,
     * then repaint. This keeps game speed the same on slow and fast laptops.
     */
    @Override
    public void run() {
        final double nanosPerUpdate = 1_000_000_000.0 / UPDATES_PER_SECOND;
        long lastTime = System.nanoTime();
        double owedUpdates = 0;
        int renderTickCounter = 0;

        while (running) {
            long now = System.nanoTime();
            owedUpdates = Math.min(owedUpdates + (now - lastTime) / nanosPerUpdate, 4.0);
            lastTime = now;

            boolean updated = false;
            while (owedUpdates >= 1) {
                stateManager.update();
                input.endFrame();
                mouse.endFrame();
                owedUpdates--;
                renderTickCounter++;
                updated = true;
            }
            if (updated && renderTickCounter >= UPDATES_PER_RENDER) {
                renderTickCounter = 0;
                repaint();
            }

            long remainingNanos = (long) ((1.0 - owedUpdates) * nanosPerUpdate);
            long sleepMillis = Math.max(1L, Math.min(12L, remainingNanos / 1_000_000L));
            try {
                Thread.sleep(sleepMillis); // yield until next 60 FPS tick instead of spinning repaints
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // clears the window to black, which becomes the bars around the picture

        ViewTransform view = ViewTransform.fit(getWidth(), getHeight(), SCREEN_WIDTH, SCREEN_HEIGHT);
        mouse.setView(view);
        Graphics2D sub = (Graphics2D) g.create();
        sub.translate(view.getOffsetX(), view.getOffsetY());
        sub.scale((double) view.getDrawWidth() / SCREEN_WIDTH, (double) view.getDrawHeight() / SCREEN_HEIGHT);
        sub.clipRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        sub.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        sub.setRenderingHint(RenderingHints.KEY_INTERPOLATION, SCALING_QUALITY);
        sub.setColor(Color.BLACK);
        sub.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        stateManager.draw(sub);
        sub.dispose();
    }
}
