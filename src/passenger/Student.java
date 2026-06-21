package passenger;

import elevator.Elevator;
import model.Role;
import model.Task;

import java.util.List;

public class Student extends Passenger {
    private final String name;

    public Student(String name, int age, double weight, Task task, List<Elevator> allElevators) {
        super(age, weight, task, Role.STUDENT, allElevators);
        this.name = name;
    }

    @Override
    protected String describe() {
        return "Student[" + name + "]";
    }

}
