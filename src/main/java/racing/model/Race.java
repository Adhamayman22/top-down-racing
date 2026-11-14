package racing.model;

import java.util.List;

// rules of one race. knows nothing about JavaFX, the screen just calls update()
public class Race {

    public enum State { COUNTDOWN, RUNNING, FINISHED }

    private static final double COUNTDOWN_SECONDS = 3;

    private final Track track;
    private final Player[] players;
    private final int totalLaps;

    private State state;
    private double countdown;
    private double raceTime;
    private Player winner;

    public Race(Track track, Player p1, Player p2, int totalLaps) {
        this.track = track;
        this.players = new Player[]{p1, p2};
        this.totalLaps = totalLaps;
        restart();
    }

    public void restart() {
        for (int i = 0; i < players.length; i++) {
            players[i].reset();
            players[i].getVehicle().reset(track.getStartX(i), track.getStartY(i), track.getStartHeading());
        }
        state = State.COUNTDOWN;
        countdown = COUNTDOWN_SECONDS;
        raceTime = 0;
        winner = null;
    }

    public void update(double dt) {
        if (state == State.FINISHED) {
            return;
        }
        if (state == State.COUNTDOWN) {
            countdown -= dt;
            if (countdown <= 0) {
                state = State.RUNNING;
            }
            return;
        }

        raceTime += dt;
        for (Player p : players) {
            drive(p, dt);
            keepOnScreen(p.getVehicle());
            checkObjects(p);
            checkProgress(p);
            if (state == State.FINISHED) {
                break;
            }
        }
    }

    private void drive(Player p, double dt) {
        Vehicle v = p.getVehicle();
        v.setOnGrass(!track.isOnRoad(v.getX(), v.getY()));

        if (p.isGas() && !p.isBrake()) {
            v.accelerate(dt);
        } else if (p.isBrake() && !p.isGas()) {
            v.brake(dt);
        } else {
            v.coast(dt);
        }

        if (p.isLeft() && !p.isRight()) {
            v.steer(-1, dt);
        } else if (p.isRight() && !p.isLeft()) {
            v.steer(1, dt);
        }

        v.move(dt);
    }

    private void keepOnScreen(Vehicle v) {
        double r = v.getRadius();
        double x = Math.max(r, Math.min(Track.WIDTH - r, v.getX()));
        double y = Math.max(r, Math.min(Track.HEIGHT - r, v.getY()));
        if (x != v.getX() || y != v.getY()) {
            v.setPosition(x, y);
            v.stop();
        }
    }

    private void checkObjects(Player p) {
        Vehicle v = p.getVehicle();
        for (TrackObject obj : track.getObjects()) {
            if (obj.isTouching(v)) {
                if (p.startTouching(obj)) {
                    obj.applyEffect(v);
                }
            } else {
                p.stopTouching(obj);
            }
        }
    }

    private void checkProgress(Player p) {
        Vehicle v = p.getVehicle();
        List<Area> checkpoints = track.getCheckpoints();

        if (p.getNextCheckpoint() < checkpoints.size()) {
            if (checkpoints.get(p.getNextCheckpoint()).touches(v)) {
                p.passCheckpoint();
            }
        } else if (track.getFinishLine().touches(v)) {
            // all checkpoints done, so this crossing counts
            p.finishLap();
            if (p.getLaps() >= totalLaps) {
                winner = p;
                state = State.FINISHED;
            }
        }
    }

    // 3, 2, 1 while counting down
    public int getCountdownNumber() {
        return (int) Math.ceil(countdown);
    }

    public State getState() {
        return state;
    }

    public double getRaceTime() {
        return raceTime;
    }

    public Player getWinner() {
        return winner;
    }

    public int getTotalLaps() {
        return totalLaps;
    }

    public Track getTrack() {
        return track;
    }

    public Player getPlayer(int index) {
        return players[index];
    }
}
