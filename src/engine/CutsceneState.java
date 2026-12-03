package engine;

import engine.InputHandler.Action;
import exception.AssetLoadException;
import ui.DialogueBox;
import ui.UiTheme;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.metadata.IIOMetadataNode;
import javax.imageio.stream.ImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Skippable cinematic Intro (New Game -> WorldMapState) and Outro (Boss67 -> ReportState).
 */
public class CutsceneState extends GameState {

    public enum Mode {
        INTRO,
        OUTRO
    }

    private record ReelMeta(String handle, String caption, String gifPath, String wavPath, Color accent) { }

    private record GifFrame(BufferedImage image, int delayTicks) { }

    private static final List<ReelMeta> REELS = List.of(
            new ReelMeta("@chimpanzini.bananini", "CHIMPANZINI BANANINI!!",
                    "/sprites/ui/cutscene/reel_1.gif", "/sounds/reel_1.wav", new Color(245, 210, 75)),
            new ReelMeta("@bombardiro.daily", "BOMBARDIRO CROCODILO",
                    "/sprites/ui/cutscene/reel_2.gif", "/sounds/reel_2.wav", new Color(135, 220, 120)),
            new ReelMeta("@tralalero.reels", "TRALALERO TRALALA",
                    "/sprites/ui/cutscene/reel_3.gif", "/sounds/reel_3.wav", new Color(95, 200, 255)),
            new ReelMeta("@lirili.vibes", "LIRILI LARILA",
                    "/sprites/ui/cutscene/reel_4.gif", "/sounds/reel_4.wav", new Color(215, 145, 255)),
            new ReelMeta("@tung.sahur", "TUNG TUNG TUNG SAHUR",
                    "/sprites/ui/cutscene/reel_5.gif", "/sounds/reel_5.wav", new Color(255, 160, 85)),
            new ReelMeta("@67.exe", "67 — DO NOT BLINK",
                    "/sprites/ui/cutscene/reel_6.gif", "/sounds/reel_6.wav", new Color(255, 70, 95))
    );

    private static final List<String> VHS_LINES = List.of(
            "You have scrolled too far...",
            "Your focus is slipping.",
            "The feed has claimed your mind.",
            "Six channels block your escape.",
            "Clear them all... or stay trapped forever."
    );

    private static final Rectangle SKIP_BTN = new Rectangle(678, 12, 76, 26);
    private static final Rectangle SCROLL_BTN = new Rectangle(492, 246, 156, 40);
    private static final RoundRectangle2D PHONE_SCREEN = new RoundRectangle2D.Double(311, 130, 148, 318, 16, 16);

    private final Mode mode;
    private final DialogueBox dialogue = new DialogueBox();
    private final ScreenEffect vhs = new ScreenEffect(GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, 0.30f, false);

    private final BufferedImage roomLightImg;
    private final BufferedImage roomDoomImg;
    private final BufferedImage phoneBgImg;
    private final BufferedImage tvWallImg;
    private final BufferedImage tiredPortrait;
    private final BufferedImage morningImg;

    private int step = 0;
    private int stepTicks = 0;
    private int totalTicks = 0;

    // Blank VHS typed-lines state (step 3).
    private int vhsLineIndex = 0;
    private double vhsChars = 0;

    // Active brainrot reel playback state.
    private int reelIndex = 0;
    private List<GifFrame> activeFrames = List.of();
    private int frameIndex = 0;
    private int frameTicks = 0;
    private boolean reelFinished = false;
    private Sound activeReelSound;

    public CutsceneState(StateManager manager, Mode mode) {
        super(manager);
        this.mode = mode;
        this.roomLightImg = loadImage("/sprites/ui/cutscene/intro_room_light.jpeg");
        this.roomDoomImg = loadImage("/sprites/ui/cutscene/intro_room_doom.jpeg");
        this.phoneBgImg = loadImage("/sprites/ui/cutscene/intro_phone_bg.jpeg");
        this.tvWallImg = loadImage("/sprites/ui/world_map.jpeg");
        this.tiredPortrait = keyOutDarkBackground(loadImage("/sprites/ui/cutscene/tired_player.jpeg"));
        this.morningImg = loadImage("/sprites/ui/cutscene/outro_morning.jpeg");
        enterStep(0);
    }

    private static BufferedImage loadImage(String path) {
        try {
            return AssetManager.getImage(path);
        } catch (AssetLoadException e) {
            return null;
        }
    }

