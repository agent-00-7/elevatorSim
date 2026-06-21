package elevator;

import ControlCenter.SystemStats;
import ControlCenter.WeightControl;
import building.Building;
import building.FloorQueue;
import interfaces.BreakdownObserver;
import interfaces.ElevatorAccessPolicy;
import interfaces.FairnessStrategy;
import interfaces.Shutdownable;
import passenger.Passenger;


import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;


public abstract class Elevator implements Runnable , Shutdownable {

    private static final AtomicInteger ID_COUNTER = new AtomicInteger(0);
    private static final int    TRAVEL_MS_PER_FLOOR  = 200;
    private static final double BREAKDOWN_PROBABILITY = 0.05;

    private final int id;
    protected final double weightCapacity;
    protected final ElevatorAccessPolicy accessPolicy;
    protected FairnessStrategy fairnessStrategy;
    private BreakdownObserver breakdownObserver;
    private WeightControl WeightController;
    private volatile int currentFloor;
    private volatile boolean broken;
    private volatile boolean repaired;
    private volatile boolean shutdownRequested;
    private int direction;
    private Passenger currentPassenger;
    private int passengerDestination;
    private final Random rng = new Random();


    protected Elevator(double weightCapacity, ElevatorAccessPolicy accessPolicy, FairnessStrategy fairnessStrategy) {
        this.id = ID_COUNTER.getAndIncrement();
        this.weightCapacity   = weightCapacity;
        this.accessPolicy     = accessPolicy;
        this.fairnessStrategy = fairnessStrategy;
        this.currentFloor     = 0;
        this.direction        = 1;
    }

    public void setBreakdownObserver(BreakdownObserver observer) {
        this.breakdownObserver = observer;
    }
    public void setWeightController(WeightControl wc) {
        this.WeightController = wc;
    }


    private boolean shouldBreakdown() {
        return !broken && (rng.nextDouble() < BREAKDOWN_PROBABILITY);
    }


    private void moveOneFloor(int numFloors) throws InterruptedException {
        if (currentFloor >= numFloors - 1) direction = -1;
        if (currentFloor <= 0) direction =  1;

        if (currentPassenger != null) {
            if (passengerDestination > currentFloor) direction =  1;
            else if (passengerDestination < currentFloor) direction = -1;
        }

        int nextFloor = currentFloor + direction;
        Thread.sleep(TRAVEL_MS_PER_FLOOR);
        SystemStats.getInstance().addTravelTime(TRAVEL_MS_PER_FLOOR);
        currentFloor = nextFloor;
    }

    private void performDropOff() {
        System.out.println("[ELEVATOR-" + id + "] dropping off Passenger-" + currentPassenger.getId() + " at floor " + currentFloor);
        if (WeightController != null) {
            WeightController.releaseWeight(currentPassenger.getWeight());
        }
        currentPassenger.notifyArrival(currentFloor);
        currentPassenger = null;
    }

    private void attemptPickup(Building building) {
        FloorQueue queue = building.getFloor(currentFloor).getQueue(id);
        if (queue.isEmpty()) return;

        Passenger candidate = queue.elevatorArrived(fairnessStrategy, accessPolicy, weightCapacity);
        if (candidate == null) return;

        if (WeightController != null) {
            boolean ok = WeightController.tryBoard(candidate.getWeight());
            if (!ok) {
                candidate.markSelected();
                performDropOff();
                queue.enqueue(candidate);
                return;
            }
        }
        currentPassenger = candidate;
        passengerDestination = candidate.getCurrentDestination();

        System.out.println("[ELEVATOR-" + id + "] picked up Passenger-"
                + candidate.getId() + " going to floor " + passengerDestination + " (weight=" + candidate.getWeight() + "kg)");
    }

    private void handleBreakdown() {
        broken  = true;
        repaired = false;
        System.out.println("[ELEVATOR-" + id + "] BROKE DOWN at floor " + currentFloor + "!");

        if (currentPassenger != null) {
            if (WeightController != null)
                WeightController.releaseWeight(currentPassenger.getWeight());
            currentPassenger.notifyDropped(currentFloor);
            currentPassenger = null;
        }

        if (breakdownObserver != null) {
            breakdownObserver.notifyBreakdown(this);
        }
        long deadline = System.currentTimeMillis() + 2_000;
        synchronized (this) {
            while (!repaired && !shutdownRequested) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    System.out.println("[ELEVATOR-" + id + "] Auto-repair (no repairman).");
                    break;
                }
                try {
                    wait(remaining);
                }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        broken = false;
        System.out.println("[ELEVATOR-" + id + "] repaired at floor " + currentFloor + ".");
    }

    public synchronized void repairComplete() {
        this.repaired = true;
        notifyAll();
    }

    @Override
    public void shutdown() {
        shutdownRequested = true;
        synchronized (this) {notifyAll(); }
    }

    @Override
    public boolean isShutdownRequested() { return shutdownRequested; }

    @Override
    public void run() {
        Building building = Building.getInstance();
        int numFloors = building.getNumFloors();

        System.out.println("[ELEVATOR-" + id + "] (" + getType() + ") started." + " Capacity=" + weightCapacity + "kg"
                + " Policy=" + accessPolicy.getPolicyName() + " Fairness=" + fairnessStrategy.getStrategyName());

        while (!shutdownRequested) {
            try {
                if (shouldBreakdown()) {
                    handleBreakdown();
                    if (shutdownRequested) break;
                    continue;
                }
                if (currentPassenger != null && currentFloor == passengerDestination) {
                    performDropOff();
                }

                if (currentPassenger == null && !broken) {
                    attemptPickup(building);
                }

                if (!shutdownRequested) {
                    moveOneFloor(numFloors);
                }

            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        if (currentPassenger != null) {
            performDropOff();
        }
        System.out.println("[ELEVATOR-" + id + "] shut down at floor " + currentFloor);
    }



    protected abstract String getType();

    public int getId(){ return id; }
    public int getCurrentFloor(){ return currentFloor; }
    public boolean   isBroken() { return broken; }
    public ElevatorAccessPolicy getAccessPolicy() { return accessPolicy; }





}
