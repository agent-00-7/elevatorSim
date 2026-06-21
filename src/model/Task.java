package model;

import java.util.concurrent.atomic.AtomicInteger;

public class Task {
    private static final AtomicInteger COUNTER = new AtomicInteger(0);

    private final String id;
    private final Priority priority;
    private final int targetFloor;
    private final long durationMs;
    private volatile boolean completed;

    public Task(Priority priority, int targetFloor, long durationMs) {
        this.id         = "TASK-" + COUNTER.incrementAndGet();
        this.priority   = priority;
        this.targetFloor = targetFloor;
        this.durationMs = durationMs;
        this.completed  = false;
    }

    public void execute() {
        try {
            Thread.sleep(durationMs);
            this.completed = true;
            System.out.println("[TASK] " + id + " completed after " + durationMs + "ms");
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[TASK] " + id + " interrupted.");
        }
    }
    public String getId() {
        return id;
    }

    public Priority getPriority() {
        return priority;
    }

    public int getTargetFloor() {
        return targetFloor;
    }


    public boolean isCompleted() {
        return completed;
    }
}