    private static BufferedImage keyOutDarkBackground(BufferedImage src) {
        if (src == null) {
            return null;
        }
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();

        // Flood-fill only from outer border so dark hair, glasses, and shirt stay 100% solid.
        int bgRgb = src.getRGB(0, 0);
        int bgR = (bgRgb >> 16) & 0xFF;
        int bgG = (bgRgb >> 8) & 0xFF;
        int bgB = bgRgb & 0xFF;

        boolean[] visited = new boolean[w * h];
        int[] queue = new int[w * h];
        int head = 0;
        int tail = 0;

        for (int x = 0; x < w; x++) {
            queue[tail++] = x;
            visited[x] = true;
        }
        for (int y = 0; y < h; y++) {
            int left = y * w;
            int right = y * w + (w - 1);
            if (!visited[left]) {
                queue[tail++] = left;
                visited[left] = true;
            }
            if (!visited[right]) {
                queue[tail++] = right;
                visited[right] = true;
            }
        }

        while (head < tail) {
            int idx = queue[head++];
            int x = idx % w;
            int y = idx / w;
            int rgb = src.getRGB(x, y);
            int r = (rgb >> 16) & 0xFF;
            int gr = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            int diff = Math.abs(r - bgR) + Math.abs(gr - bgG) + Math.abs(b - bgB);
            if (diff > 12) {
                continue;
            }
            out.setRGB(x, y, 0x00000000);

            if (x > 0 && !visited[idx - 1]) {
                visited[idx - 1] = true;
                queue[tail++] = idx - 1;
            }
            if (x + 1 < w && !visited[idx + 1]) {
                visited[idx + 1] = true;
                queue[tail++] = idx + 1;
            }
            if (y > 0 && !visited[idx - w]) {
                visited[idx - w] = true;
                queue[tail++] = idx - w;
            }
            if (y + 1 < h && !visited[idx + w]) {
                visited[idx + w] = true;
                queue[tail++] = idx + w;
            }
        }
        return out;
    }

    private static List<GifFrame> loadGifFrames(String resourcePath) {
        List<GifFrame> frames = new ArrayList<>();
        try (InputStream raw = AssetManager.open(resourcePath);
             ImageInputStream iis = ImageIO.createImageInputStream(raw)) {
            Iterator<ImageReader> readers = ImageIO.getImageReadersByFormatName("gif");
            if (!readers.hasNext()) {
                return frames;
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(iis, false);
                int count = reader.getNumImages(true);
                int canvasW = reader.getWidth(0);
                int canvasH = reader.getHeight(0);
                BufferedImage canvas = new BufferedImage(canvasW, canvasH, BufferedImage.TYPE_INT_ARGB);
                BufferedImage previous = null;

                for (int i = 0; i < count; i++) {
                    BufferedImage rawFrame = reader.read(i);
                    IIOMetadata meta = reader.getImageMetadata(i);
                    int[] info = readFrameInfo(meta);
                    int delayMs = info[0];
                    int left = info[1];
                    int top = info[2];
                    int disposal = info[3]; // 2 = restoreToBackground, 3 = restoreToPrevious

                    if (disposal == 3) {
                        previous = copyImage(canvas);
                    }
                    Graphics2D cg = canvas.createGraphics();
                    cg.drawImage(rawFrame, left, top, null);
                    cg.dispose();

                    frames.add(new GifFrame(copyImage(canvas), Math.max(2, Math.round(delayMs / 16.67f))));

                    if (disposal == 2) {
                        Graphics2D clear = canvas.createGraphics();
                        clear.setComposite(AlphaComposite.Clear);
                        clear.fillRect(left, top, rawFrame.getWidth(), rawFrame.getHeight());
                        clear.dispose();
                    } else if (disposal == 3 && previous != null) {
                        canvas = previous;
                    }
                }
            } finally {
                reader.dispose();
            }
        } catch (AssetLoadException | IOException ignored) {
        }
        return frames;
    }

    private static BufferedImage copyImage(BufferedImage src) {
        BufferedImage copy = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = copy.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();
        return copy;
    }

