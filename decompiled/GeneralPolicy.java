/*
 * Decompiled with CFR 0.152.
 */
import java.util.Map;

class GeneralPolicy
implements ScoringPolicy {
    private Map<String, Double> weights;

    public GeneralPolicy(Map<String, Double> map) {
        this.weights = map;
    }

    @Override
    public double computeScore(Applicant applicant) {
        return applicant.getScore10() * this.weights.get("w10") + applicant.getScore12() * this.weights.get("w12") + applicant.getEntranceScore() * this.weights.get("went");
    }
}
