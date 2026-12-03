package engine;

import engine.InputHandler.Action;
import systems.AnswerKey;
import systems.ClueScroll;
import systems.Item;
import ui.ChoiceBox;
import ui.Hud;
import ui.UiTheme;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

/**
 * Quick Java OOP trivia screen shown when advancing to the next boss level.
 * Answering correctly rewards a Clue Scroll or Answer Key into the shared Backpack.
 */
public class BonusQuizState extends GameState {

    private record Trivia(String question, List<String> choices, int correctIndex) { }

    private static final List<Trivia> POOL = List.of(
            new Trivia("Which keyword prevents a class from being subclassed?",
                    List.of("static", "final", "abstract", "private"), 1),
            new Trivia("What does 'super()' call inside a constructor?",
                    List.of("Itself recursively", "Parent class constructor", "A static method", "Garbage collector"), 1),
            new Trivia("Which principle hides fields behind getters/setters?",
                    List.of("Polymorphism", "Inheritance", "Encapsulation", "Overloading"), 2),
            new Trivia("Which annotation checks a method overrides a parent?",
                    List.of("@Overload", "@Override", "@Inherited", "@Abstract"), 1),
            new Trivia("Can a Java interface be instantiated with 'new'?",
                    List.of("Yes, always", "Only if it has fields", "No, never directly", "Only in main()"), 2),
            new Trivia("Which keyword lets a class adopt an interface?",
                    List.of("extends", "implements", "inherits", "uses"), 1),
            new Trivia("Choosing an overridden method at runtime is called...",
                    List.of("Dynamic dispatch", "Encapsulation", "Shadowing", "Serialization"), 0),
            new Trivia("Which access modifier limits visibility to the same class?",
                    List.of("protected", "public", "private", "default"), 2),
            new Trivia("Same method name with different parameter lists is...",
                    List.of("Overriding", "Overloading", "Abstraction", "Casting"), 1),
            new Trivia("A class with at least one unimplemented method must be...",
                    List.of("final", "static", "abstract", "synchronized"), 2),
            new Trivia("Which keyword lets a subclass inherit from a parent class?",
                    List.of("implements", "extends", "imports", "supers"), 1),
            new Trivia("Treating a Subclass object as its Parent type is called...",
                    List.of("Polymorphism", "Boxing", "Recursion", "Inlining"), 0),
            new Trivia("Which keyword refers to the current object instance?",
                    List.of("self", "super", "this", "me"), 2),
            new Trivia("Where are object instances allocated at runtime in Java?",
                    List.of("The Stack", "The Heap", "Registers", "Constant Pool"), 1)
    );

    private static final Random RANDOM = new Random();
    private static final java.util.List<Trivia> REMAINING = new java.util.ArrayList<>();
    private static Trivia lastTrivia;

    private static Trivia nextTrivia() {
        if (REMAINING.isEmpty()) {
            REMAINING.addAll(POOL);
            java.util.Collections.shuffle(REMAINING, RANDOM);
            if (REMAINING.size() > 1 && REMAINING.get(REMAINING.size() - 1) == lastTrivia) {
                java.util.Collections.swap(REMAINING, 0, REMAINING.size() - 1);
            }
        }
        lastTrivia = REMAINING.remove(REMAINING.size() - 1);
        return lastTrivia;
    }

    private final GameState nextState;
    private final Trivia trivia;
    private final Item reward;
    private final ChoiceBox choiceBox = new ChoiceBox();
    private final Hud hud;
    private final ScreenEffect vhs = new ScreenEffect(GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT, 0.35f, false);

    private boolean answered;
    private String resultText = "";
    private Color resultColor = UiTheme.CREAM;
    private int lastMouseX = -1;
    private int lastMouseY = -1;

