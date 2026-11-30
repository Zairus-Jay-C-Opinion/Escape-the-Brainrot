package systems;

import challenge.Challenge;
import exception.ToolLockedException;

/**
 * Abstract base class for consumable items in the player's backpack.
 */
public abstract class Item implements Usable {

    private final String name;
    private final String description;

    protected Item(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public abstract String useOnChallenge(Challenge currentChallenge) throws ToolLockedException;
}
