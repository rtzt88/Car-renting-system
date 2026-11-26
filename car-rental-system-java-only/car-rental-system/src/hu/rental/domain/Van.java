package hu.rental.domain;

public class Van extends Vehicle {
    public static final int DAILY_RATE = 14500;
    private final int seatCount;

    public Van(String model, String licensePlate, int seatCount) {
        super(model, licensePlate);
        this.seatCount = seatCount;
    }

    @Override
    public int getDailyRateHuf() {
        return DAILY_RATE;
    }

    @Override
    public String getCategoryName() {
        return "Van / Kisbusz";
    }

    @Override
    protected String getDetails() {
        return seatCount + " személyes kivitel, nagy csomagtér";
    }

    @Override
    protected boolean isVehicleValid() {
        return seatCount >= 7 && seatCount <= 9;
    }
}
