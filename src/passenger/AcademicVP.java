package passenger;

import elevator.Elevator;
import model.Role;
import model.Task;

import java.util.List;

public class AcademicVP extends Passenger{

    private final String name;

    public AcademicVP(String name, int age, double weight, Task task, List<Elevator> allElevators) {
        super(age, weight, task, Role.ACADEMIC_VP, allElevators);
        this.name = name;
    }

    @Override
    protected String describe() {
        return "AcademicVP[" + name + "]";
    }
}
