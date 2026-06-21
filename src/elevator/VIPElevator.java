package elevator;


import interfaces.FairnessStrategy;
import policy.VIPElevatorPolicy;

public class VIPElevator extends Elevator  {

    public VIPElevator(FairnessStrategy fairnessStrategy) {

        super(200.0, new VIPElevatorPolicy(), fairnessStrategy);
    }

    @Override
    protected String getType() { return "VIP"; }

}
