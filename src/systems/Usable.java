package systems;

import challenge.Challenge;
import exception.ToolLockedException;

/**
 * Contract for items or tools that can be activated during gameplay.
 */
public interface Usable {

    String useOnChallenge(Challenge currentChallenge) throws ToolLockedException;
}