    private static int[] readFrameInfo(IIOMetadata meta) {
        int delayMs = 83;
        int left = 0;
        int top = 0;
        int disposal = 0;
        if (meta == null) {
            return new int[]{delayMs, left, top, disposal};
        }
        try {
            IIOMetadataNode root = (IIOMetadataNode) meta.getAsTree("javax_imageio_gif_image_1.0");
            var gceList = root.getElementsByTagName("GraphicControlExtension");
            if (gceList.getLength() > 0) {
                IIOMetadataNode gce = (IIOMetadataNode) gceList.item(0);
                delayMs = Math.max(40, Integer.parseInt(gce.getAttribute("delayTime")) * 10);
                String method = gce.getAttribute("disposalMethod");
                if ("restoreToBackgroundColor".equals(method)) {
                    disposal = 2;
                } else if ("restoreToPrevious".equals(method)) {
                    disposal = 3;
                }
            }
            var descList = root.getElementsByTagName("ImageDescriptor");
            if (descList.getLength() > 0) {
                IIOMetadataNode desc = (IIOMetadataNode) descList.item(0);
                left = Integer.parseInt(desc.getAttribute("imageLeftPosition"));
                top = Integer.parseInt(desc.getAttribute("imageTopPosition"));
            }
        } catch (Exception ignored) {
        }
        return new int[]{delayMs, left, top, disposal};
    }

    private void startReel(int index) {
        stopReelSound();
        reelIndex = index;
        frameIndex = 0;
        frameTicks = 0;
        reelFinished = false;
        ReelMeta meta = REELS.get(index);
        activeFrames = loadGifFrames(meta.gifPath());
        activeReelSound = new Sound(meta.wavPath());
        if (!Sound.isMuted()) {
            activeReelSound.play();
        }

        if (index == REELS.size() - 1) {
            dialogue.show("", "Reel " + (index + 1) + "/6 — Wait... what is this one?");
            dialogue.setPrompt("");
        } else {
            dialogue.show("", "Watching Reel " + (index + 1) + " of " + REELS.size() + "...");
            dialogue.setPrompt("Click SCROLL NEXT or press ENTER when ready");
        }
    }

    private void stopReelSound() {
        if (activeReelSound != null) {
            activeReelSound.close();
            activeReelSound = null;
        }
    }

    private void enterStep(int next) {
        this.step = next;
        this.stepTicks = 0;
        if (mode == Mode.INTRO) {
            switch (step) {
                case 0 -> {
                    dialogue.show("", "2:47 AM. Everyone else is asleep. Just a quick look at your phone...");
                    dialogue.setPrompt("ENTER / Click to continue");
                }
                case 1 -> {
                    Sound.stopBgm();
                    startReel(0);
                }
                case 2 -> {
                    stopReelSound();
                    Sound.playSfx("/sounds/wrong.wav");
                    dialogue.show("YOU", "Just one more scroll...");
                    dialogue.setPrompt("ENTER / Click");
                }
                case 3 -> {
                    stopReelSound();
                    Sound.playSfx("/sounds/thunder.wav");
                    vhsLineIndex = 0;
                    vhsChars = 0;
                    dialogue.show("", "");
                }
                case 4 -> {
                    Sound.playSfx("/sounds/portal.wav");
                    Sound.playBgm("/sounds/bgm_tv_wall.wav");
                    dialogue.show("YOU", "Where am I? My head is pounding... What am I doing here?");
                    dialogue.setPrompt("ENTER / Click to continue");
                }
                case 5 -> dialogue.setPrompt("");
                default -> finish();
            }
        } else {
            switch (step) {
                case 0 -> {
                    Sound.playSfx("/sounds/portal.wav");
                    dialogue.show("SYSTEM", "67's signal shatters. The endless feed finally goes quiet.");
                    dialogue.setPrompt("ENTER / Click to continue");
                }
                case 1 -> {
                    dialogue.show("YOU", "Morning light... You set the phone face-down on the desk.");
                    dialogue.setPrompt("ENTER / Click to continue");
                }
                case 2 -> {
                    dialogue.show("YOU", "Your mind is yours again.");
                    dialogue.setPrompt("ENTER / Click for End-of-Game Report");
                }
                default -> finish();
            }
        }
    }

    @Override
    public void onEnter() {
        Sound.playBgm(mode == Mode.INTRO ? "/sounds/bgm_title.wav" : "/sounds/bgm_outro.wav");
    }

    @Override
    public void onExit() {
        stopReelSound();
    }

