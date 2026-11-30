package systems;

import challenge.Challenge;
import exception.ToolLockedException;

/**
 * Consumable item that reveals the solution for the current challenge.
 */
public class AnswerKey extends Item {

    public AnswerKey() {
        super("Answer Key", "Reveals the answer for the current challenge.");
    }

    @Override
    public String useOnChallenge(Challenge currentChallenge) throws ToolLockedException {
        if (currentChallenge == null) {
            return "No active challenge to unlock.";
        }
        return "Answer Key: " + currentChallenge.getExplanation();
    }
}
