package world;

import engine.AssetManager;
import engine.GamePanel;
import exception.AssetLoadException;
import exception.LevelLoadException;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** A grid of tiles loaded from a CSV file in res/maps/, rendered as low-eye-strain RPG rooms. Owner: Zrs. */
public class TileMap {

    public static final int FLOOR = 0;
    public static final int WALL = 1;          // solid
    public static final int BOSS_TRIGGER = 2;  // stepping here starts a battle
    public static final int DEFEATED_BOSS = 3; // a beaten boss's tile: walkable and never triggers again
    public static final int PORTAL = 4;        // appears after defeating a boss to return to the TV wall

    /** Visual RPG palette & atmosphere for each boss level. */
    public enum Theme {
        PAVEMENT(
                new Color(34, 38, 48), new Color(39, 44, 56), new Color(24, 27, 36),
                new Color(14, 16, 22), new Color(56, 62, 78), new Color(255, 195, 95)
        ),
        GRASS(
                new Color(28, 42, 34), new Color(34, 50, 40), new Color(20, 31, 25),
                new Color(13, 18, 16), new Color(54, 68, 60), new Color(175, 235, 120)
        ),
        WATER(
                new Color(22, 34, 52), new Color(26, 40, 62), new Color(15, 24, 38),
                new Color(10, 14, 24), new Color(46, 68, 96), new Color(80, 220, 255)
        ),
        LIBRARY(
                new Color(44, 35, 29), new Color(52, 41, 34), new Color(32, 25, 21),
                new Color(18, 13, 12), new Color(76, 56, 46), new Color(255, 185, 105)
        ),
        CORRUPTED(
                new Color(28, 20, 38), new Color(34, 24, 46), new Color(18, 12, 26),
                new Color(11, 8, 16), new Color(64, 42, 84), new Color(215, 110, 255)
        ),
        FINAL(
                new Color(22, 17, 24), new Color(28, 21, 30), new Color(14, 10, 16),
                new Color(8, 6, 10), new Color(58, 34, 44), new Color(255, 70, 95)
        );

        final Color floorA;
        final Color floorB;
        final Color grout;
        final Color wallTop;
        final Color wallFace;
        final Color torchGlow;

        Theme(Color floorA, Color floorB, Color grout, Color wallTop, Color wallFace, Color torchGlow) {
            this.floorA = floorA;
            this.floorB = floorB;
            this.grout = grout;
            this.wallTop = wallTop;
            this.wallFace = wallFace;
            this.torchGlow = torchGlow;
        }
    }

    private final int[][] tiles; // indexed [row][column]
    private final Theme theme;
    private final BufferedImage background;
    private int tick = 0;

    public TileMap(String resourcePath) throws LevelLoadException {
        this(resourcePath, Theme.PAVEMENT);
    }

    /** Loads a map such as "/maps/map_chimpanzini.csv" with an RPG theme and optional painted backdrop. */
    public TileMap(String resourcePath, Theme theme) throws LevelLoadException {
        this.theme = theme != null ? theme : Theme.PAVEMENT;
        this.background = loadBackground(bgPathFor(resourcePath));
        List<int[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(AssetManager.open(resourcePath), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                int[] row = parseRow(line, lineNumber);
                if (!rows.isEmpty() && row.length != rows.get(0).length) {
                    throw new LevelLoadException("Map line " + lineNumber + " has " + row.length
                            + " tiles but the first line has " + rows.get(0).length);
                }
                rows.add(row);
            }
        } catch (AssetLoadException | IOException e) {
            throw new LevelLoadException("Could not load map " + resourcePath, e);
        }

        if (rows.isEmpty()) {
            throw new LevelLoadException("Map is empty: " + resourcePath);
        }
        tiles = rows.toArray(new int[0][]);
    }

