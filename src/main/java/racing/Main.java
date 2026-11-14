package racing;

import javafx.application.Application;
import javafx.stage.Stage;
import racing.ui.MenuScreen;
import racing.ui.RaceScreen;

public class Main extends Application {

    private Stage stage;
    private RaceScreen raceScreen;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Top-Down Racing");
        stage.setResizable(false);
        showMenu();
        stage.show();
    }

    public void showMenu() {
        if (raceScreen != null) {
            raceScreen.stop();
            raceScreen = null;
        }
        stage.setScene(new MenuScreen(this).getScene());
    }

    public void startRace(String vehicle1, String vehicle2, int laps) {
        raceScreen = new RaceScreen(this, vehicle1, vehicle2, laps);
        stage.setScene(raceScreen.getScene());
        raceScreen.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
