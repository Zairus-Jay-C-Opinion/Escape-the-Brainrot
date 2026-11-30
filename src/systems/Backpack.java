package systems;

import challenge.Challenge;
import engine.Config;
import exception.ToolLockedException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Encapsulates the player's consumable items and enforces slot limits and lock rules.
 */
public class Backpack {

    private final Map<String, Integer> counts = new LinkedHashMap<>();
    private final Map<String, Item> registry = new LinkedHashMap<>();
    private final int maxPerSlot;

    public Backpack() {
        this.maxPerSlot = Math.max(1, Config.getMaxItemPerSlot());
        registerStartingItems();
    }

    private void registerStartingItems() {
        registerItem(new ClueScroll(), Config.getStartClueScrolls());
        registerItem(new AnswerKey(), Config.getStartAnswerKeys());
    }

    private void registerItem(Item item, int initialCount) {
        if (item == null) {
            return;
        }
        registry.put(item.getName(), item);
        counts.put(item.getName(), clampCount(initialCount));
    }

    private int clampCount(int count) {
        return Math.max(0, Math.min(maxPerSlot, count));
    }

    public int getCount(String itemName) {
        return counts.getOrDefault(itemName, 0);
    }

    public int getMaxPerSlot() {
        return maxPerSlot;
    }

    public boolean addItem(Item item) {
        if (item == null) {
            return false;
        }
        String name = item.getName();
        registry.putIfAbsent(name, item);
        int current = getCount(name);
        if (current >= maxPerSlot) {
            return false;
        }
        counts.put(name, current + 1);
        return true;
    }

    public String useItem(String itemName, Challenge currentChallenge, boolean isLocked, String lockReason)
            throws ToolLockedException {
        if (isLocked) {
            throw new ToolLockedException(
                    (lockReason == null || lockReason.isBlank())
                            ? "Items are locked right now."
                            : lockReason
            );
        }

        int current = getCount(itemName);
        if (current <= 0) {
            return "No " + itemName + " left in backpack.";
        }

        Item item = registry.get(itemName);
        if (item == null) {
            return "Unknown item: " + itemName;
        }

        String result = item.useOnChallenge(currentChallenge);
        counts.put(itemName, current - 1);
        return result;
    }
}