    @Override
    public void update() {
        totalTicks++;
        stepTicks++;
        vhs.update();
        dialogue.update();

        InputHandler input = manager.getInput();
        MouseInput mouse = manager.getMouse();
        boolean clicked = mouse.wasClicked();

        if (clicked && SKIP_BTN.contains(mouse.getX(), mouse.getY())) {
            Sound.playSfx("/sounds/click.wav");
            finish();
            return;
        }

        if (mode == Mode.INTRO && step == 1) {
            updateReelPlayback();
            if (reelIndex == REELS.size() - 1 && reelFinished) {
                enterStep(2);
                return;
            }
            boolean nextClicked = clicked && SCROLL_BTN.contains(mouse.getX(), mouse.getY());
            if (reelIndex < REELS.size() - 1 && (nextClicked || input.wasPressed(Action.CONFIRM) || (reelFinished && clicked))) {
                Sound.playSfx("/sounds/click.wav");
                startReel(reelIndex + 1);
            }
            return;
        }

        if (mode == Mode.INTRO && step == 3) {
            String line = VHS_LINES.get(vhsLineIndex);
            if (vhsChars < line.length()) {
                vhsChars = Math.min(line.length(), vhsChars + 0.45);
            }
            if (input.wasPressed(Action.CONFIRM) || clicked) {
                if (vhsChars < line.length()) {
                    vhsChars = line.length();
                } else if (vhsLineIndex < VHS_LINES.size() - 1) {
                    Sound.playSfx("/sounds/click.wav");
                    vhsLineIndex++;
                    vhsChars = 0;
                } else {
                    Sound.playSfx("/sounds/click.wav");
                    enterStep(4);
                }
            }
            return;
        }

        if (mode == Mode.INTRO && step == 5) {
            if (stepTicks >= 32) {
                finish();
            }
            return;
        }

        if (input.wasPressed(Action.CONFIRM) || clicked) {
            if (!dialogue.isFinished()) {
                dialogue.skip();
                return;
            }
            Sound.playSfx("/sounds/click.wav");
            enterStep(step + 1);
        }
    }

    private void updateReelPlayback() {
        if (activeFrames.isEmpty()) {
            if (stepTicks > 180) {
                reelFinished = true;
            }
            return;
        }
        if (reelFinished) {
            return;
        }
        frameTicks++;
        GifFrame current = activeFrames.get(frameIndex);
        if (frameTicks >= current.delayTicks()) {
            frameTicks = 0;
            if (frameIndex < activeFrames.size() - 1) {
                frameIndex++;
            } else {
                reelFinished = true;
                if (reelIndex < REELS.size() - 1) {
                    dialogue.show("", "Reel finished! Click SCROLL NEXT to keep scrolling...");
                    dialogue.setPrompt("Click SCROLL NEXT or press ENTER");
                }
            }
        }
    }

    private void finish() {
        stopReelSound();
        if (mode == Mode.INTRO) {
            manager.setState(new WorldMapState(manager));
        } else {
            manager.setState(new ReportState(manager));
        }
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D scene = vhs.beginScene();

        if (mode == Mode.INTRO) {
            drawIntroScene(scene);
        } else {
            drawOutroScene(scene);
        }

        if (!(mode == Mode.INTRO && step == 3)) {
            dialogue.draw(scene);
        }
        drawSkipButton(scene);
        vhs.present(g);
    }

