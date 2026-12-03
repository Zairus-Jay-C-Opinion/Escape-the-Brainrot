package engine;

import battle.BattleState;
import battle.Boss;
import battle.Boss67;
import battle.ChimpanziniBananini;
import battle.LiriliLarila;
import battle.TralaleroTralala;
import engine.InputHandler.Action;
import entity.Player;
import exception.LevelLoadException;
import ui.Hud;
import world.TileMap;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The walking screen: draws the tile map and player, and starts a battle on a
 * boss tile. Owner: Zrs.
 */
public class OverworldState extends GameState {

    private final TileMap map;
    private final Player player;
    private final Hud hud;
    private final GameState worldMap;
    private final Boss levelBoss;
    private final List<Boss> hudBosses;
    // One Boss object per boss tile, kept for the whole session so a defeated boss
    // stays defeated.
    private final Map<Integer, Boss> bosses = new TreeMap<>();
    private final String overworldBgm;
    private int bumpCooldownTicks;
    private static final Color HUD_BACKGROUND = new Color(12, 12, 20);
    private static final Font HINT_FONT = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    public OverworldState(StateManager manager) throws LevelLoadException {
        this(manager, null, "/maps/test-map.csv", TileMap.Theme.PAVEMENT, null, List.of());
    }

    public OverworldState(StateManager manager, GameState worldMap, String mapPath,
            Boss levelBoss, List<Boss> allBosses) throws LevelLoadException {
        this(manager, worldMap, mapPath, TileMap.Theme.PAVEMENT, levelBoss, allBosses);
    }

    public OverworldState(StateManager manager, GameState worldMap, String mapPath, TileMap.Theme theme,
            Boss levelBoss, List<Boss> allBosses) throws LevelLoadException {
        super(manager);
        this.worldMap = worldMap;
        this.levelBoss = levelBoss;
        this.overworldBgm = bgmForMap(mapPath);
        map = new TileMap(mapPath, theme);
        boolean isFinalMap = mapPath != null && mapPath.contains("map_67");
        player = isFinalMap ? new Player(7, 21) : new Player(2, 3);
        // Created up front so the HUD can show a Rot segment for every boss on the map.
        for (int row = 0; row < map.getHeight(); row++) {
            for (int column = 0; column < map.getWidth(); column++) {
                if (map.getTile(column, row) == TileMap.BOSS_TRIGGER) {
                    bosses.put(row * map.getWidth() + column,
                            levelBoss != null ? levelBoss : createBossForTile(column, row));
                }
            }
        }
        this.hudBosses = (allBosses != null && !allBosses.isEmpty())
                ? allBosses
                : new ArrayList<>(bosses.values());
        hud = new Hud(manager.getGauge(), hudBosses);
    }

    private static String bgmForMap(String mapPath) {
        if (mapPath == null) {
            return "/sounds/bgm_overworld.wav";
        }
        if (mapPath.contains("bombardiro")) {
            return "/sounds/bgm_bombardiro.wav";
        }
        if (mapPath.contains("tralalero")) {
            return "/sounds/bgm_tralalero.wav";
        }
        if (mapPath.contains("lirili")) {
            return "/sounds/bgm_lirili.wav";
        }
        if (mapPath.contains("tung")) {
            return "/sounds/bgm_tung.wav";
        }
        if (mapPath.contains("map_67")) {
            return "/sounds/bgm_67.wav";
        }
        return "/sounds/bgm_overworld.wav";
    }

    @Override
    public void onEnter() {
        Sound.playBgm(overworldBgm);
    }

