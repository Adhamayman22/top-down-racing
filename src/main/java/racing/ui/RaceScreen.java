package racing.ui;

import java.util.HashSet;
import java.util.Set;

import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import racing.Main;
import racing.model.Area;
import racing.model.Garage;
import racing.model.Player;
import racing.model.Race;
import racing.model.Track;
import racing.model.TrackObject;
import racing.model.Vehicle;

public class RaceScreen {

    public static final double HUD_HEIGHT = 70;

    private static final Color P1_COLOR = Color.web("#e74c3c");
    private static final Color P2_COLOR = Color.web("#3498db");

    private final Main app;
    private final Race race;
    private final Scene scene;

    private final Set<KeyCode> keys = new HashSet<>();
    private final Group[] carViews = new Group[2];
    private final PlayerHud[] huds = new PlayerHud[2];
    private final Label timerLabel = new Label("00:00.00");
    private final Label countdownLabel = new Label();
    private final Group checkpointLayer = new Group();
    private VBox winnerBox;

    private AnimationTimer loop;
    private long lastFrame;

    public RaceScreen(Main app, String vehicle1, String vehicle2, int laps) {
        this.app = app;

        Player p1 = new Player("Player 1", Garage.create(vehicle1));
        Player p2 = new Player("Player 2", Garage.create(vehicle2));
        race = new Race(new Track(), p1, p2, laps);

        Pane field = new Pane();
        field.setPrefSize(Track.WIDTH, Track.HEIGHT);
        field.setMaxSize(Track.WIDTH, Track.HEIGHT);
        field.setClip(new Rectangle(Track.WIDTH, Track.HEIGHT));
        drawTrack(field);

        carViews[0] = makeCar(p1.getVehicle(), P1_COLOR);
        carViews[1] = makeCar(p2.getVehicle(), P2_COLOR);
        field.getChildren().addAll(carViews[0], carViews[1]);

        countdownLabel.setFont(Font.font("System", FontWeight.BOLD, 130));
        countdownLabel.setTextFill(Color.WHITE);
        countdownLabel.setStyle("-fx-effect: dropshadow(gaussian, black, 12, 0.6, 0, 0);");
        countdownLabel.setMouseTransparent(true);

        winnerBox = makeWinnerBox();
        winnerBox.setVisible(false);

        StackPane center = new StackPane(field, countdownLabel, winnerBox);

        huds[0] = new PlayerHud(p1, P1_COLOR, Pos.CENTER_LEFT);
        huds[1] = new PlayerHud(p2, P2_COLOR, Pos.CENTER_RIGHT);

        BorderPane root = new BorderPane();
        root.setTop(makeHudBar());
        root.setCenter(center);

        scene = new Scene(root, Track.WIDTH, Track.HEIGHT + HUD_HEIGHT);
        scene.setOnKeyPressed(e -> {
            keys.add(e.getCode());
            if (e.getCode() == KeyCode.F3) {
                checkpointLayer.setVisible(!checkpointLayer.isVisible());
            } else if (e.getCode() == KeyCode.ESCAPE) {
                app.showMenu();
            }
        });
        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        render();
    }

