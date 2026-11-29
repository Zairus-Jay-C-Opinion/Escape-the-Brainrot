package systems;

import challenge.Challenge;
import exception.ToolLockedException;

/**
 * Consumable item that provides a clue for the current challenge.
 */
public class ClueScroll extends Item {

    public ClueScroll() {
        super("Clue Scroll", "Reveals a helpful clue for the current challenge.");
    }

    @Override
    public String useOnChallenge(Challenge currentChallenge) throws ToolLockedException {
        if (currentChallenge == null) {
            return "No active challenge to inspect.";
        }
        return "Clue [" + currentChallenge.getDifficulty() + "]: " + currentChallenge.getExplanation();
    }
}