    @Override
    public void update() {
        hud.update();
        markDefeatedBosses();
        if (bumpCooldownTicks > 0) {
            bumpCooldownTicks--;
        }

        // Only accept a new step once the previous one has finished sliding.
        if (!player.isMoving()) {
            InputHandler input = manager.getInput();
            int dx = 0;
            int dy = 0;
            if (input.isHeld(Action.UP)) {
                dy = -1;
            } else if (input.isHeld(Action.DOWN)) {
                dy = 1;
            } else if (input.isHeld(Action.LEFT)) {
                dx = -1;
            } else if (input.isHeld(Action.RIGHT)) {
                dx = 1;
            }
            if (dx != 0 || dy != 0) {
                if (player.tryMove(dx, dy, map)) {
                    Sound.playSfx("/sounds/step.wav");
                } else if (bumpCooldownTicks == 0) {
                    Sound.playSfx("/sounds/bump.wav");
                    bumpCooldownTicks = 18;
                }
            }
        }

        map.update();
        boolean justArrived = player.update();
        int tile = map.getTile(player.getTileX(), player.getTileY());
        if (justArrived && tile == TileMap.BOSS_TRIGGER) {
            Boss boss = bossAt(player.getTileX(), player.getTileY());
            if (!boss.isDefeated()) {
                Sound.playSfx("/sounds/boss_trigger.wav");
                // Pass "this" so the battle can hand control back to the same overworld
                // afterwards.
                manager.setState(new BattleState(manager, this, boss, manager.getGauge(), hudBosses));
            }
        } else if (justArrived && tile == TileMap.PORTAL && worldMap != null) {
            Sound.playSfx("/sounds/portal.wav");
            if (levelBoss instanceof battle.Boss67) {
                manager.setState(new CutsceneState(manager, CutsceneState.Mode.OUTRO));
            } else if (levelBoss != null) {
                boolean rewardKey = levelBoss.getName().toLowerCase().contains("bombardiro")
                        || levelBoss.getName().toLowerCase().contains("liril");
                manager.setState(new BonusQuizState(manager, worldMap, rewardKey));
            } else {
                manager.setState(worldMap);
            }
        }
    }

    // Which boss lives on a tile. Every boss tile is the placeholder for now; later
    // this reads from the map data.
    private Boss bossAt(int column, int row) {
        return bosses.get(row * map.getWidth() + column);
    }

    private Boss createBossForTile(int column, int row) {
        if (column == 14 && row == 1) {
            return new TralaleroTralala();
        }
        if (column == 2 && row == 10) {
            return new LiriliLarila();
        }
        if (column == 2 && row == 1) {
            return new Boss67();
        }
        return new ChimpanziniBananini();
    }

    // The battle only changes the Boss object, so the map is updated here once the
    // player is back.
    private void markDefeatedBosses() {
        for (Map.Entry<Integer, Boss> entry : bosses.entrySet()) {
            int column = entry.getKey() % map.getWidth();
            int row = entry.getKey() / map.getWidth();
            if (entry.getValue().isDefeated() && map.getTile(column, row) == TileMap.BOSS_TRIGGER) {
                map.setTile(column, row, worldMap != null ? TileMap.PORTAL : TileMap.DEFEATED_BOSS);
                if (player.getTileX() == column && player.getTileY() == row) {
                    stepPlayerOffPortal(column, row);
                }
            }
        }
    }

    private void stepPlayerOffPortal(int portalCol, int portalRow) {
        int[][] offsets = { {0, 1}, {-1, 0}, {1, 0}, {0, -1} };
        for (int[] offset : offsets) {
            int nx = portalCol + offset[0];
            int ny = portalRow + offset[1];
            if (!map.isSolid(nx, ny)) {
                player.setTilePosition(nx, ny);
                return;
            }
        }
    }

    @Override
    public void draw(Graphics2D g) {
        g.setColor(HUD_BACKGROUND);
        g.fillRect(0, 0, GamePanel.SCREEN_WIDTH, Hud.HEIGHT);

        // The map is as tall as the whole screen, so it scrolls under the HUD strip to
        // keep the player in view.
        int viewHeight = GamePanel.SCREEN_HEIGHT - Hud.HEIGHT;
        int maxScroll = Math.max(0, map.getHeight() * GamePanel.SCALED_TILE_SIZE - viewHeight);
        int playerCenterY = player.getPixelY() + GamePanel.SCALED_TILE_SIZE / 2;
        int scroll = Math.max(0, Math.min(maxScroll, playerCenterY - viewHeight / 2));

        java.awt.Shape savedClip = g.getClip();
        g.setClip(0, Hud.HEIGHT, GamePanel.SCREEN_WIDTH, viewHeight);
        g.translate(0, Hud.HEIGHT - scroll);
        map.draw(g);
        player.draw(g);
        g.translate(0, scroll - Hud.HEIGHT);
        g.setClip(savedClip);

        hud.draw(g);
        hud.drawToolSlots(g, manager.getBackpack(), manager.getAiAssistant(),
                manager.getRebirthManager().getRebirthCount(), "");

        // Sits in the HUD strip between the gauge and the item slots, so the map never
        // covers it.
        g.setColor(Color.WHITE);
        g.setFont(HINT_FONT);
        String hint = (worldMap != null && levelBoss != null && levelBoss.isDefeated())
                ? "Portal opened! Step in to return."
                : "WASD / Arrows to move. Step on the red sigil.";
        g.drawString(hint, 396 - g.getFontMetrics().stringWidth(hint) / 2, 46);
    }
}
