package racing.model;

public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 240, 140, 4, 50, 26);
    }

    @Override
    public void onCollision() {
        // heavy, just pushes through
        loseSpeed(0.15);
    }

    @Override
    public String getSpecialEffect() {
        return "Obstacles barely slow it down";
    }
}
