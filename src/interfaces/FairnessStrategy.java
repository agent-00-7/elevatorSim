package interfaces;

import passenger.Passenger;

import java.util.List;

public interface FairnessStrategy {
    Passenger select(List<Passenger> candidates);
    String getStrategyName();
}
