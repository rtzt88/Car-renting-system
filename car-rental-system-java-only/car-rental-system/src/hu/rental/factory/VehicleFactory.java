package hu.rental.factory;

import hu.rental.domain.PetFriendlyCar;
import hu.rental.domain.StandardCar;
import hu.rental.domain.Van;
import hu.rental.domain.Vehicle;

public class VehicleFactory {
    public static Vehicle createStandardCar(String model, String licensePlate) {
        return new StandardCar(model, licensePlate);
    }

    public static Vehicle createPetFriendlyCar(String model, String licensePlate) {
        return new PetFriendlyCar(model, licensePlate, true);
    }

    public static Vehicle createVan(String model, String licensePlate, int seatCount) {
        return new Van(model, licensePlate, seatCount);
    }
}