    public BonusQuizState(StateManager manager, GameState nextState, boolean rewardKey) {
        super(manager);
        this.nextState = nextState;
        this.trivia = nextTrivia();
        this.reward = rewardKey ? new AnswerKey() : new ClueScroll();
        this.hud = new Hud(manager.getGauge(), List.of());

        choiceBox.setChoices(trivia.choices());
        choiceBox.setBounds(140, 260, 488);
    }

    @Override
    public void onEnter() {
        Sound.playBgm("/sounds/bgm_tv_wall.wav");
    }

    @Override
    public void update() {
        vhs.update();
        hud.update();
        InputHandler input = manager.getInput();
        MouseInput mouse = manager.getMouse();

        if (answered) {
            if (input.wasPressed(Action.CONFIRM) || mouse.wasClicked()) {
                Sound.playSfx("/sounds/click.wav");
                manager.setState(nextState);
            }
            return;
        }

        if (input.wasPressed(Action.UP)) {
            choiceBox.move(-1);
            Sound.playSfx("/sounds/click.wav");
        } else if (input.wasPressed(Action.DOWN)) {
            choiceBox.move(1);
            Sound.playSfx("/sounds/click.wav");
        } else if (input.wasPressed(Action.CONFIRM)) {
            submit(choiceBox.getSelected());
            return;
        }

        int mx = mouse.getX();
        int my = mouse.getY();
        boolean moved = mx != lastMouseX || my != lastMouseY;
        lastMouseX = mx;
        lastMouseY = my;

        int hovered = choiceBox.choiceAt(mx, my);
        if (hovered >= 0 && moved) {
            choiceBox.setSelected(hovered);
        }
        if (hovered >= 0 && mouse.wasClicked()) {
            submit(hovered);
        }
    }

    private void submit(int picked) {
        answered = true;
        if (picked == trivia.correctIndex()) {
            Sound.playSfx("/sounds/hit.wav");
            boolean added = manager.getBackpack().addItem(reward);
            resultColor = new Color(140, 240, 165);
            resultText = added
                    ? "Correct! +1 " + reward.getName() + " added to your Backpack."
                    : "Correct! Your " + reward.getName() + " slot is already full.";
        } else {
            Sound.playSfx("/sounds/wrong.wav");
            resultColor = new Color(255, 110, 120);
            resultText = "Incorrect — Answer: " + trivia.choices().get(trivia.correctIndex()) + ".";
        }
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D scene = vhs.beginScene();
        scene.setColor(new Color(10, 14, 22));
        scene.fillRect(0, 0, GamePanel.SCREEN_WIDTH, GamePanel.SCREEN_HEIGHT);

        int bx = 104;
        int by = 110;
        int bw = 560;
        int bh = 370;
        UiTheme.panel(scene, bx, by, bw, bh, new Color(14, 24, 34), UiTheme.TEAL);

        int cx = GamePanel.SCREEN_WIDTH / 2;
        scene.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        UiTheme.centeredText(scene, "SUPPLY QUIZ — EARN " + reward.getName().toUpperCase(), cx, by + 38, UiTheme.CREAM);

        scene.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        UiTheme.centeredText(scene, "Answer right to stock up before the next boss!", cx, by + 64, UiTheme.CREAM_DIM);

        scene.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        UiTheme.centeredText(scene, trivia.question(), cx, by + 112, Color.WHITE);

        choiceBox.draw(scene);

        if (answered) {
            scene.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
            UiTheme.centeredText(scene, resultText, cx, by + bh - 48, resultColor);
            scene.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            UiTheme.centeredText(scene, "Press ENTER or click to continue", cx, by + bh - 22, UiTheme.CREAM_DIM);
        } else {
            scene.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            UiTheme.centeredText(scene, "UP/DOWN + ENTER or click an option", cx, by + bh - 22, UiTheme.CREAM_DIM);
        }

        hud.draw(scene);
        hud.drawToolSlots(scene, manager.getBackpack(), manager.getAiAssistant(),
                manager.getRebirthManager().getRebirthCount(), "");
        vhs.present(g);
    }
}
