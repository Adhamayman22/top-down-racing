package racing.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// the whole layout lives here: road, checkpoints, finish line, objects, start grid.
// the circuit is driven clockwise.
public class Track {

    public static final double WIDTH = 1000;
    public static final double HEIGHT = 640;

    private final List<Area> road = new ArrayList<>();
    private final List<Area> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();
    private final Area finishLine;

    // {x, y} for player 1 and player 2
    private final double[][] startPositions = {
            {250, 92},
            {205, 138}
    };
    private final double startHeading = 0;

    public Track() {
        // road pieces (they overlap in the corners)
        road.add(new Area(60, 60, 880, 110));    // top straight
        road.add(new Area(830, 60, 110, 520));   // right side
        road.add(new Area(480, 470, 460, 110));  // bottom
        road.add(new Area(480, 300, 110, 280));  // middle, going up
        road.add(new Area(60, 300, 530, 110));   // middle, going left
        road.add(new Area(60, 60, 110, 350));    // left side

        finishLine = new Area(300, 60, 12, 110);

        // in the order they have to be crossed
        checkpoints.add(new Area(700, 60, 20, 110));
        checkpoints.add(new Area(830, 330, 110, 20));
        checkpoints.add(new Area(680, 470, 20, 110));
        checkpoints.add(new Area(310, 300, 20, 110));
        checkpoints.add(new Area(60, 220, 110, 20));

        objects.add(new Obstacle(540, 90));
        objects.add(new Obstacle(640, 145));
        objects.add(new Obstacle(860, 280));
        objects.add(new Obstacle(915, 410));
        objects.add(new Obstacle(760, 548));
        objects.add(new Obstacle(400, 335));
        objects.add(new Obstacle(95, 175));

        objects.add(new Boost(780, 115));
        objects.add(new Boost(630, 500));
        objects.add(new Boost(115, 275));

        objects.add(new OilSpill(895, 195));
        objects.add(new OilSpill(535, 430));
        objects.add(new OilSpill(240, 375));
    }

    public boolean isOnRoad(double x, double y) {
        for (Area part : road) {
            if (part.contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    public List<Area> getRoad() {
        return Collections.unmodifiableList(road);
    }

    public List<Area> getCheckpoints() {
        return Collections.unmodifiableList(checkpoints);
    }

    public List<TrackObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public Area getFinishLine() {
        return finishLine;
    }

    public double getStartX(int player) {
        return startPositions[player][0];
    }

    public double getStartY(int player) {
        return startPositions[player][1];
    }

    public double getStartHeading() {
        return startHeading;
    }
}
