package racing.model;

// bonus: no steering for a second, the car keeps going where it was pointing
public class OilSpill extends TrackObject {

    private static final double DURATION = 1.0;

    public OilSpill(double x, double y) {
        super(Area.centered(x, y, 46, 36));
    }

    @Override
    public void applyEffect(Vehicle v) {
        v.startSlide(DURATION);
    }

    @Override
    public String getKind() {
        return "oil";
    }
}
