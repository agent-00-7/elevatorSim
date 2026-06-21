package passenger;

import elevator.Elevator;
import model.Role;
import model.Task;

import java.util.List;

public class Professor extends Passenger {

    private final String name;

    public Professor(String name, int age, double weight, Task task, List<Elevator> allElevators) {
        super(age, weight, task, Role.PROFESSOR, allElevators);
        this.name = name;
    }

    @Override
    protected String describe() {
        return "Professor[" + name + "]";
    }
}
