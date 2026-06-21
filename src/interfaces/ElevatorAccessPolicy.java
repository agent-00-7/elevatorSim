package interfaces;

import passenger.Passenger;

public interface ElevatorAccessPolicy {

    boolean canBoard(Passenger passenger);

    String getPolicyName();
}
