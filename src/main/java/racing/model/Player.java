package racing.model;

import java.util.HashSet;
import java.util.Set;

public class Player {

    private final String name;
    private final Vehicle vehicle;

    private int laps;             // finished laps
    private int nextCheckpoint;   // index of the checkpoint we are waiting for

    // what the player is holding down right now
    private boolean gas;
    private boolean brake;
    private boolean left;
    private boolean right;

    // objects the vehicle is standing on, so an effect is not applied every frame
    private final Set<TrackObject> touching = new HashSet<>();

    public Player(String name, Vehicle vehicle) {
        this.name = name;
        this.vehicle = vehicle;
    }

    public void reset() {
        laps = 0;
        nextCheckpoint = 0;
        touching.clear();
        setInput(false, false, false, false);
    }

    public void setInput(boolean gas, boolean brake, boolean left, boolean right) {
        this.gas = gas;
        this.brake = brake;
        this.left = left;
        this.right = right;
    }

    // true only the first time, until the vehicle leaves the object again
    boolean startTouching(TrackObject obj) {
        return touching.add(obj);
    }

    void stopTouching(TrackObject obj) {
        touching.remove(obj);
    }

    void passCheckpoint() {
        nextCheckpoint++;
    }

    void finishLap() {
        laps++;
        nextCheckpoint = 0;
    }

    public String getName() {
        return name;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public int getLaps() {
        return laps;
    }

    public int getNextCheckpoint() {
        return nextCheckpoint;
    }

    public boolean isGas() {
        return gas;
    }

    public boolean isBrake() {
        return brake;
    }

    public boolean isLeft() {
        return left;
    }

    public boolean isRight() {
        return right;
    }
}
