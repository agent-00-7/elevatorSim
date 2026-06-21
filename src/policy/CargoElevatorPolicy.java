package policy;

import interfaces.ElevatorAccessPolicy;
import model.Role;
import passenger.Passenger;

public class CargoElevatorPolicy implements ElevatorAccessPolicy {

    @Override
    public boolean canBoard(Passenger passenger) {
        return passenger.getRole() == Role.PORTER;
    }

    @Override
    public String getPolicyName() { return "CARGO"; }

}
