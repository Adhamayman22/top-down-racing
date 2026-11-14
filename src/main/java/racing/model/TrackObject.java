package racing.model;

public abstract class TrackObject {

    private final Area area;

    protected TrackObject(Area area) {
        this.area = area;
    }

    // called once when a vehicle drives onto the object
    public abstract void applyEffect(Vehicle v);

    // only used by the drawing code to pick a shape
    public abstract String getKind();

    public boolean isTouching(Vehicle v) {
        return area.touches(v);
    }

    public Area getArea() {
        return area;
    }
}
