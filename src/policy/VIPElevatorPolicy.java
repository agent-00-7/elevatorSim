package policy;

import interfaces.ElevatorAccessPolicy;
import model.Role;
import passenger.Passenger;

public class VIPElevatorPolicy implements ElevatorAccessPolicy {

    @Override
    public boolean canBoard(Passenger passenger) {
        Role role = passenger.getRole();
        return role == Role.PROFESSOR || role == Role.ACADEMIC_VP;
    }

    @Override
    public String getPolicyName() { return "VIP"; }
}