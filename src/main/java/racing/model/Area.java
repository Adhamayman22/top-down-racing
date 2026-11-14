package racing.model;

// plain rectangle. used for road pieces, checkpoints, the finish line
// and the hit boxes of track objects
public class Area {

    private final double x;
    private final double y;
    private final double width;
    private final double height;

    public Area(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public static Area centered(double cx, double cy, double width, double height) {
        return new Area(cx - width / 2, cy - height / 2, width, height);
    }

    public boolean contains(double px, double py) {
        return px >= x && px <= x + width && py >= y && py <= y + height;
    }

    // circle vs rectangle
    public boolean touches(double cx, double cy, double radius) {
        double nearestX = Math.max(x, Math.min(cx, x + width));
        double nearestY = Math.max(y, Math.min(cy, y + height));
        double dx = cx - nearestX;
        double dy = cy - nearestY;
        return dx * dx + dy * dy <= radius * radius;
    }

    public boolean touches(Vehicle v) {
        return touches(v.getX(), v.getY(), v.getRadius());
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getCenterX() {
        return x + width / 2;
    }

    public double getCenterY() {
        return y + height / 2;
    }
}
