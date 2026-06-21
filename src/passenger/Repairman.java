package passenger;

import ControlCenter.Repair;
import elevator.Elevator;
import model.Role;
import model.Task;

import java.util.List;

public class Repairman extends Passenger{

    private static final long REPAIR_DURATION_MS = 4_000; // time to fix an elevator

    private final String name;
    private final Repair repair;

    public Repairman(String name, int age, double weight, Task task, List<Elevator> allElevators, Repair repair) {
        super(age, weight, task, Role.REPAIRMAN, allElevators);
        this.name          = name;
        this.repair = repair;
    }

    @Override
    public void run() {
        System.out.println("[REPAIRMAN] " + describe() + " ready for duty.");
        repair.registerRepairman(this);
        super.run();
    }

    public void repair(Elevator brokenElevator) {
        System.out.println("[REPAIRMAN] " + describe() + " repairing Elevator-" + brokenElevator.getId() + " at floor " + brokenElevator.getCurrentFloor());
        try {
            Thread.sleep(REPAIR_DURATION_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        brokenElevator.repairComplete();
        System.out.println("[REPAIRMAN] " + describe() + " finished repairing Elevator-" + brokenElevator.getId());
    }

    @Override
    protected String describe() {
        return "Repairman[" + name + "]";
    }
}
