package racing.model;

public class Boost extends TrackObject {

    private static final double DURATION = 2.0;

    public Boost(double x, double y) {
        super(Area.centered(x, y, 44, 34));
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.startBoost(DURATION);
    }

    @Override
    public String getKind() {
        return "boost";
    }
}
