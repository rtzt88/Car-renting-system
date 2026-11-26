package hu.rental.domain;

public abstract class Vehicle {
    private static int nextId = 1;
    private static int vehicleCount = 0;
    private static int maxRentalDays = 30;

    private final int id;
    private final String model;
    private final String licensePlate;

    protected Vehicle(String model, String licensePlate) {
        if (model == null || model.trim().isEmpty() || licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new IllegalArgumentException("Érvénytelen jármű adatok (modell és rendszám kötelező).");
        }
        this.id = nextId++;
        vehicleCount++;
        this.model = model.trim();
        this.licensePlate = licensePlate.trim().toUpperCase();
    }

    public final int getId() {
        return id;
    }

    public final String getModel() {
        return model;
    }

    public final String getLicensePlate() {
        return licensePlate;
    }

    public static int getVehicleCount() {
        return vehicleCount;
    }

    public static int getMaxRentalDays() {
        return maxRentalDays;
    }

    public static void setMaxRentalDays(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("A maximális bérlési napok száma csak pozitív lehet.");
        }
        maxRentalDays = limit;
    }

    public abstract int getDailyRateHuf();
    public abstract String getCategoryName();
    protected abstract String getDetails();
    protected abstract boolean isVehicleValid();

    public final boolean isValid() {
        return getDailyRateHuf() > 0 && isVehicleValid();
    }

    public void display() {
        System.out.println("[" + id + "] " + model + " (" + licensePlate + ") - " + getCategoryName());
        System.out.println("    Napi díj: " + getDailyRateHuf() + " Ft | " + getDetails());
    }

    public void display(boolean shortForm) {
        if (shortForm) {
            System.out.println("[" + id + "] " + model + " (" + licensePlate + ") - " + getDailyRateHuf() + " Ft/nap");
        } else {
            display();
        }
    }
}
