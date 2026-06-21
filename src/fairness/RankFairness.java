package fairness;

import interfaces.FairnessStrategy;
import passenger.Passenger;

import java.util.List;

public class RankFairness implements FairnessStrategy {

    @Override
    public Passenger select(List<Passenger> candidates) {
        Passenger best = candidates.getFirst();
        for (Passenger p : candidates) {
            if (p.getRole().getRank() > best.getRole().getRank()) {
                best = p;
            }
        }
        return best;
    }
    @Override
    public String getStrategyName() { return "RANK"; }

}
