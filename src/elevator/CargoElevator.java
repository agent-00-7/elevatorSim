package elevator;


import interfaces.FairnessStrategy;
import policy.CargoElevatorPolicy;

public class CargoElevator extends Elevator {

    public CargoElevator(FairnessStrategy fairnessStrategy) {
        super(1_000, new CargoElevatorPolicy(), fairnessStrategy);
    }

    @Override
    protected String getType() {
        return "CARGO";
    }
}