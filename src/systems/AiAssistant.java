package systems;

import challenge.Challenge;
import engine.Config;
import exception.ToolLockedException;

/**
 * Provides challenge hints during battle while enforcing lock rules and Strain cost.
 */
public class AiAssistant {

    private int usesCount = 0;

    public int getUsesCount() {
        return usesCount;
    }

    public int getStrainCost() {
        return Math.max(0, Config.getAiStrainCost());
    }

    public boolean isLocked(int rebirths, String bossName) {
        int lockThreshold = Config.getAiLockAfterRebirths();
        if (rebirths >= lockThreshold) {
            return true;
        }
        String finalBoss = Config.getAiLockFinalBossName();
        return bossName != null && bossName.equalsIgnoreCase(finalBoss);
    }

    public String assist(Challenge currentChallenge, int rebirths, String bossName)
            throws ToolLockedException {
        if (isLocked(rebirths, bossName)) {
            throw new ToolLockedException(
                    "AI Assistant is locked after " + Config.getAiLockAfterRebirths()
                            + " rebirths or against " + Config.getAiLockFinalBossName() + "."
            );
        }

        usesCount++;
        if (currentChallenge == null) {
            return "AI Assistant: No active challenge right now.";
        }
        return "AI Hint: " + currentChallenge.getExplanation();
    }
}
