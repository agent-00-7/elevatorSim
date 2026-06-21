package ControlCenter;

import building.Building;
import elevator.CargoElevator;
import elevator.Elevator;
import elevator.NormalElevator;
import elevator.VIPElevator;
import fairness.AdvancedFairness;
import fairness.AgeFairness;
import fairness.PriorityFairness;
import fairness.RankFairness;
import interfaces.FairnessStrategy;
import model.Priority;
import model.Role;
import model.Task;
import passenger.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ElevatorController {
    private static final int NUM_PASSENGERS = 2;
    private static final double WEIGHT_LIMIT_KG = 2_000.0; // bonus

    private final List<Elevator> elevators   = new ArrayList<>();
    private final List<Passenger> passengers  = new ArrayList<>();
    private final List<Thread> threads = new ArrayList<>();
    private final Repair repair = new Repair();
    private final WeightControl wc;
    private final int numFloors;
    private final Random rng = new Random();

    private static ElevatorController instance;

    private ElevatorController(int numElevators , int numFloors) {
        this.numFloors = numFloors;
        wc = new WeightControl(WEIGHT_LIMIT_KG);
        Building.initialize(numFloors, numElevators);
        System.out.println("[CONTROLLER] Building initialized: " + numFloors + " floors, " + numElevators + " elevators.");

        createElevators(numElevators);
        createPassengers();

        System.out.println("[CONTROLLER] Created " + elevators.size() + " elevators and " + passengers.size() + " passengers.");
    }

    public static synchronized ElevatorController getInstance(int numFloors, int numElevators) {
        if (instance == null) {
            instance = new ElevatorController(numFloors, numElevators);
        }
        return instance;
    }
    private void createElevators(int total) {
        List<String> types = new ArrayList<>();
        String[] cycle = {"PUBLIC", "VIP", "CARGO"};
        if (total >= 3) {
            types.add("PUBLIC");
            types.add("VIP");
            types.add("CARGO");
            for (int i = 3; i < total; i++) types.add(cycle[i % 3]);
        }
        else {
            for(int i = 0; i < total; i++) types.add(cycle[i]);
        }

        FairnessStrategy[] strategies = {
                new PriorityFairness(),
                new RankFairness(),
                new AgeFairness(),
                new AdvancedFairness()
        };

        for (int i = 0; i < total; i++) {
            FairnessStrategy fs = strategies[ i%4 ];
            Elevator e;
            switch (types.get(i)) {
                case "VIP" -> e   = new VIPElevator(fs);
                case "CARGO" -> e = new CargoElevator(fs);
                default -> e      = new NormalElevator(fs);
            }
            e.setBreakdownObserver(repair);
            e.setWeightController(wc);
            elevators.add(e);
            System.out.println("[CONTROLLER] Created Elevator-" + e.getId() + " type =" + types.get(i) + " fairness =" + fs.getStrategyName());
        }
    }

    private void createPassengers() {
        String[] firstNames = {
                "Ali", "Sara", "Mohammad", "Fatemeh", "Reza", "Maryam",
                "Hossein", "Zahra", "Mehdi", "Narges", "Amir", "Leila",
                "Farzam" , "Erfan" , "Mehrani" , "Amirreza"
        };

        Role[] roles = Role.values();

        for (int i = 0; i < ElevatorController.NUM_PASSENGERS; i++) {
            String name = firstNames[rng.nextInt(firstNames.length)] + "-" + (i + 1);
            int  age    = 18 + rng.nextInt(82);
            double weight = 50.0 + rng.nextInt(71);

            Priority priority   = Priority.values()[rng.nextInt(Priority.values().length)];
            int taskFloor  = 1 + rng.nextInt(numFloors -1);
            long durationMs = 100 + rng.nextInt(500);
            Task task = new Task(priority, taskFloor, durationMs);

            Role role = roles[i % roles.length];
            Passenger p = buildPassenger(name, age, weight, task, role);//next func
            passengers.add(p);

            System.out.println("[CONTROLLER] Created " + role + " " + name + " age=" + age + " weight=" + weight + "kg" +
                    " task=" + task.getId() + "-floor" + taskFloor + " priority=" + priority);
        }
    }

    private Passenger buildPassenger(String name, int age, double weight, Task task, Role role) {
        return switch (role) {
            case PROFESSOR   -> new Professor(name, age, weight, task, elevators);
            case ACADEMIC_VP -> new AcademicVP(name, age, weight, task, elevators);
            case PORTER      -> new Porter(name, age, weight, rng.nextInt(201), task, elevators);
            case REPAIRMAN   -> new Repairman(name, age, weight, task, elevators, repair);
            default          -> new Student(name, age, weight, task, elevators);
        };
    }

    public void start() {
        System.out.println("\n[CONTROLLER] Starting simulation...\n");

        for (Elevator e : elevators) {
            Thread t = new Thread(e, "Elevator-" + e.getId());
            threads.add(t);
            t.start();
        }

        for (Passenger p : passengers) {
            Thread t = new Thread(p, "Passenger-" + p.getId());
            threads.add(t);
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            t.start();
        }
    }

    public void shutdown() {

        passengers.forEach(Passenger::shutdown);
        elevators.forEach(Elevator::shutdown);
        threads.forEach(Thread::interrupt);
        for (Thread t : threads) {
            try {
                t.join(3_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("[CONTROLLER] All threads stopped.");
        printReport();
    }
    public void printReport() {
        SystemStats.getInstance().printReport();
    }

}
