package building;

public class Building {
    private static Building instance;

    private final int numFloors;
    private final Floor[] floors;

    private Building(int numFloors, int numElevators) {
        this.numFloors    = numFloors;
        this.floors       = new Floor[numFloors];
        for (int i = 0; i < numFloors; i++) {
            floors[i] = new Floor(i, numElevators);
        }
    }

    public static synchronized void initialize(int numFloors, int numElevators) {
        if (instance == null) {
            instance = new Building(numFloors, numElevators);
        }
    }

    public static synchronized Building getInstance() {
        if (instance == null) throw new IllegalStateException("Building not initialized.");
        return instance;
    }


    public Floor getFloor(int index) {
        if (index < 0 || index >= numFloors) throw new IllegalArgumentException("Invalid floor: " + index);
        return floors[index];
    }

    public int getNumFloors()    { return numFloors; }
}
