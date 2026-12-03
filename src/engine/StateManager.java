package engine;

import java.awt.Graphics2D;
import systems.AiAssistant;
import systems.Backpack;
import systems.BrainrotGauge;
import systems.PlayerStats;
import systems.RebirthManager;

/** Holds the current screen and switches between screens. Owner: Zrs. */
public class StateManager {

    private final InputHandler input;
    private final MouseInput mouse;
    private volatile GameState current; // volatile: set by the game thread, read by the painting thread
    private BrainrotGauge gauge = new BrainrotGauge();
    private RebirthManager rebirthManager = new RebirthManager();
    private Backpack backpack = new Backpack();
    private AiAssistant aiAssistant = new AiAssistant();
    private PlayerStats stats = new PlayerStats();

    public StateManager(InputHandler input, MouseInput mouse) {
        this.input = input;
        this.mouse = mouse;
    }

    public RebirthManager getRebirthManager() {
        return rebirthManager;
    }

    public void setRebirthManager(RebirthManager rebirthManager) {
        this.rebirthManager = rebirthManager;
    }

    public Backpack getBackpack() {
        return backpack;
    }

    public AiAssistant getAiAssistant() {
        return aiAssistant;
    }

    public PlayerStats getStats() {
        return stats;
    }

    public void resetRunSystems() {
        this.gauge = new BrainrotGauge();
        this.rebirthManager = new RebirthManager();
        this.backpack = new Backpack();
        this.aiAssistant = new AiAssistant();
        this.stats = new PlayerStats();
    }

    public BrainrotGauge getGauge() {
        return gauge;
    }

    public InputHandler getInput() {
        return input;
    }

    public MouseInput getMouse() {
        return mouse;
    }

    public void setState(GameState state) {
        if (current != null) {
            current.onExit();
        }
        current = state;
        if (state != null) {
            state.onEnter();
        }
    }

    public void update() {
        GameState state = current;
        if (state != null) {
            state.update();
        }
    }

    public void draw(Graphics2D g) {
        GameState state = current;
        if (state != null) {
            state.draw(g);
        }
    }
}
