package elevator;

import interfaces.FairnessStrategy;
import policy.PublicElevatorPolicy;

public class NormalElevator extends Elevator {

    public NormalElevator(FairnessStrategy fairnessStrategy) {
        super(300.0, new PublicElevatorPolicy(), fairnessStrategy);
    }

    @Override
    protected String getType() { return "PUBLIC"; }
}
