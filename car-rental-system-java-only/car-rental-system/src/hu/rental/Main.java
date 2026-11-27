package hu.rental;

import hu.rental.factory.VehicleFactory;
import hu.rental.service.RentalManager;
import hu.rental.ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        RentalManager manager = new RentalManager(10, "foglalasok.txt");

        manager.addVehicle(VehicleFactory.createStandardCar("Toyota Corolla", "AA-BB-101"));
        manager.addVehicle(VehicleFactory.createStandardCar("Skoda Octavia", "AA-BB-102"));
        manager.addVehicle(VehicleFactory.createPetFriendlyCar("Subaru Outback", "AA-PT-201"));
        manager.addVehicle(VehicleFactory.createPetFriendlyCar("Volvo V60 Cross Country", "AA-PT-202"));
        manager.addVehicle(VehicleFactory.createVan("Ford Transit Custom", "AA-VN-301", 9));
        manager.addVehicle(VehicleFactory.createVan("Volkswagen Transporter", "AA-VN-302", 8));

        manager.loadBookingsFromTxt();

        ConsoleUI ui = new ConsoleUI(manager);
        ui.run();
    }
}
