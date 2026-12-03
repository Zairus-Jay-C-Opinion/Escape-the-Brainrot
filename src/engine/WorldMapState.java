package engine;

import battle.BombardiroCrocodilo;
import battle.Boss;
import battle.Boss67;
import battle.ChimpanziniBananini;
import battle.LiriliLarila;
import battle.TralaleroTralala;
import battle.TungTungTungSahur;
import engine.InputHandler.Action;
import exception.AssetLoadException;
import exception.LevelLoadException;
import exception.SaveDataException;
import systems.SaveManager;
import ui.Hud;
import ui.UiTheme;
import world.TileMap;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** CRT TV-wall level select screen ("Select a channel."). Owner: Zrs. */
public class WorldMapState extends GameState {

    private static final class Channel {
        final String name;
        final Boss boss;
        final String mapPath;
        final TileMap.Theme theme;
        final Rectangle screen;
        final int requiresIndex;
        final boolean isFinal;
        final BufferedImage sprite;
        final BufferedImage silhouette;

        Channel(String name, Boss boss, String mapPath, TileMap.Theme theme,
                Rectangle screen, int requiresIndex, boolean isFinal) {
            this.name = name;
            this.boss = boss;
            this.mapPath = mapPath;
            this.theme = theme;
            this.screen = screen;
            this.requiresIndex = requiresIndex;
            this.isFinal = isFinal;
            this.sprite = loadSprite(boss != null ? boss.getSpritePath() : null);
            this.silhouette = makeSilhouette(this.sprite);
        }
    }

    private static final Color BG_COLOR = new Color(10, 12, 18);
    private static final Color SCREEN_STATIC_BG = new Color(16, 26, 30);
    private static final Color SCREEN_UNLOCKED_BG = new Color(18, 34, 42);
    private static final Color SCREEN_CLEARED_BG = new Color(16, 36, 24);
    private static final Color SELECT_GLOW = new Color(235, 220, 140);
    private static final Color FINAL_CRIMSON = new Color(220, 40, 55);
    private static final Font LABEL_FONT = new Font(Font.MONOSPACED, Font.BOLD, 10);
    private static final Rectangle MENU_BTN = new Rectangle(520, 10, 82, 28);

    private final BufferedImage background;
    private final List<Channel> channels = new ArrayList<>();
    private final List<Boss> bosses = new ArrayList<>();
    private final Hud hud;
    private final ScreenEffect vhs = new ScreenEffect(GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, 0.35f, false);
    private final Random random = new Random();

    private int selected = 0;
    private int tick = 0;
    private String statusText = "Select a channel.";
    private boolean menuOpen = false;
    private int menuSelection = 0;
    private int lastMouseX = -1;
    private int lastMouseY = -1;
    private Sound tvStaticSound;

    public WorldMapState(StateManager manager) {
        this(manager, 0);
    }

    public WorldMapState(StateManager manager, int defeatedCount) {
        super(manager);
        this.background = loadSprite("/sprites/ui/world_map.jpeg");

        // Screen rectangles aligned to the 6 boss TVs in world_map.jpeg (768x576).
        channels.add(new Channel("CHIMPANZINI BANANINI", new ChimpanziniBananini(),
                "/maps/map_chimpanzini.csv", TileMap.Theme.PAVEMENT, new Rectangle(164, 116, 96, 80), -1, false));
        channels.add(new Channel("BOMBARDIRO CROCODILO", new BombardiroCrocodilo(),
                "/maps/map_bombardiro.csv", TileMap.Theme.GRASS, new Rectangle(514, 104, 130, 96), 0, false));
        channels.add(new Channel("TRALALERO TRALALA", new TralaleroTralala(),
                "/maps/map_tralalero.csv", TileMap.Theme.WATER, new Rectangle(16, 336, 112, 88), 1, false));
        channels.add(new Channel("LIRILI LARILA", new LiriliLarila(),
                "/maps/map_lirili.csv", TileMap.Theme.LIBRARY, new Rectangle(180, 344, 104, 82), 2, false));
        channels.add(new Channel("TUNG TUNG TUNG SAHUR", new TungTungTungSahur(),
                "/maps/map_tung.csv", TileMap.Theme.CORRUPTED, new Rectangle(508, 324, 132, 102), 3, false));
        channels.add(new Channel("67", new Boss67(),
                "/maps/map_67.csv", TileMap.Theme.FINAL, new Rectangle(298, 38, 170, 134), 4, true));

        for (int i = 0; i < channels.size(); i++) {
            Channel c = channels.get(i);
            if (c.boss != null) {
                if (i < defeatedCount) {
                    c.boss.takeDamage(c.boss.getMaxHp());
                }
                bosses.add(c.boss);
            }
        }
        this.hud = new Hud(manager.getGauge(), bosses);
    }

