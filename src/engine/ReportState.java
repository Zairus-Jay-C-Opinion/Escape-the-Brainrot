package engine;

import engine.InputHandler.Action;
import systems.PlayerStats;
import ui.Hud;
import ui.UiTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Map;

/**
 * Ending & End-of-Game Report screen shown after defeating Final Boss 67.
 */
public class ReportState extends GameState {

    private final Hud hud;
    private final ScreenEffect vhs = new ScreenEffect(GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, 0.3f, false);

    public ReportState(StateManager manager) {
        super(manager);
        this.hud = new Hud(manager.getGauge(), List.of());
    }

    @Override
    public void onEnter() {
        Sound.playBgm("/sounds/bgm_title.wav");
        new systems.SaveManager().deleteSave();
    }

    @Override
    public void update() {
        vhs.update();
        hud.update();
        if (manager.getInput().wasPressed(Action.CONFIRM) || manager.getMouse().wasClicked()) {
            Sound.playSfx("/sounds/click.wav");
            manager.resetRunSystems();
            manager.setState(new TitleState(manager));
        }
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D scene = vhs.beginScene();
        scene.setColor(new Color(8, 12, 20));
        scene.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

        int bx = 74;
        int by = 92;
        int bw = 620;
        int bh = 430;
        UiTheme.panel(scene, bx, by, bw, bh, new Color(14, 22, 34), UiTheme.TEAL);

        int cx = GamePanel.SCREEN_WIDTH / 2;
        scene.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
        UiTheme.centeredText(scene, "MIND RECLAIMED — YOU ESCAPED!", cx, by + 40, new Color(145, 245, 170));

        scene.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        UiTheme.centeredText(scene, "67 is offline. Final End-of-Game Report:", cx, by + 66, UiTheme.CREAM_DIM);

        PlayerStats stats = manager.getStats();
        int rebirths = manager.getRebirthManager().getRebirthCount();

        int leftX = bx + 36;
        int y = by + 108;
        scene.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        scene.setColor(UiTheme.CREAM);
        scene.drawString("Overall Accuracy: " + stats.getAccuracyPercent() + "% ("
                + stats.getCorrectAnswers() + " right / " + stats.getWrongAnswers() + " wrong)", leftX, y);
        y += 24;
        scene.drawString("Bosses Defeated: " + stats.getBossesDefeated() + "   |   Rebirths: " + rebirths, leftX, y);
        y += 24;
        scene.drawString("AI Assistant Uses: " + stats.getAiUses() + "   |   Consumables Used: " + stats.getItemUses(), leftX, y);

        y += 36;
        scene.setColor(new Color(120, 220, 220));
        scene.drawString("Accuracy by OOP Concept:", leftX, y);
        y += 24;

        scene.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        Map<String, int[]> concepts = stats.getConceptTotals();
        if (concepts.isEmpty()) {
            scene.setColor(UiTheme.CREAM_DIM);
            scene.drawString("- No challenge attempts recorded.", leftX + 12, y);
        } else {
            for (Map.Entry<String, int[]> entry : concepts.entrySet()) {
                int cRight = entry.getValue()[0];
                int cWrong = entry.getValue()[1];
                int cTotal = cRight + cWrong;
                int pct = cTotal == 0 ? 100 : (int) Math.round(100.0 * cRight / cTotal);
                scene.setColor(UiTheme.CREAM);
                scene.drawString(String.format("- %-20s %3d%%  (%d/%d)", entry.getKey() + ":", pct, cRight, cTotal),
                        leftX + 12, y);
                y += 22;
            }
        }

        scene.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        UiTheme.centeredText(scene, "Press ENTER or click to return to Title Screen", cx, by + bh - 22, UiTheme.CREAM_DIM);

        hud.draw(scene);
        hud.drawToolSlots(scene, manager.getBackpack(), manager.getAiAssistant(),
                manager.getRebirthManager().getRebirthCount(), "");
        vhs.present(g);
    }
}