    public void start() {
        lastFrame = 0;
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastFrame == 0) {
                    lastFrame = now;
                    return;
                }
                double dt = (now - lastFrame) / 1_000_000_000.0;
                lastFrame = now;
                // if the window was frozen for a while don't let the cars teleport
                if (dt > 0.05) {
                    dt = 0.05;
                }
                readKeys();
                race.update(dt);
                render();
            }
        };
        loop.start();
    }

    public void stop() {
        if (loop != null) {
            loop.stop();
        }
    }

    private void readKeys() {
        race.getPlayer(0).setInput(keys.contains(KeyCode.W), keys.contains(KeyCode.S),
                keys.contains(KeyCode.A), keys.contains(KeyCode.D));
        race.getPlayer(1).setInput(keys.contains(KeyCode.UP), keys.contains(KeyCode.DOWN),
                keys.contains(KeyCode.LEFT), keys.contains(KeyCode.RIGHT));
    }

    private void render() {
        for (int i = 0; i < 2; i++) {
            Vehicle v = race.getPlayer(i).getVehicle();
            carViews[i].setTranslateX(v.getX());
            carViews[i].setTranslateY(v.getY());
            carViews[i].setRotate(v.getHeading());
            huds[i].update(race.getTotalLaps());
        }
        timerLabel.setText(formatTime(race.getRaceTime()));

        if (race.getState() == Race.State.COUNTDOWN) {
            countdownLabel.setText(String.valueOf(race.getCountdownNumber()));
        } else if (race.getState() == Race.State.RUNNING && race.getRaceTime() < 0.8) {
            countdownLabel.setText("GO!");
        } else {
            countdownLabel.setText("");
        }

        if (race.getState() == Race.State.FINISHED && !winnerBox.isVisible()) {
            showWinner();
        }
    }

    private void showWinner() {
        Player w = race.getWinner();
        Label title = (Label) winnerBox.getChildren().get(0);
        Label info = (Label) winnerBox.getChildren().get(1);
        title.setText(w.getName() + " wins!");
        title.setTextFill(w == race.getPlayer(0) ? P1_COLOR : P2_COLOR);
        info.setText(w.getVehicle().getName() + "   -   time " + formatTime(race.getRaceTime()));
        winnerBox.setVisible(true);
    }

    private VBox makeWinnerBox() {
        Label title = new Label();
        title.setFont(Font.font("System", FontWeight.BOLD, 46));
        Label info = new Label();
        info.setStyle("-fx-font-size: 20px; -fx-text-fill: white;");

        Button restart = new Button("Restart");
        restart.setOnAction(e -> {
            race.restart();
            keys.clear();
            winnerBox.setVisible(false);
        });
        Button menu = new Button("Back to Menu");
        menu.setOnAction(e -> app.showMenu());
        for (Button b : new Button[]{restart, menu}) {
            b.setStyle("-fx-font-size: 17px; -fx-padding: 8 22 8 22;");
            b.setFocusTraversable(false);
        }
        HBox buttons = new HBox(15, restart, menu);
        buttons.setAlignment(Pos.CENTER);

        VBox box = new VBox(15, title, info, buttons);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setMaxSize(480, 230);
        box.setStyle("-fx-background-color: rgba(20, 20, 30, 0.92); -fx-background-radius: 14;"
                + " -fx-border-color: white; -fx-border-radius: 14; -fx-border-width: 2;");
        return box;
    }

    private HBox makeHudBar() {
        timerLabel.setFont(Font.font("Consolas", FontWeight.BOLD, 30));
        timerLabel.setTextFill(Color.WHITE);
        Label small = new Label("F3 checkpoints   Esc menu");
        small.setStyle("-fx-text-fill: #888888; -fx-font-size: 11px;");
        VBox middle = new VBox(timerLabel, small);
        middle.setAlignment(Pos.CENTER);
        middle.setPrefWidth(240);

        HBox bar = new HBox(huds[0].getNode(), middle, huds[1].getNode());
        bar.setAlignment(Pos.CENTER);
        bar.setPrefHeight(HUD_HEIGHT);
        bar.setMinHeight(HUD_HEIGHT);
        bar.setPadding(new Insets(0, 15, 0, 15));
        bar.setStyle("-fx-background-color: #1f2a36;");
        return bar;
    }

    // ---------- drawing the track ----------

    private void drawTrack(Pane field) {
        Track track = race.getTrack();

        Rectangle grass = new Rectangle(Track.WIDTH, Track.HEIGHT, Color.web("#3d8b40"));
        field.getChildren().add(grass);

        // white edge first, then the asphalt on top of it
        for (Area a : track.getRoad()) {
            Rectangle edge = new Rectangle(a.getX() - 4, a.getY() - 4, a.getWidth() + 8, a.getHeight() + 8);
            edge.setFill(Color.web("#e8e8e8"));
            field.getChildren().add(edge);
        }
        for (Area a : track.getRoad()) {
            Rectangle r = new Rectangle(a.getX(), a.getY(), a.getWidth(), a.getHeight());
            r.setFill(Color.web("#4b4f54"));
            field.getChildren().add(r);
        }
        // dashed line in the middle of each piece
        for (Area a : track.getRoad()) {
            Line line;
            if (a.getWidth() > a.getHeight()) {
                line = new Line(a.getX() + 60, a.getCenterY(), a.getX() + a.getWidth() - 60, a.getCenterY());
            } else {
                line = new Line(a.getCenterX(), a.getY() + 60, a.getCenterX(), a.getY() + a.getHeight() - 60);
            }
            line.setStroke(Color.web("#ffffff", 0.35));
            line.setStrokeWidth(2);
            line.getStrokeDashArray().addAll(16.0, 14.0);
            field.getChildren().add(line);
        }

        drawFinishLine(field, track.getFinishLine());

        for (TrackObject obj : track.getObjects()) {
            field.getChildren().add(makeObjectView(obj));
        }

        int number = 1;
        for (Area cp : track.getCheckpoints()) {
            Rectangle r = new Rectangle(cp.getX(), cp.getY(), cp.getWidth(), cp.getHeight());
            r.setFill(Color.web("#00e5ff", 0.45));
            Text t = new Text(cp.getCenterX() - 5, cp.getCenterY() + 6, String.valueOf(number++));
            t.setFont(Font.font("System", FontWeight.BOLD, 18));
            checkpointLayer.getChildren().addAll(r, t);
        }
        checkpointLayer.setVisible(false);
        field.getChildren().add(checkpointLayer);
    }

    private void drawFinishLine(Pane field, Area line) {
        double size = line.getWidth() / 2;
        int rows = (int) Math.ceil(line.getHeight() / size);
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < 2; col++) {
                double h = Math.min(size, line.getHeight() - row * size);
                Rectangle sq = new Rectangle(line.getX() + col * size, line.getY() + row * size, size, h);
                sq.setFill((row + col) % 2 == 0 ? Color.WHITE : Color.BLACK);
                field.getChildren().add(sq);
            }
        }
    }

    private Node makeObjectView(TrackObject obj) {
        Area a = obj.getArea();
        double cx = a.getCenterX();
        double cy = a.getCenterY();

        switch (obj.getKind()) {
            case "boost": {
                Rectangle pad = new Rectangle(a.getX(), a.getY(), a.getWidth(), a.getHeight());
                pad.setArcWidth(10);
                pad.setArcHeight(10);
                pad.setFill(Color.web("#f1c40f"));
                pad.setStroke(Color.web("#b7950b"));
                Text arrows = new Text(cx - 13, cy + 7, ">>");
                arrows.setFont(Font.font("System", FontWeight.BOLD, 20));
                arrows.setFill(Color.web("#7d6608"));
                return new Group(pad, arrows);
            }
            case "oil": {
                Ellipse big = new Ellipse(cx, cy, a.getWidth() / 2, a.getHeight() / 2);
                big.setFill(Color.web("#111111", 0.9));
                Ellipse blob = new Ellipse(cx + 14, cy - 10, 10, 7);
                blob.setFill(Color.web("#111111", 0.9));
                Ellipse shine = new Ellipse(cx - 6, cy - 4, 8, 4);
                shine.setFill(Color.web("#6c5ce7", 0.5));
                return new Group(big, blob, shine);
            }
            default: {
                // cone seen from above
                Rectangle base = new Rectangle(a.getX(), a.getY(), a.getWidth(), a.getHeight());
                base.setFill(Color.web("#d35400"));
                base.setArcWidth(4);
                base.setArcHeight(4);
                Ellipse ring = new Ellipse(cx, cy, 7, 7);
                ring.setFill(Color.WHITE);
                Ellipse top = new Ellipse(cx, cy, 4, 4);
                top.setFill(Color.web("#e67e22"));
                return new Group(base, ring, top);
            }
        }
    }

    // car is drawn around (0,0) pointing right, then moved and rotated every frame
    private Group makeCar(Vehicle v, Color color) {
        double len = v.getLength();
        double wid = v.getWidth();
        Group g = new Group();

        double wheelLen = len * 0.22;
        double wheelWid = Math.max(3, wid * 0.2);
        double[] wheelX = {-len * 0.32, len * 0.3};
        for (double wx : wheelX) {
            Rectangle top = new Rectangle(wx - wheelLen / 2, -wid / 2 - wheelWid / 2, wheelLen, wheelWid);
            Rectangle bottom = new Rectangle(wx - wheelLen / 2, wid / 2 - wheelWid / 2, wheelLen, wheelWid);
            top.setFill(Color.BLACK);
            bottom.setFill(Color.BLACK);
            g.getChildren().addAll(top, bottom);
        }

        Rectangle body = new Rectangle(-len / 2, -wid / 2, len, wid);
        body.setArcWidth(8);
        body.setArcHeight(8);
        body.setFill(color);
        body.setStroke(color.darker());

        Rectangle window = new Rectangle(len * 0.08, -wid * 0.36, len * 0.2, wid * 0.72);
        window.setFill(Color.web("#1b2631"));

        // little nose so you can tell which way is forward
        Polygon nose = new Polygon(len / 2 - 6, -wid * 0.25, len / 2 - 1, 0, len / 2 - 6, wid * 0.25);
        nose.setFill(Color.WHITE);

        g.getChildren().addAll(body, window, nose);
        return g;
    }

    static String formatTime(double seconds) {
        int minutes = (int) (seconds / 60);
        double rest = seconds - minutes * 60;
        return String.format("%02d:%05.2f", minutes, rest);
    }

    public Scene getScene() {
        return scene;
    }
}
