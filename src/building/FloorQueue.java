package building;

import interfaces.ElevatorAccessPolicy;
import interfaces.FairnessStrategy;
import passenger.Passenger;

import java.util.ArrayList;
import java.util.List;

public class FloorQueue {
    private final int floorNumber;
    private final int elevatorId;
    private final List<Passenger> waiting;

    public FloorQueue(int floorNumber, int elevatorId) {
        this.floorNumber = floorNumber;
        this.elevatorId  = elevatorId;
        this.waiting     = new ArrayList<>();
    }

    public synchronized void enqueue(Passenger passenger) {
        waiting.add(passenger);
        System.out.println("[QUEUE] Passenger-" + passenger.getId() + " joined queue of Elevator-" + elevatorId + " at floor " + floorNumber);
    }


    public synchronized boolean isEmpty() {
        return waiting.isEmpty();
    }

    public synchronized void waitForSelection(Passenger passenger, long timeoutMs) throws InterruptedException {
        if (timeoutMs > 0) {
            long deadline = System.currentTimeMillis() + timeoutMs;
            while (passenger.isSelected() && !passenger.isShutdownRequested()) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    waiting.remove(passenger);
                    passenger.onQueueTimeout();
                    return;
                }
                wait(remaining);
            }
        } else {
            while (passenger.isSelected() && !passenger.isShutdownRequested()) {
                wait();
            }
        }
    }

    public synchronized Passenger elevatorArrived(FairnessStrategy strategy, ElevatorAccessPolicy policy, double availableWeightLimit) {
        List<Passenger> eligible = new ArrayList<>();
        for (Passenger p : waiting) {
            if (policy.canBoard(p) && p.getWeight() <= availableWeightLimit) {
                eligible.add(p);
            }
        }

        if (eligible.isEmpty()) return null;

        Passenger selected = strategy.select(eligible);
        selected.markSelected();
        waiting.remove(selected);
        notifyAll();
        return selected;
    }


}