    private int countDefeated() {
        int count = 0;
        for (Boss b : bosses) {
            if (b.isDefeated()) {
                count++;
            }
        }
        return count;
    }

    private void saveProgress() {
        try {
            new SaveManager().saveCheckpoint("world_map", 1, 1, manager.getGauge(),
                    manager.getRebirthManager().getRebirthCount(), countDefeated());
        } catch (SaveDataException e) {
            statusText = "Save failed: " + e.getMessage();
        }
    }

    private static BufferedImage loadSprite(String path) {
        if (path == null) {
            return null;
        }
        try {
            return AssetManager.getImage(path);
        } catch (AssetLoadException e) {
            return null;
        }
    }

    private static BufferedImage makeSilhouette(BufferedImage src) {
        if (src == null) {
            return null;
        }
        BufferedImage copy = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(new Color(8, 12, 16, 235));
        g.fillRect(0, 0, src.getWidth(), src.getHeight());
        g.dispose();
        return copy;
    }

    private boolean isUnlocked(Channel c) {
        if (c.boss == null) {
            return false;
        }
        if (c.requiresIndex < 0) {
            return true;
        }
        Boss prereq = channels.get(c.requiresIndex).boss;
        return prereq != null && prereq.isDefeated();
    }

    @Override
    public void onEnter() {
        Sound.playBgm("/sounds/bgm_tv_wall.wav");
        startTvStaticIfNeeded();
    }

    @Override
    public void onExit() {
        stopTvStatic();
    }

    private void startTvStaticIfNeeded() {
        stopTvStatic();
        if (!isFinalBossDefeated()) {
            tvStaticSound = new Sound("/sounds/tv_static.wav");
            tvStaticSound.setVolume(-14.0f);
            tvStaticSound.loop();
        }
    }

    private void stopTvStatic() {
        if (tvStaticSound != null) {
            tvStaticSound.close();
            tvStaticSound = null;
        }
    }

