# Top-Down Racing

 A two player top-down racing game made with Java and JavaFX.

Both players race on the same keyboard. Pick a vehicle each, choose the number of laps and the first one to finish them wins.

![race](docs/screenshots/race.png)

## Running it

You need JDK 17 or newer and Maven. JavaFX is downloaded by Maven, nothing to install by hand.

```
mvn javafx:run
```

### Windows setup tips

Check that Java and Maven are available in your terminal:

```powershell
java -version
javac -version
mvn -version
```

If Maven is not recognized, add the folder containing `mvn.cmd` to your Windows user Path. Close all VS Code windows and reopen VS Code so the terminal picks up the updated Path.

## Controls

|            | Player 1 | Player 2    |
|------------|----------|-------------|
| Accelerate | W        | Up arrow    |
| Brake / reverse | S   | Down arrow  |
| Steer      | A / D    | Left / Right |

- `F3` shows the checkpoints (debug)
- `Esc` goes back to the menu

## Rules

- The track is driven clockwise. There are 5 checkpoints and they have to be passed in order, then the finish line counts the lap.
- Going on the grass makes you very slow. You can't leave the screen.
- Orange cones slow you down, how much depends on the vehicle.
- Yellow pads give a speed boost for 2 seconds.
- Oil spills take away your steering for 1 second.

## Vehicles

| Vehicle    | Top speed | Acceleration | Handling | When it hits a cone |
|------------|-----------|--------------|----------|---------------------|
| Sports Car | 340       | 230          | 6        | loses 45% speed, gets knocked sideways and can't steer for a moment |
| Truck      | 240       | 140          | 4        | loses only 15% speed |
| Bike       | 290       | 185          | 9        | loses 80% speed |

## Code layout

```
src/main/java/racing
    Main.java            switches between the two scenes
    model/               game logic, no JavaFX in here
        Vehicle, SportsCar, Truck, Bike, Garage
        TrackObject, Obstacle, Boost, OilSpill
        Area, Track, Player, Race
    ui/                  JavaFX screens
        MenuScreen, RaceScreen, PlayerHud
```
Each commit : 
Ziad Mohamed : track.java , TrackObject.java ;
Mohamed elhossiny :Oilspill.java , Obstacle.java ,Boost.java;
midokhaled093-spec : MenuScreen.java, PlayerHud.java, RaceScreen.java;




## Bonus

- Vehicles have a heading angle and move with cos/sin, the shape rotates with it and the handling stat sets the turn speed.
- `OilSpill` track object.
