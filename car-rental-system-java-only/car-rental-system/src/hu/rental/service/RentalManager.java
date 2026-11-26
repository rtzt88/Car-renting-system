package hu.rental.service;

import hu.rental.domain.Booking;
import hu.rental.domain.Customer;
import hu.rental.domain.Exportable;
import hu.rental.domain.Vehicle;
import hu.rental.strategy.PricingStrategy;
import hu.rental.strategy.StandardPricingStrategy;
import hu.rental.strategy.WeeklyDiscountPricingStrategy;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RentalManager {
    public static final int DISCOUNT_MIN_DAYS = 7;

    private final Vehicle[] vehicles;
    private int vehicleSize;
    private final List<Booking> bookings;

    public RentalManager(int fleetCapacity) {
        if (fleetCapacity <= 0) {
            throw new IllegalArgumentException("Érvénytelen flottakapacitás!");
        }
        this.vehicles = new Vehicle[fleetCapacity];
        this.vehicleSize = 0;
        this.bookings = new ArrayList<>();
    }

    public boolean addVehicle(Vehicle vehicle) {
        if (vehicle == null || vehicleSize == vehicles.length || !vehicle.isValid()) {
            return false;
        }
        vehicles[vehicleSize++] = vehicle;
        return true;
    }

    public void displayAllVehicles() {
        for (int i = 0; i < vehicleSize; i++) {
            vehicles[i].display();
        }
    }

    public void displayAllVehicles(boolean shortForm) {
        for (int i = 0; i < vehicleSize; i++) {
            vehicles[i].display(shortForm);
        }
    }

    public Vehicle findVehicleById(int id) {
        for (int i = 0; i < vehicleSize; i++) {
            if (vehicles[i].getId() == id) {
                return vehicles[i];
            }
        }
        return null;
    }

    public List<Vehicle> getAvailableVehicles(LocalDate startDate, LocalDate endDate) {
        validateDates(startDate, endDate);
        List<Vehicle> available = new ArrayList<>();
        for (int i = 0; i < vehicleSize; i++) {
            if (isVehicleAvailable(vehicles[i].getId(), startDate, endDate)) {
                available.add(vehicles[i]);
            }
        }
        return available;
    }

    public boolean isVehicleAvailable(int vehicleId, LocalDate startDate, LocalDate endDate) {
        for (Booking b : bookings) {
            if (b.getVehicle().getId() == vehicleId && b.overlapsWith(startDate, endDate)) {
                return false;
            }
        }
        return true;
    }

    public PricingStrategy getPricingStrategy(long days) {
        if (days >= DISCOUNT_MIN_DAYS) {
            return new WeeklyDiscountPricingStrategy();
        }
        return new StandardPricingStrategy();
    }

    public int calculatePrice(Vehicle vehicle, LocalDate startDate, LocalDate endDate) {
        validateDates(startDate, endDate);
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        PricingStrategy strategy = getPricingStrategy(days);
        return strategy.calculateFinalPrice(vehicle.getDailyRateHuf(), days);
    }

    public Booking createBooking(Customer customer, int vehicleId, LocalDate startDate, LocalDate endDate) {
        validateDates(startDate, endDate);
        Vehicle vehicle = findVehicleById(vehicleId);
        if (vehicle == null) {
            throw new IllegalArgumentException("Nincs ilyen azonosítójú jármű: " + vehicleId);
        }
        if (!isVehicleAvailable(vehicleId, startDate, endDate)) {
            throw new IllegalStateException("A kiválasztott jármű már foglalt ebben az időszakban!");
        }

        int finalPrice = calculatePrice(vehicle, startDate, endDate);
        Booking booking = new Booking(customer, vehicle, startDate, endDate, finalPrice);
        bookings.add(booking);
        return booking;
    }

    public void exportAllBookings() {
        for (Booking booking : bookings) {
            if (booking instanceof Exportable exportable) {
                System.out.println("-----------------------------------------");
                System.out.println(exportable.export());
            }
        }
    }

    public List<Booking> getBookings() {
        return Collections.unmodifiableList(bookings);
    }

    public void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("A kezdő és záró dátum megadása kötelező!");
        }
        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Múltbeli dátumra nem lehet foglalni (legkorábban ma: " + LocalDate.now() + ")!");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("A visszahozatal dátuma a felvétel dátuma után kell legyen (min. 1 nap)!");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days > Vehicle.getMaxRentalDays()) {
            throw new IllegalArgumentException("Egy autót maximum " + Vehicle.getMaxRentalDays() + " napig lehet bérelni (megadva: " + days + " nap)!");
        }
    }
}
