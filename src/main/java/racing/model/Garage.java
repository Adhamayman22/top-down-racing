package racing.model;

// one place that knows which vehicles exist, so the menu doesn't have to
public class Garage {

    public static final String[] VEHICLE_NAMES = {"Sports Car", "Truck", "Bike"};

    private Garage() {
    }

    public static Vehicle create(String name) {
        switch (name) {
            case "Truck":
                return new Truck();
            case "Bike":
                return new Bike();
            default:
                return new SportsCar();
        }
    }
}
