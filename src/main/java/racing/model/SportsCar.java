package racing.model;

public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 340, 230, 6, 40, 20);
    }

    @Override
    public void onCollision() {
        // fast but twitchy: gets thrown off line and can't steer for a moment
        loseSpeed(0.45);
        double kick = 15 + Math.random() * 20;
        if (Math.random() < 0.5) {
            kick = -kick;
        }
        knockHeading(kick);
        startSlide(0.7);
    }

    @Override
    public String getSpecialEffect() {
        return "Loses control after hitting an obstacle";
    }
}
