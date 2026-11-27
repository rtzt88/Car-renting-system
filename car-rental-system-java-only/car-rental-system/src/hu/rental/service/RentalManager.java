package hu.rental.service;

import hu.rental.domain.Booking;
import hu.rental.domain.Customer;
import hu.rental.domain.Exportable;
import hu.rental.domain.Vehicle;
import hu.rental.strategy.PricingStrategy;
import hu.rental.strategy.StandardPricingStrategy;
import hu.rental.strategy.WeeklyDiscountPricingStrategy;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
    private final String storageFilePath;

    public RentalManager(int fleetCapacity) {
        this(fleetCapacity, "foglalasok.txt");
    }

    public RentalManager(int fleetCapacity, String storageFilePath) {
        if (fleetCapacity <= 0) {
            throw new IllegalArgumentException("Érvénytelen flottakapacitás!");
        }
        this.vehicles = new Vehicle[fleetCapacity];
        this.vehicleSize = 0;
        this.bookings = new ArrayList<>();
        this.storageFilePath = storageFilePath;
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
        saveBookingsToTxt();
        return booking;
    }

    public void saveBookingsToTxt() {
        if (storageFilePath == null || storageFilePath.trim().isEmpty()) {
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(storageFilePath, StandardCharsets.UTF_8))) {
            for (Booking booking : bookings) {
                String line = String.join("|",
                        String.valueOf(booking.getBookingId()),
                        booking.getCustomer().getName().replace("|", " "),
                        booking.getCustomer().getPostalCode(),
                        booking.getCustomer().getAddress().replace("|", " "),
                        String.valueOf(booking.getVehicle().getId()),
                        booking.getStartDate().toString(),
                        booking.getEndDate().toString(),
                        String.valueOf(booking.getFinalPriceHuf())
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Figyelmeztetés: Nem sikerült menteni a foglalásokat a txt fájlba: " + e.getMessage());
        }
    }

    public void loadBookingsFromTxt() {
        if (storageFilePath == null || storageFilePath.trim().isEmpty()) {
            return;
        }
        File file = new File(storageFilePath);
        if (!file.exists()) {
            return;
        }
        bookings.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 8) continue;

                int bookingId = Integer.parseInt(parts[0]);
                Customer customer = new Customer(parts[1], parts[2], parts[3]);
                int vehicleId = Integer.parseInt(parts[4]);
                Vehicle vehicle = findVehicleById(vehicleId);
                if (vehicle == null) continue;

                LocalDate startDate = LocalDate.parse(parts[5]);
                LocalDate endDate = LocalDate.parse(parts[6]);
                int finalPrice = Integer.parseInt(parts[7]);

                bookings.add(new Booking(bookingId, customer, vehicle, startDate, endDate, finalPrice));
            }
        } catch (Exception e) {
            System.out.println("Figyelmeztetés: Hiba a korábbi foglalások betöltésekor: " + e.getMessage());
        }
    }

    public void exportReceiptsToTxt(String receiptFilePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(receiptFilePath, StandardCharsets.UTF_8))) {
            writer.write("=========================================");
            writer.newLine();
            writer.write("   AUTÓKÖLCSÖNZŐ - FOGLALÁSI BIZONYLATOK  ");
            writer.newLine();
            writer.write("=========================================");
            writer.newLine();
            for (Booking booking : bookings) {
                if (booking instanceof Exportable exportable) {
                    writer.newLine();
                    writer.write(exportable.export());
                    writer.newLine();
                    writer.write("-----------------------------------------");
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Nem sikerült a bizonylatokat fájlba írni: " + e.getMessage(), e);
        }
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

    public String getStorageFilePath() {
        return storageFilePath;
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
