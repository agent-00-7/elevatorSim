package ControlCenter;

import java.util.ArrayList;

import java.util.List;

public class SystemStats {

    private static SystemStats instance;

    private final List<String> completedTaskIds;

    private SystemStats() {

        this.completedTaskIds  = new ArrayList<>();
    }

    public static synchronized SystemStats getInstance() {
        if (instance == null) instance = new SystemStats();
        return instance;
    }


    public synchronized void recordCompletedTask(String taskId) {
        completedTaskIds.add(taskId);
        System.out.println("[STATS] Completed: " + taskId + " | Total done: " + completedTaskIds.size());
    }

    public synchronized void printReport() {
        System.out.println();
        System.out.println("         ELEVATOR SYSTEM REPORT          ");
        System.out.println ("Completed tasks   : "+ completedTaskIds.size());
        System.out.println("Task IDs:");
        for (String id : completedTaskIds) {
            System.out.println( id);
        }
    }

}
