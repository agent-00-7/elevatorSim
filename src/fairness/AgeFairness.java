package fairness;

import interfaces.FairnessStrategy;
import passenger.Passenger;

import java.util.List;

public class AgeFairness implements FairnessStrategy {

    @Override
    public Passenger select(List<Passenger> ps) {
        Passenger oldest = ps.getFirst();
        for (Passenger p : ps) {
            if (p.getAge() > oldest.getAge()) {
                oldest = p;
            }
        }
        return oldest;
    }

    @Override
    public String getStrategyName() { return "AGE"; }

}


