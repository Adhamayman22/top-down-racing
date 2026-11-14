package racing.model;

public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 290, 185, 9, 32, 12);
    }

    @Override
    public void onCollision() {
        // light, so it nearly stops
        loseSpeed(0.8);
    }

    @Override
    public String getSpecialEffect() {
        return "Turns fast, but obstacles cost a lot of speed";
    }
}
