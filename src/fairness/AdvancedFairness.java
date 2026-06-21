package fairness;

import interfaces.FairnessStrategy;
import passenger.Passenger;

import java.util.List;

public class AdvancedFairness implements FairnessStrategy {

    private final double weightPriority;
    private final double weightRank;
    private final double weightAge;

    public AdvancedFairness()
    {
        this(6, 4, 2);
    }

    public AdvancedFairness(double weightPriority, double weightRank, double weightAge) {
        double total = weightPriority + weightRank + weightAge;

        this.weightPriority = weightPriority/ total;
        this.weightRank = weightRank/ total;
        this.weightAge = weightAge/ total;
    }

    @Override
    public Passenger select(List<Passenger> candidates) {
        int  maxAge = 1;
        for (Passenger p : candidates) {
            maxAge = Math.max(maxAge, p.getAge());
        }

        Passenger best  = null;
        double bestScore = -1;

        for (Passenger p : candidates) {
            double score = weightPriority*((double) p.getTask().getPriority().getLevel() / 3)
                    + weightRank*((double) p.getRole().getRank()/5)
                    + weightAge*((double) p.getAge()/ maxAge);

            if (score > bestScore) {
                bestScore = score;
                best      = p;
            }
        }
        return best;
    }

    @Override
    public String getStrategyName() {
        return String.format("ADVANCED(p=%.1f,r=%.1f,a=%.1f)", weightPriority, weightRank, weightAge);
    }
}
