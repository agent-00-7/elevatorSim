package passenger;

import elevator.Elevator;
import model.Role;
import model.Task;

import java.util.List;

public class Porter extends Passenger {

    private final String name;
    private final double cargoWeight; // kg

    public Porter(String name, int age, double weight, double cargoWeight, Task task, List<Elevator> allElevators) {
        super(age, weight, task , Role.PORTER, allElevators);
        this.name = name;
        this.cargoWeight = cargoWeight;
    }
    public double getWeight() {
        return super.getWeight() + cargoWeight;
    }


    @Override
    protected String describe() {
        return "Porter[" + name + ", cargo=" + cargoWeight + "kg]";
    }

}
