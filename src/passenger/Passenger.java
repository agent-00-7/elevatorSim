package passenger;

import ControlCenter.SystemStats;
import building.Building;
import building.FloorQueue;
import elevator.Elevator;
import interfaces.Shutdownable;
import model.Role;
import model.Task;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public abstract class Passenger implements Runnable, Shutdownable {

    private static final AtomicInteger ID_COUNTER = new AtomicInteger(0);

    private final int  id;
    private final int  age;
    private final double weight;
    private final Task task;
    private final model.Role role;

    private volatile int currentFloor;
    private volatile boolean selected;
    private volatile boolean reachedDestination;
    private volatile boolean droppedMidWay;
    private volatile boolean queueTimeout;
    private volatile boolean shutdownRequested;

    private final List<Elevator> allElevators;

    protected Passenger(int age, double weight, Task task, Role role, List<Elevator> allElevators) {
        this.id  = ID_COUNTER.incrementAndGet();
        this.age = age;
        this.task= task;
        this.role= role;
        this.weight = weight;
        this.allElevators = allElevators;
        this.currentFloor = 0;
    }

    private static final long QUEUE_TIMEOUT_MS = 10_000;


    private void travelToFloor(int targetFloor) throws InterruptedException {
        if (currentFloor == targetFloor) return;

        while (currentFloor != targetFloor && !shutdownRequested) {

            List<Elevator> eligible = getEligibleElevators();

            if (eligible.isEmpty()) {
                Thread.sleep(500);
                continue;
            }

            Elevator chosen = pickElevator(eligible);
            FloorQueue queue = Building.getInstance().getFloor(currentFloor).getQueue(chosen.getId());

            selected = false;
            queueTimeout = false;
            droppedMidWay = false;
            queue.enqueue(this);

            System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") waiting in queue of Elevator-" + chosen.getId() + " at floor " + currentFloor);

            queue.waitForSelection(this, QUEUE_TIMEOUT_MS);

            if (queueTimeout) {
                System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") timed out – switching queue at floor " + currentFloor);
                continue;
            }

            if (!selected || shutdownRequested) continue;

            System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") boarded Elevator-" + chosen.getId() + " at floor " + currentFloor);
            synchronized (this) {
                while (!reachedDestination && !shutdownRequested) {
                    wait();
                }
                reachedDestination = false;
            }

            if (droppedMidWay) {
                System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") was dropped at floor " + currentFloor + " (breakdown). Rejoining queue.");
                droppedMidWay = false;
                selected = false;
            }
        }
    }

    protected List<Elevator> getEligibleElevators() {
        List<Elevator> result = new ArrayList<>();

        for (Elevator e : allElevators) {
            if (!e.isBroken() && e.getAccessPolicy().canBoard(this)) {
                result.add(e);
            }
        }
        return result;
    }
    private Elevator pickElevator(List<Elevator> eligible) {
        Random rng = new Random();
        return eligible.get(rng.nextInt(eligible.size()));
    }

    public synchronized void notifyArrival(int floor) {
        this.currentFloor= floor;
        this.reachedDestination = true;
        notifyAll();
        System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") arrived at floor " + floor + ".");
    }

    public synchronized void notifyDropped(int floor) {
        this.currentFloor = floor;
        this.selected= false;
        this.droppedMidWay = true;
        this.reachedDestination = true;
        notifyAll();
        System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") DROPPED at floor " + floor + " due to elevator breakdown!");
    }

    public synchronized void onQueueTimeout() {
        this.queueTimeout = true;
        notifyAll();
    }

    public void markSelected() {
        this.selected = true;
    }
    public int getCurrentDestination() {
        return task.isCompleted() ? 0 : task.getTargetFloor();
    }

    @Override
    public void run() {
        try {
            System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") entered. Task="
                    + task.getId() + " on floor " + task.getTargetFloor() + " priority=" + task.getPriority());

            if (!shutdownRequested) { travelToFloor(task.getTargetFloor()) ;}


            if (!shutdownRequested && currentFloor == task.getTargetFloor()) {
                System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") performing " + task.getId());

                task.execute();
                if (task.isCompleted()) {
                    SystemStats.getInstance().recordCompletedTask(task.getId());
                }
            }

            if (!shutdownRequested && currentFloor != 0) {
                travelToFloor(0);
            }
            System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") left the building.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[PASSENGER] " + describe() + " (id=" + id + ") interrupted.");
        }
    }

    @Override
    public void shutdown() {
        this.shutdownRequested = true;
        synchronized (this) { notifyAll(); }
    }

    @Override
    public boolean isShutdownRequested() { return shutdownRequested; }

    protected abstract String describe();
    public int getId() {
        return id;
    }
    public int getAge() {
        return age;
    }
    public double getWeight() {
        return weight;
    }
    public Task getTask() {
        return task;
    }
    public Role getRole() {
        return role;
    }

    public boolean isSelected() {
        return !selected;
    }

}
