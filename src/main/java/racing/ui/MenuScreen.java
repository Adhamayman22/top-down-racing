package racing.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import racing.Main;
import racing.model.Garage;
import racing.model.Track;
import racing.model.Vehicle;

public class MenuScreen {

    private final Scene scene;
    private final ComboBox<String> vehicleBox1 = new ComboBox<>();
    private final ComboBox<String> vehicleBox2 = new ComboBox<>();
    private final ComboBox<Integer> lapsBox = new ComboBox<>();

    public MenuScreen(Main app) {
        Label title = new Label("TOP-DOWN RACING");
        title.setStyle("-fx-font-size: 44px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("2 players, 1 keyboard");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #bbbbbb;");

        VBox p1 = playerCard("Player 1", "#e74c3c", vehicleBox1, "W / S  gas and brake      A / D  steer");
        VBox p2 = playerCard("Player 2", "#3498db", vehicleBox2, "Up / Down  gas and brake      Left / Right  steer");
        vehicleBox2.setValue("Bike");

        HBox cards = new HBox(30, p1, p2);
        cards.setAlignment(Pos.CENTER);

        lapsBox.getItems().addAll(1, 3, 5);
        lapsBox.setValue(3);
        Label lapsLabel = new Label("Laps:");
        lapsLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: white;");
        HBox lapsRow = new HBox(10, lapsLabel, lapsBox);
        lapsRow.setAlignment(Pos.CENTER);

        Button start = new Button("Start Race");
        start.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-background-color: #2ecc71;"
                + " -fx-text-fill: white; -fx-padding: 10 40 10 40; -fx-background-radius: 8;");
        start.setDefaultButton(true);
        start.setOnAction(e -> app.startRace(vehicleBox1.getValue(), vehicleBox2.getValue(), lapsBox.getValue()));

        Label hint = new Label("Pass every checkpoint and cross the line. Cones slow you down, "
                + "yellow pads boost you, stay away from the oil.");
        hint.setStyle("-fx-text-fill: #999999; -fx-font-size: 13px;");

        VBox root = new VBox(18, title, subtitle, cards, lapsRow, start, hint);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #1f2a36;");

        scene = new Scene(root, Track.WIDTH, Track.HEIGHT + RaceScreen.HUD_HEIGHT);
    }

    private VBox playerCard(String playerName, String color, ComboBox<String> box, String controls) {
        Label name = new Label(playerName);
        name.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        ProgressBar speedBar = new ProgressBar();
        ProgressBar accelBar = new ProgressBar();
        ProgressBar handlingBar = new ProgressBar();
        Label special = new Label();
        special.setWrapText(true);
        special.setMinHeight(40);
        special.setStyle("-fx-text-fill: #f1c40f; -fx-font-size: 13px;");

        GridPane stats = new GridPane();
        stats.setHgap(10);
        stats.setVgap(8);
        addStatRow(stats, 0, "Top speed", speedBar);
        addStatRow(stats, 1, "Acceleration", accelBar);
        addStatRow(stats, 2, "Handling", handlingBar);

        box.getItems().addAll(Garage.VEHICLE_NAMES);
        box.setPrefWidth(200);
        box.valueProperty().addListener((obs, old, chosen) -> {
            // make a throwaway vehicle just to read its numbers
            Vehicle v = Garage.create(chosen);
            speedBar.setProgress(v.getMaxSpeed() / 360);
            accelBar.setProgress(v.getAcceleration() / 250);
            handlingBar.setProgress(v.getHandling() / 10);
            special.setText(v.getSpecialEffect());
        });
        box.setValue(Garage.VEHICLE_NAMES[0]);

        Label keys = new Label(controls);
        keys.setStyle("-fx-text-fill: #bbbbbb; -fx-font-size: 12px;");

        VBox card = new VBox(12, name, box, stats, special, keys);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));
        card.setPrefWidth(340);
        card.setStyle("-fx-background-color: #2c3e50; -fx-background-radius: 12;");
        return card;
    }

    private void addStatRow(GridPane grid, int row, String text, ProgressBar bar) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        bar.setPrefWidth(170);
        grid.add(label, 0, row);
        grid.add(bar, 1, row);
    }

    public Scene getScene() {
        return scene;
    }
}
