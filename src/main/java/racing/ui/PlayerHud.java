package racing.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import racing.model.Player;
import racing.model.Vehicle;

// the lap / speed panel of one player in the top bar
public class PlayerHud {

    private final Player player;
    private final Label lapLabel = new Label();
    private final Label speedLabel = new Label();
    private final Label statusLabel = new Label();
    private final ProgressBar speedBar = new ProgressBar(0);
    private final VBox box;

    public PlayerHud(Player player, Color color, Pos align) {
        this.player = player;

        Label name = new Label(player.getName() + "  -  " + player.getVehicle().getName());
        name.setTextFill(color);
        name.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        lapLabel.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
        speedLabel.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");
        speedLabel.setMinWidth(70);
        statusLabel.setStyle("-fx-text-fill: #f1c40f; -fx-font-size: 13px; -fx-font-weight: bold;");
        statusLabel.setMinWidth(70);
        speedBar.setPrefWidth(130);

        HBox row = new HBox(10, lapLabel, speedBar, speedLabel, statusLabel);
        row.setAlignment(align);

        box = new VBox(4, name, row);
        box.setAlignment(align);
        box.setPrefWidth(370);
    }

    public void update(int totalLaps) {
        Vehicle v = player.getVehicle();

        int lap = Math.min(player.getLaps() + 1, totalLaps);
        lapLabel.setText("Lap " + lap + "/" + totalLaps);

        double speed = Math.abs(v.getSpeed());
        speedBar.setProgress(Math.min(1, speed / v.getMaxSpeed()));
        speedLabel.setText(Math.round(speed * 0.6) + " km/h");

        if (v.isSliding()) {
            statusLabel.setText("SLIDING");
        } else if (v.isBoosted()) {
            statusLabel.setText("BOOST");
        } else if (v.isOnGrass()) {
            statusLabel.setText("GRASS");
        } else {
            statusLabel.setText("");
        }
    }

    public Node getNode() {
        return box;
    }
}
