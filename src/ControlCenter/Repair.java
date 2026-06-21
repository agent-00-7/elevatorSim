package ControlCenter;

import elevator.Elevator;
import interfaces.BreakdownObserver;
import passenger.Repairman;

import java.util.ArrayDeque;
import java.util.Queue;

public class Repair implements BreakdownObserver {

    private final Queue<Repairman> Repairmen = new ArrayDeque<>();

    public synchronized void registerRepairman(Repairman repairman) {
        Repairmen.add(repairman);
        System.out.println("[REPAIR] Repairman-" + repairman.getId() + " registered." );
        notifyAll();
    }

    @Override
    public synchronized void notifyBreakdown(Elevator brokenElevator) {
        System.out.println("[REPAIR] Elevator-" + brokenElevator.getId() + " reported breakdown at floor " +
                brokenElevator.getCurrentFloor() + ". Waiting for repairman.");

        while (Repairmen.isEmpty()) {
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        Repairman repairman = Repairmen.poll();
        System.out.println("[REPAIR] Dispatching Repairman-" + repairman.getId() + " to Elevator-" + brokenElevator.getId());

        Thread repairThread = new Thread(() -> {repairman.repair(brokenElevator);
            synchronized (Repair.this) {
                Repairmen.add(repairman);
                notifyAll();
            }
            }, "RepairThread-E" + brokenElevator.getId());
        repairThread.setDaemon(true);
        repairThread.start();
    }
}