    private void drawIntroScene(Graphics2D g) {
        switch (step) {
            case 0 -> {
                if (roomLightImg != null) {
                    g.drawImage(roomLightImg, 0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, null);
                } else {
                    g.setColor(new Color(14, 16, 26));
                    g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
                }
                float doom = Math.min(1f, Math.max(0f, (stepTicks - 30) / 110f));
                if (roomDoomImg != null && doom > 0f) {
                    g.setComposite(AlphaComposite.SrcOver.derive(doom));
                    g.drawImage(roomDoomImg, 0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, null);
                    g.setComposite(AlphaComposite.SrcOver);
                }
                if (stepTicks < 30) {
                    float fade = 1f - (stepTicks / 30f);
                    g.setColor(new Color(0, 0, 0, Math.round(255 * fade)));
                    g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
                }
            }
            case 1, 2 -> {
                boolean glitching = (step == 2) || (reelIndex == REELS.size() - 1 && frameIndex > activeFrames.size() / 2);
                int jx = step == 2 ? ((totalTicks % 3 == 0 ? 10 : -8)) : (glitching && totalTicks % 4 == 0 ? 5 : 0);
                int jy = step == 2 ? ((totalTicks % 4 == 0 ? -7 : 5)) : (glitching && totalTicks % 6 == 0 ? -3 : 0);
                if (phoneBgImg != null) {
                    g.drawImage(phoneBgImg, jx, jy, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, null);
                } else {
                    g.setColor(new Color(8, 10, 18));
                    g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
                }
                drawReelOnPhone(g, glitching, jx, jy);
                if (step == 1 && reelIndex < REELS.size() - 1) {
                    drawScrollButton(g);
                }
                if (step == 2) {
                    drawScreenGlitch(g);
                }
            }
            case 3 -> drawBlankVhsLines(g);
            default -> {
                if (tvWallImg != null) {
                    g.drawImage(tvWallImg, 0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, null);
                } else {
                    g.setColor(new Color(10, 12, 18));
                    g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
                }
                g.setColor(new Color(8, 10, 18, 90));
                g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

                if (tiredPortrait != null) {
                    int bob = (int) Math.round(Math.sin(totalTicks * 0.08) * 3);
                    int pw = 540;
                    int ph = 404;
                    int px = GamePanel.SCREEN_WIDTH / 2 - pw / 2;
                    int py = 68 + bob;
                    g.drawImage(tiredPortrait, px, py, pw, ph, null);
                }
                if (step == 4 && stepTicks < 25) {
                    float fade = 1f - (stepTicks / 25f);
                    g.setColor(new Color(0, 0, 0, Math.round(255 * fade)));
                    g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
                }
                if (step == 5) {
                    float fadeOut = Math.min(1f, stepTicks / 32f);
                    g.setColor(new Color(0, 0, 0, Math.round(255 * fadeOut)));
                    g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
                }
            }
        }
    }