    private int[] parseRow(String line, int lineNumber) throws LevelLoadException {
        String[] parts = line.split(",");
        int[] row = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                row[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException e) {
                throw new LevelLoadException("Bad tile '" + parts[i].trim() + "' on map line " + lineNumber, e);
            }
            if (row[i] < FLOOR || row[i] > PORTAL) {
                throw new LevelLoadException("Unknown tile " + row[i] + " on map line " + lineNumber);
            }
        }
        return row;
    }

    public int getWidth() {
        return tiles[0].length;
    }

    public int getHeight() {
        return tiles.length;
    }

    /** Tile at (column, row). Anything outside the map counts as a wall so the player can't leave. */
    public int getTile(int column, int row) {
        if (row < 0 || row >= tiles.length || column < 0 || column >= tiles[row].length) {
            return WALL;
        }
        return tiles[row][column];
    }

    /** Changes one tile, e.g. to mark a boss as defeated. Ignored outside the map. */
    public void setTile(int column, int row, int tile) {
        if (row >= 0 && row < tiles.length && column >= 0 && column < tiles[row].length) {
            tiles[row][column] = tile;
        }
    }

    public boolean isSolid(int column, int row) {
        return getTile(column, row) == WALL;
    }

    private static String bgPathFor(String resourcePath) {
        if (resourcePath == null) {
            return null;
        }
        int slash = resourcePath.lastIndexOf('/');
        String file = slash >= 0 ? resourcePath.substring(slash + 1) : resourcePath;
        int dot = file.lastIndexOf('.');
        String stem = dot >= 0 ? file.substring(0, dot) : file;
        return "/maps/bg/" + stem + ".jpeg";
    }

    private static BufferedImage loadBackground(String path) {
        if (path == null) {
            return null;
        }
        try {
            return AssetManager.getImage(path);
        } catch (AssetLoadException e) {
            return null;
        }
    }

    /** Advances tile animations (torches, boss sigil pulse & portal swirl). */
    public void update() {
        tick++;
    }

    /** Draws the painted RPG map (if present) or fallback 2.5D tiles, plus boss/portal markers. */
    public void draw(Graphics2D g) {
        int size = GamePanel.SCALED_TILE_SIZE;
        double pulse = 0.5 + 0.5 * Math.sin(tick * 0.12);

        if (background != null) {
            g.drawImage(background, 0, 0, getWidth() * size, getHeight() * size, null);
            for (int row = 0; row < tiles.length; row++) {
                for (int col = 0; col < tiles[row].length; col++) {
                    int x = col * size;
                    int y = row * size;
                    int tile = tiles[row][col];
                    if (tile == BOSS_TRIGGER) {
                        if (col > 0 && tiles[row][col - 1] == BOSS_TRIGGER) {
                            continue;
                        }
                        int drawX = (col + 1 < tiles[row].length && tiles[row][col + 1] == BOSS_TRIGGER)
                                ? x + size / 2
                                : x;
                        drawBossSigil(g, drawX, y, size, pulse);
                    } else if (tile == PORTAL) {
                        if (col > 0 && tiles[row][col - 1] == PORTAL) {
                            continue;
                        }
                        int drawX = (col + 1 < tiles[row].length && tiles[row][col + 1] == PORTAL)
                                ? x + size / 2
                                : x;
                        drawPortal(g, drawX, y, size, pulse);
                    }
                }
            }
            return;
        }

        // Pass 1: floors, subtle architectural carpet/details, and 2.5D walls.
        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                int x = col * size;
                int y = row * size;
                int tile = tiles[row][col];

                if (tile == WALL) {
                    drawWall(g, col, row, x, y, size);
                } else {
                    drawFloor(g, col, row, x, y, size);
                    if (row > 0 && getTile(col, row - 1) == WALL) {
                        g.setColor(new Color(0, 0, 0, 85));
                        g.fillRect(x, y, size, 6);
                    }
                }

                if (tile == BOSS_TRIGGER) {
                    drawBossSigil(g, x, y, size, pulse);
                } else if (tile == PORTAL) {
                    drawPortal(g, x, y, size, pulse);
                }
            }
        }

        // Pass 2: soft flickering wall torches over open floor tiles.
        for (int row = 0; row < tiles.length - 1; row++) {
            for (int col = 1; col < tiles[row].length - 1; col++) {
                if (tiles[row][col] == WALL && tiles[row + 1][col] != WALL && (col + row * 2) % 4 == 1) {
                    drawTorch(g, col * size + size / 2, row * size + size - 10, size, pulse);
                }
            }
        }
    }

    private void drawFloor(Graphics2D g, int col, int row, int x, int y, int size) {
        int hash = (col * 31 + row * 17) & 7;
        Color base = (col + row) % 2 == 0 ? theme.floorA : theme.floorB;
        g.setColor(base);
        g.fillRect(x, y, size, size);

        // Subtle stone/wood grid border (muted so it never strains the eyes).
        g.setColor(theme.grout);
        g.drawRect(x, y, size - 1, size - 1);

        // Theme-specific subtle floor accents on ~1/4 of tiles.
        if (theme == Theme.LIBRARY && row >= 5 && row <= 6 && col >= 2 && col <= 13) {
            // Central study carpet runner.
            g.setColor(new Color(92, 34, 42, 160));
            g.fillRect(x, y + 6, size, size - 12);
            g.setColor(new Color(165, 128, 76, 110));
            g.drawLine(x, y + 7, x + size, y + 7);
            g.drawLine(x, y + size - 7, x + size, y + size - 7);
        } else if (theme == Theme.FINAL && (col == 7 || col == 8) && row >= 3 && row <= 9) {
            // Grand crimson runner toward 67's altar.
            g.setColor(new Color(108, 22, 36, 175));
            g.fillRect(x + 4, y, size - 8, size);
            g.setColor(new Color(195, 145, 85, 110));
            if (col == 7) {
                g.drawLine(x + 5, y, x + 5, y + size);
            } else {
                g.drawLine(x + size - 6, y, x + size - 6, y + size);
            }
        } else if (hash == 2) {
            g.setColor(new Color(255, 255, 255, 10));
            g.fillRect(x + 10, y + 14, 12, 6);
        } else if (hash == 5) {
            g.setColor(theme.grout);
            g.drawLine(x + 14, y + 28, x + 26, y + 32);
        }
    }

    private void drawWall(Graphics2D g, int col, int row, int x, int y, int size) {
        boolean exposedSouth = row + 1 < tiles.length && tiles[row + 1][col] != WALL;
        g.setColor(theme.wallTop);
        g.fillRect(x, y, size, size);

        if (exposedSouth) {
            // 2.5D south-facing brick/stone wall face.
            int faceH = 18;
            int fy = y + size - faceH;
            g.setColor(theme.wallFace);
            g.fillRect(x, fy, size, faceH);
            g.setColor(theme.grout);
            g.drawLine(x, fy, x + size, fy);
            g.drawLine(x, fy + faceH / 2, x + size, fy + faceH / 2);
            g.drawLine(x + size / 2, fy, x + size / 2, fy + faceH / 2);
            g.drawLine(x + size / 4, fy + faceH / 2, x + size / 4, y + size);
            g.drawLine(x + 3 * size / 4, fy + faceH / 2, x + 3 * size / 4, y + size);
        } else {
            // Subtle inner bevel on dark roof/void walls.
            g.setColor(new Color(255, 255, 255, 12));
            if (row > 0 && tiles[row - 1][col] != WALL) {
                g.fillRect(x, y, size, 2);
            }
            if (col > 0 && tiles[row][col - 1] != WALL) {
                g.fillRect(x, y, 2, size);
            }
            if (col + 1 < tiles[row].length && tiles[row][col + 1] != WALL) {
                g.fillRect(x + size - 2, y, 2, size);
            }
        }
    }

    private void drawTorch(Graphics2D g, int cx, int cy, int size, double pulse) {
        int radius = 38 + (int) Math.round(4 * pulse);
        Color glow = theme.torchGlow;
        g.setPaint(new RadialGradientPaint(
                cx, cy + 10, radius,
                new float[]{0f, 1f},
                new Color[]{
                        new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 62),
                        new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 0)
                }
        ));
        g.fillOval(cx - radius, cy + 10 - radius, radius * 2, radius * 2);

        g.setColor(new Color(45, 34, 30));
        g.fillRect(cx - 2, cy - 2, 4, 7);
        g.setColor(glow);
        g.fillOval(cx - 3, cy - 7, 6, 6);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 1, cy - 5, 2, 2);
    }

    private void drawBossSigil(Graphics2D g, int x, int y, int size, double pulse) {
        int cx = x + size / 2;
        int cy = y + size / 2;
        int alpha = 125 + (int) Math.round(115 * pulse);
        g.setColor(new Color(140, 14, 34, 95));
        g.fillRect(x + 2, y + 2, size - 4, size - 4);

        Stroke oldStroke = g.getStroke();
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(255, 65, 95, alpha));
        g.drawRect(x + 3, y + 3, size - 7, size - 7);

        int r = 10 + (int) Math.round(3 * pulse);
        Polygon diamond = new Polygon(
                new int[]{cx, cx + r, cx, cx - r},
                new int[]{cy - r, cy, cy + r, cy},
                4
        );
        g.setColor(new Color(255, 90, 115, 200));
        g.drawPolygon(diamond);
        g.setColor(new Color(255, 220, 230, 230));
        g.fillOval(cx - 3, cy - 3, 6, 6);
        g.setStroke(oldStroke);
    }

    private void drawPortal(Graphics2D g, int x, int y, int size, double pulse) {
        int cx = x + size / 2;
        int cy = y + size / 2;

        Stroke oldStroke = g.getStroke();
        g.setColor(new Color(8, 22, 42, 165));
        g.fillOval(x + 4, y + 4, size - 8, size - 8);

        g.setStroke(new BasicStroke(2f));
        int startAngle = (tick * 4) % 360;
        g.setColor(new Color(80, 220, 255, 225));
        g.drawArc(x + 5, y + 5, size - 10, size - 10, startAngle, 250);
        g.setColor(new Color(150, 245, 255, 205));
        g.drawArc(x + 11, y + 11, size - 22, size - 22, 360 - startAngle, 230);

        int core = 12 + (int) Math.round(4 * pulse);
        g.setColor(new Color(200, 252, 255, 235));
        g.fillOval(cx - core / 2, cy - core / 2, core, core);
        g.setStroke(oldStroke);
    }
}
