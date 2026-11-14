package racing.model;

public abstract class Vehicle {

    private static final double FRICTION = 90;
    private static final double BOOST_FACTOR = 1.5;
    private static final double GRASS_FACTOR = 0.35;

    private final String name;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;   // 1 to 10
    private final double length;
    private final double width;

    private double x;
    private double y;
    private double heading;   // degrees, 0 = facing right
    private double speed;     // pixels per second, negative when reversing

    private double boostTime;
    private double slideTime;
    private boolean onGrass;

    protected Vehicle(String name, double maxSpeed, double acceleration, double handling,
                      double length, double width) {
        this.name = name;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.length = length;
        this.width = width;
    }

    // what happens to this vehicle when it hits an obstacle
    public abstract void onCollision();

    // short description of what makes this vehicle different
    public abstract String getSpecialEffect();

    public void accelerate(double dt) {
        if (speed < 0) {
            // going backwards, so the gas works like a brake first
            speed += getBrakePower() * dt;
        } else {
            double a = acceleration;
            if (isBoosted()) {
                a *= 2;
            }
            speed += a * dt;
        }
    }

    public void brake(double dt) {
        if (speed > 0) {
            speed -= getBrakePower() * dt;
        } else {
            speed -= acceleration * 0.6 * dt;
            double maxReverse = -maxSpeed * 0.4;
            if (speed < maxReverse) {
                speed = maxReverse;
            }
        }
    }

    // no pedal pressed
    public void coast(double dt) {
        double drop = FRICTION * dt;
        if (Math.abs(speed) <= drop) {
            speed = 0;
        } else if (speed > 0) {
            speed -= drop;
        } else {
            speed += drop;
        }
    }

    // direction: -1 left, +1 right
    public void steer(int direction, double dt) {
        if (isSliding()) {
            return;
        }
        // can't turn on the spot, needs some speed first
        double grip = Math.min(1, Math.abs(speed) / 90);
        double turn = getTurnRate() * grip * direction * dt;
        if (speed < 0) {
            turn = -turn;
        }
        heading = (heading + turn) % 360;
    }

    public void move(double dt) {
        if (boostTime > 0) {
            boostTime = Math.max(0, boostTime - dt);
        }
        if (slideTime > 0) {
            slideTime = Math.max(0, slideTime - dt);
        }

        // if we are faster than allowed (boost ended, went on grass) slow down
        // smoothly instead of snapping to the limit
        double limit = getCurrentMaxSpeed();
        if (speed > limit) {
            speed = Math.max(limit, speed - 420 * dt);
        }

        double rad = Math.toRadians(heading);
        x += Math.cos(rad) * speed * dt;
        y += Math.sin(rad) * speed * dt;
    }

    public void startBoost(double seconds) {
        boostTime = seconds;
        if (speed < maxSpeed * 0.6) {
            speed = maxSpeed * 0.6;
        }
    }

    public void startSlide(double seconds) {
        if (seconds > slideTime) {
            slideTime = seconds;
        }
    }

    public void stop() {
        speed = 0;
    }

    public void reset(double x, double y, double heading) {
        this.x = x;
        this.y = y;
        this.heading = heading;
        speed = 0;
        boostTime = 0;
        slideTime = 0;
        onGrass = false;
    }

    // used by the subclasses in onCollision()
    protected void loseSpeed(double fraction) {
        if (fraction < 0) fraction = 0;
        if (fraction > 1) fraction = 1;
        speed *= (1 - fraction);
    }

    protected void knockHeading(double degrees) {
        heading = (heading + degrees) % 360;
    }

    public double getTurnRate() {
        return 60 + handling * 18;
    }

    public double getCurrentMaxSpeed() {
        double limit = maxSpeed;
        if (isBoosted()) {
            limit *= BOOST_FACTOR;
        }
        if (onGrass) {
            limit *= GRASS_FACTOR;
        }
        return limit;
    }

    private double getBrakePower() {
        return acceleration * 2 + 100;
    }

    public boolean isBoosted() {
        return boostTime > 0;
    }

    public boolean isSliding() {
        return slideTime > 0;
    }

    public boolean isOnGrass() {
        return onGrass;
    }

    public void setOnGrass(boolean onGrass) {
        this.onGrass = onGrass;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getHandling() {
        return handling;
    }

    public double getLength() {
        return length;
    }

    public double getWidth() {
        return width;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getHeading() {
        return heading;
    }

    public double getSpeed() {
        return speed;
    }

    // radius used for collisions, a bit smaller than the real shape
    public double getRadius() {
        return (length + width) / 4;
    }
}
