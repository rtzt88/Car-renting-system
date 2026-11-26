package hu.rental.domain;

public class StandardCar extends Vehicle {
    public static final int DAILY_RATE = 10000;

    public StandardCar(String model, String licensePlate) {
        super(model, licensePlate);
    }

    @Override
    public int getDailyRateHuf() {
        return DAILY_RATE;
    }

    @Override
    public String getCategoryName() {
        return "Sima autó";
    }

    @Override
    protected String getDetails() {
        return "Alapfelszereltség, klíma, 5 személyes";
    }

    @Override
    protected boolean isVehicleValid() {
        return true;
    }
}
