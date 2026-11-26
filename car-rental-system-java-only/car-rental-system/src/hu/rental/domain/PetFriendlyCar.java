package hu.rental.domain;

public class PetFriendlyCar extends Vehicle {
    public static final int DAILY_RATE = 12000;
    private final boolean hasTrunkDivider;

    public PetFriendlyCar(String model, String licensePlate, boolean hasTrunkDivider) {
        super(model, licensePlate);
        this.hasTrunkDivider = hasTrunkDivider;
    }

    @Override
    public int getDailyRateHuf() {
        return DAILY_RATE;
    }

    @Override
    public String getCategoryName() {
        return "Kisállatbarát (Petes) autó";
    }

    @Override
    protected String getDetails() {
        return "Vízálló ülésvédő, csomagtér-elválasztó rács: " + (hasTrunkDivider ? "igen" : "nem");
    }

    @Override
    protected boolean isVehicleValid() {
        return hasTrunkDivider;
    }
}
