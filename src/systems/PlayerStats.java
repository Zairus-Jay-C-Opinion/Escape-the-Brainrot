package systems;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Running totals for the current playthrough (bosses defeated, per-concept accuracy, AI and item usage).
 */
public class PlayerStats {

    private int bossesDefeated;
    private int correctAnswers;
    private int wrongAnswers;
    private int aiUses;
    private int itemUses;
    private final Map<String, int[]> conceptTotals = new LinkedHashMap<>();

    public void recordCorrectAnswer() {
        correctAnswers++;
    }

    public void recordWrongAnswer() {
        wrongAnswers++;
    }

    public void recordAnswer(String concept, boolean correct) {
        if (correct) {
            correctAnswers++;
        } else {
            wrongAnswers++;
        }
        String key = (concept != null && !concept.isBlank()) ? concept : "General";
        int[] counts = conceptTotals.computeIfAbsent(key, k -> new int[2]);
        counts[correct ? 0 : 1]++;
    }

    public void recordAiUse() {
        aiUses++;
    }

    public void recordItemUse() {
        itemUses++;
    }

    public void recordBossDefeated() {
        bossesDefeated++;
    }

    public int getBossesDefeated() {
        return bossesDefeated;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getWrongAnswers() {
        return wrongAnswers;
    }

    public int getAiUses() {
        return aiUses;
    }

    public int getItemUses() {
        return itemUses;
    }

    public int getAccuracyPercent() {
        int total = correctAnswers + wrongAnswers;
        return total == 0 ? 100 : (int) Math.round(100.0 * correctAnswers / total);
    }

    public Map<String, int[]> getConceptTotals() {
        return Collections.unmodifiableMap(conceptTotals);
    }
}
