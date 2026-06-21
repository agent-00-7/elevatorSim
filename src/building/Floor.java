package building;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Floor {

    private final Map<Integer, FloorQueue> queues;

    public Floor(int floorNumber, int numElevators) {
        Map<Integer, FloorQueue> map = new HashMap<>();
        for (int i = 0; i < numElevators; i++) {
            map.put(i, new FloorQueue(floorNumber, i));
        }
        this.queues = Collections.unmodifiableMap(map);
    }

    public FloorQueue getQueue(int elevatorId) {
        FloorQueue q = queues.get(elevatorId);
        if (q == null) throw new IllegalArgumentException("No elevator with id " + elevatorId);
        return q;
    }

}