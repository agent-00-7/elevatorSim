package interfaces;


import elevator.Elevator;

public interface BreakdownObserver {

    void notifyBreakdown(Elevator brokenElevator);
}