    private void drawReelOnPhone(Graphics2D g, boolean glitching, int jx, int jy) {
        ReelMeta meta = REELS.get(reelIndex);
        Shape prevClip = g.getClip();
        RoundRectangle2D screen = new RoundRectangle2D.Double(
                PHONE_SCREEN.getX() + jx, PHONE_SCREEN.getY() + jy,
                PHONE_SCREEN.getWidth(), PHONE_SCREEN.getHeight(), 16, 16);
        g.setClip(screen);

        int sx = (int) screen.getX();
        int sy = (int) screen.getY();
        int sw = (int) screen.getWidth();
        int sh = (int) screen.getHeight();
        g.setColor(new Color(10, 12, 18));
        g.fillRect(sx, sy, sw, sh);

        if (!activeFrames.isEmpty()) {
            BufferedImage frame = activeFrames.get(Math.min(frameIndex, activeFrames.size() - 1)).image();
            int vidH = 264;
            int vidY = sy + (sh - vidH) / 2;
            g.drawImage(frame, sx, vidY, sw, vidH, null);
        }

        // Subtle Reels overlay inside the phone screen.
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
        g.setColor(new Color(0, 0, 0, 130));
        g.fillRect(sx, sy, sw, 22);
        g.setColor(Color.WHITE);
        g.drawString("Reels", sx + 8, sy + 15);
        g.setColor(meta.accent());
        g.drawString((reelIndex + 1) + "/" + REELS.size(), sx + sw - 26, sy + 15);

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(sx, sy + sh - 34, sw, 34);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9));
        g.setColor(meta.accent());
        g.drawString(meta.handle(), sx + 7, sy + sh - 20);
        g.setColor(Color.WHITE);
        g.drawString(meta.caption(), sx + 7, sy + sh - 8);

        if (glitching && totalTicks % 3 == 0) {
            g.setColor(new Color(255, 45, 85, 85));
            g.fillRect(sx, sy + (totalTicks * 19) % sh, sw, 14);
        }
        g.setClip(prevClip);
    }

    private void drawScrollButton(Graphics2D g) {
        Color border = reelFinished ? new Color(110, 235, 175) : UiTheme.CREAM_DIM;
        Color bg = reelFinished ? new Color(22, 54, 42, 235) : new Color(18, 22, 34, 210);
        UiTheme.panel(g, SCROLL_BTN.x, SCROLL_BTN.y, SCROLL_BTN.width, SCROLL_BTN.height, bg, border);
        g.setFont(UiTheme.MONO_BOLD_SMALL);
        UiTheme.centeredText(g, "SCROLL NEXT v",
                SCROLL_BTN.x + SCROLL_BTN.width / 2, SCROLL_BTN.y + 25,
                reelFinished ? Color.WHITE : UiTheme.CREAM);
    }

    private void drawScreenGlitch(Graphics2D g) {
        for (int i = 0; i < 6; i++) {
            int y = ((totalTicks * 37 + i * 97) % GamePanel.SCREEN_HEIGHT);
            int h = 6 + ((totalTicks + i * 5) % 22);
            g.setColor(i % 2 == 0 ? new Color(255, 45, 85, 85) : new Color(70, 225, 255, 75));
            g.fillRect(0, y, GamePanel.SCREEN_WIDTH, h);
        }
        if (totalTicks % 5 == 0) {
            g.setColor(new Color(255, 255, 255, 45));
            g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        }
    }

    private void drawBlankVhsLines(Graphics2D g) {
        g.setColor(new Color(7, 9, 14));
        g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

        // CRT scanline flicker & VHS REC header.
        for (int i = 0; i < 4; i++) {
            int y = (totalTicks * 29 + i * 141) % GamePanel.SCREEN_HEIGHT;
            g.setColor(new Color(140, 170, 200, 18));
            g.fillRect(0, y, GamePanel.SCREEN_WIDTH, 3);
        }
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        g.setColor(new Color(225, 65, 75));
        g.drawString("REC ●   02:47:??", 28, 34);

        if (stepTicks < 16) {
            float collapse = 1f - (stepTicks / 16f);
            int lineW = Math.max(8, Math.round(GamePanel.SCREEN_WIDTH * collapse));
            int lineH = Math.max(2, Math.round(18 * collapse));
            g.setColor(Color.WHITE);
            g.fillRect(GamePanel.SCREEN_WIDTH / 2 - lineW / 2, GamePanel.SCREEN_HEIGHT / 2 - lineH / 2, lineW, lineH);
            return;
        }

        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 19));
        int startY = 178;
        int lineGap = 42;
        for (int i = 0; i <= vhsLineIndex; i++) {
            String full = VHS_LINES.get(i);
            String shown = (i < vhsLineIndex)
                    ? full
                    : full.substring(0, Math.min(full.length(), (int) vhsChars));
            Color color = i == VHS_LINES.size() - 1 ? new Color(255, 115, 130) : UiTheme.CREAM;
            UiTheme.centeredText(g, shown, GamePanel.SCREEN_WIDTH / 2, startY + i * lineGap, color);
        }

        g.setFont(UiTheme.MONO_BOLD_SMALL);
        String prompt = vhsChars < VHS_LINES.get(vhsLineIndex).length()
                ? "ENTER / Click to skip typing"
                : (vhsLineIndex < VHS_LINES.size() - 1 ? "ENTER / Click for next line" : "ENTER / Click to wake up");
        if ((totalTicks / 20) % 2 == 0) {
            UiTheme.centeredText(g, prompt, GamePanel.SCREEN_WIDTH / 2, 520, UiTheme.CREAM_DIM);
        }
    }

    private void drawOutroScene(Graphics2D g) {
        if (step == 0) {
            if (tvWallImg != null) {
                g.drawImage(tvWallImg, 0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, null);
            } else {
                g.setColor(new Color(10, 12, 18));
                g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
            }
            float fade = Math.min(0.85f, stepTicks / 90f);
            g.setColor(new Color(8, 12, 20, Math.round(255 * fade)));
            g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
            return;
        }

        if (morningImg != null) {
            g.drawImage(morningImg, 0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, null);
            if (stepTicks < 30 && step == 1) {
                float fade = 1f - (stepTicks / 30f);
                g.setColor(new Color(0, 0, 0, Math.round(255 * fade)));
                g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
            }
        } else {
            g.setColor(new Color(42, 58, 92));
            g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);
        }
    }

    private void drawSkipButton(Graphics2D g) {
        UiTheme.panel(g, SKIP_BTN.x, SKIP_BTN.y, SKIP_BTN.width, SKIP_BTN.height,
                new Color(18, 22, 34, 210), UiTheme.CREAM_DIM);
        g.setFont(UiTheme.MONO_BOLD_SMALL);
        UiTheme.centeredText(g, "SKIP", SKIP_BTN.x + SKIP_BTN.width / 2, SKIP_BTN.y + 18, UiTheme.CREAM);
    }
}