    private boolean isFinalBossDefeated() {
        for (Channel c : channels) {
            if (c.isFinal && c.boss != null && c.boss.isDefeated()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void update() {
        tick++;
        hud.update();
        vhs.update();
        InputHandler input = manager.getInput();
        MouseInput mouse = manager.getMouse();

        int mx = mouse.getX();
        int my = mouse.getY();
        boolean mouseMoved = mx != lastMouseX || my != lastMouseY;
        lastMouseX = mx;
        lastMouseY = my;

        if (mouse.wasClicked() && MENU_BTN.contains(mx, my)) {
            Sound.playSfx("/sounds/click.wav");
            menuOpen = !menuOpen;
            return;
        }

        if (menuOpen) {
            if (input.wasPressed(Action.UP)) {
                menuSelection = (menuSelection + 2) % 3;
                Sound.playSfx("/sounds/click.wav");
            } else if (input.wasPressed(Action.DOWN)) {
                menuSelection = (menuSelection + 1) % 3;
                Sound.playSfx("/sounds/click.wav");
            } else if (input.wasPressed(Action.CONFIRM)) {
                activateMenuOption();
                return;
            }
            for (int i = 0; i < 3; i++) {
                Rectangle opt = new Rectangle(260, 250 + i * 38, 248, 30);
                if (opt.contains(mx, my)) {
                    if (mouseMoved) {
                        menuSelection = i;
                    }
                    if (mouse.wasClicked()) {
                        menuSelection = i;
                        activateMenuOption();
                        return;
                    }
                }
            }
            return;
        }

        if (input.wasPressed(Action.LEFT) || input.wasPressed(Action.UP)) {
            selected = (selected - 1 + channels.size()) % channels.size();
            statusText = "Select a channel.";
            Sound.playSfx("/sounds/click.wav");
        } else if (input.wasPressed(Action.RIGHT) || input.wasPressed(Action.DOWN)) {
            selected = (selected + 1) % channels.size();
            statusText = "Select a channel.";
            Sound.playSfx("/sounds/click.wav");
        }

        for (int i = 0; i < channels.size(); i++) {
            if (channels.get(i).screen.contains(mx, my)) {
                if (mouseMoved) {
                    selected = i;
                }
                if (mouse.wasClicked()) {
                    selected = i;
                    activateSelected();
                }
            }
        }

        if (input.wasPressed(Action.CONFIRM)) {
            activateSelected();
        }
    }

    private void activateMenuOption() {
        Sound.playSfx("/sounds/click.wav");
        switch (menuSelection) {
            case 0 -> menuOpen = false;
            case 1 -> {
                boolean mutedNow = Sound.toggleMute();
                if (tvStaticSound != null) {
                    if (mutedNow) {
                        tvStaticSound.stop();
                    } else {
                        tvStaticSound.loop();
                    }
                }
            }
            case 2 -> {
                saveProgress();
                menuOpen = false;
                manager.setState(new TitleState(manager));
            }
            default -> { }
        }
    }

    private void activateSelected() {
        Channel c = channels.get(selected);
        if (c.boss != null && c.boss.isDefeated()) {
            statusText = c.name + " is already CLEARED.";
            Sound.playSfx("/sounds/wrong.wav");
        } else if (!isUnlocked(c)) {
            statusText = "NO SIGNAL — Channel locked.";
            Sound.playSfx("/sounds/wrong.wav");
        } else {
            Sound.playSfx("/sounds/click.wav");
            try {
                manager.setState(new OverworldState(manager, this, c.mapPath, c.theme, c.boss, bosses));
            } catch (LevelLoadException e) {
                statusText = "Failed to load level: " + e.getMessage();
            }
        }
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D scene = vhs.beginScene();
        if (background != null) {
            scene.drawImage(background, 0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, null);
        } else {
            scene.setColor(BG_COLOR);
            scene.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        }

        for (int i = 0; i < channels.size(); i++) {
            drawChannelTv(scene, channels.get(i), i == selected, i);
        }

        scene.setFont(UiTheme.MONO_MEDIUM);
        UiTheme.centeredText(scene, statusText, GamePanel.SCREEN_WIDTH / 2,
                GamePanel.SCREEN_HEIGHT - 16, UiTheme.CREAM);

        hud.draw(scene);
        hud.drawToolSlots(scene, manager.getBackpack(), manager.getAiAssistant(),
                manager.getRebirthManager().getRebirthCount(), "");
        drawMenuButton(scene);
        if (menuOpen) {
            drawMenuOverlay(scene);
        }
        vhs.present(g);
    }

    private void drawMenuButton(Graphics2D g) {
        UiTheme.panel(g, MENU_BTN.x, MENU_BTN.y, MENU_BTN.width, MENU_BTN.height,
                new Color(14, 18, 30, 220), UiTheme.TEAL);
        g.setFont(UiTheme.MONO_BOLD_SMALL);
        UiTheme.centeredText(g, "MENU", MENU_BTN.x + MENU_BTN.width / 2, MENU_BTN.y + 19, UiTheme.CREAM);
    }

    private void drawMenuOverlay(Graphics2D g) {
        g.setColor(new Color(6, 8, 14, 195));
        g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

        int bx = 194;
        int by = 158;
        int bw = 380;
        int bh = 250;
        UiTheme.panel(g, bx, by, bw, bh, new Color(18, 22, 34), UiTheme.TEAL);

        int cx = GamePanel.SCREEN_WIDTH / 2;
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        UiTheme.centeredText(g, "SETTINGS & SAVE", cx, by + 44, UiTheme.CREAM);

        String[] opts = {
                "Resume",
                Sound.isMuted() ? "Audio: MUTED" : "Audio: ON",
                "Save & Quit to Title"
        };
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
        for (int i = 0; i < opts.length; i++) {
            boolean sel = (i == menuSelection);
            String label = (sel ? "> " : "") + opts[i];
            UiTheme.centeredText(g, label, cx, 270 + i * 38, sel ? SELECT_GLOW : Color.LIGHT_GRAY);
        }
    }

    private void drawChannelTv(Graphics2D g, Channel c, boolean isSelected, int index) {
        Rectangle r = c.screen;
        boolean defeated = c.boss != null && c.boss.isDefeated();
        boolean unlocked = isUnlocked(c);

        // Screen background
        if (defeated) {
            g.setColor(SCREEN_CLEARED_BG);
        } else if (unlocked) {
            g.setColor(c.isFinal ? new Color(46, 10, 16) : SCREEN_UNLOCKED_BG);
        } else {
            g.setColor(SCREEN_STATIC_BG);
        }
        g.fillRect(r.x, r.y, r.width, r.height);

        if (defeated) {
            drawFitted(g, c.sprite, r, 6);
            g.setFont(LABEL_FONT);
            UiTheme.centeredText(g, "CLEARED", r.x + r.width / 2, r.y + r.height - 6, new Color(160, 255, 175));
        } else if (unlocked) {
            drawStaticLines(g, r, c.isFinal ? 10 : 5, c.isFinal ? new Color(255, 70, 90, 60) : new Color(150, 210, 220, 45));
            drawFitted(g, c.silhouette, r, 6);
            if (c.isFinal) {
                float pulse = (float) (0.5 + 0.5 * Math.sin(tick * 0.1));
                g.setColor(new Color(220, 40, 55, Math.round(50 + 70 * pulse)));
                g.drawRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4);
            }
        } else {
            // Stuttering NO SIGNAL static
            drawStaticLines(g, r, 14, new Color(180, 215, 220, 65));
            if ((tick / 6 + index) % 5 != 0) {
                g.setFont(UiTheme.MONO_BOLD_SMALL);
                Color sigColor = c.isFinal ? new Color(220, 120, 130) : new Color(170, 200, 205);
                UiTheme.centeredText(g, "NO SIGNAL", r.x + r.width / 2, r.y + r.height / 2 + 4, sigColor);
            }
        }

        // Selection highlight around the TV screen
        if (isSelected) {
            g.setStroke(new BasicStroke(2.5f));
            g.setColor(c.isFinal && unlocked ? FINAL_CRIMSON : SELECT_GLOW);
            g.drawRect(r.x - 2, r.y - 2, r.width + 4, r.height + 4);
            g.setStroke(new BasicStroke(1f));
        }

        // Nameplate below the TV: "???" until defeated, then the boss's real name.
        String displayName = defeated ? c.name : "???";
        int plateY = r.y + r.height + 10;
        int plateW = Math.max(r.width + 24, 96);
        int plateX = r.x + r.width / 2 - plateW / 2;
        g.setColor(new Color(10, 12, 18, 230));
        g.fillRect(plateX, plateY, plateW, 18);
        g.setFont(LABEL_FONT);
        UiTheme.centeredText(g, displayName, r.x + r.width / 2, plateY + 13,
                isSelected ? SELECT_GLOW : UiTheme.CREAM);
    }

    private void drawStaticLines(Graphics2D g, Rectangle r, int count, Color color) {
        g.setColor(color);
        for (int i = 0; i < count; i++) {
            int ly = r.y + random.nextInt(Math.max(1, r.height));
            int lw = Math.max(8, random.nextInt(Math.max(9, r.width)));
            int lx = r.x + random.nextInt(Math.max(1, r.width - lw + 1));
            g.fillRect(lx, ly, lw, 2);
        }
    }

    private static void drawFitted(Graphics2D g, BufferedImage img, Rectangle r, int pad) {
        if (img == null) {
            return;
        }
        int maxW = r.width - pad * 2;
        int maxH = r.height - pad * 2;
        double scale = Math.min((double) maxW / img.getWidth(), (double) maxH / img.getHeight());
        int w = (int) Math.round(img.getWidth() * scale);
        int h = (int) Math.round(img.getHeight() * scale);
        int x = r.x + (r.width - w) / 2;
        int y = r.y + (r.height - h) / 2;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(img, x, y, w, h, null);
    }
}
