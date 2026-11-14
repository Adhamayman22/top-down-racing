package racing.model;

// a cone. stays on the track after it is hit
public class Obstacle extends TrackObject {

    public Obstacle(double x, double y) {
        super(Area.centered(x, y, 20, 20));
    }

    @Override
    public void applyEffect(Vehicle v) {
        // every vehicle decides for itself how bad the hit is
        v.onCollision();
    }

    @Override
    public String getKind() {
        return "obstacle";
    }
}
