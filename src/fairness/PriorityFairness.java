package fairness;

import interfaces.FairnessStrategy;
import passenger.Passenger;

import java.util.List;

public class PriorityFairness implements FairnessStrategy {

    @Override
    public Passenger select(List<Passenger> candidates) {
        Passenger best = candidates.getFirst();
        for (Passenger p : candidates) {
            if (p.getTask().getPriority().getLevel() > best.getTask().getPriority().getLevel()) {
                best = p;
            }
        }
        return best;
    }
    @Override
    public String getStrategyName() { return "PRIORITY"; }

}
