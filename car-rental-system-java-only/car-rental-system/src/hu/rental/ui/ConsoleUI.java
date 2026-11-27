package hu.rental.ui;

import hu.rental.domain.Booking;
import hu.rental.domain.Customer;
import hu.rental.domain.Vehicle;
import hu.rental.service.RentalManager;
import hu.rental.strategy.PricingStrategy;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final RentalManager manager;
    private final Scanner scanner;

    public ConsoleUI(RentalManager manager) {
        this.manager = manager;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        System.out.println("======================================================");
        System.out.println("       AUTÓKÖLCSÖNZŐ - ONLINE FOGLALÁSI RENDSZER      ");
        System.out.println("    * Fizetés minden esetben a helyszínen történik *  ");
        System.out.println("======================================================");

        boolean running = true;
        while (running) {
            System.out.println("\n--- FŐMENÜ ---");
            System.out.println("1. Járműpark és napi díjak megtekintése (részletes)");
            System.out.println("2. Járműpark gyorslista (rövid nézet)");
            System.out.println("3. Új autóbérlés / foglalás rögzítése");
            System.out.println("4. Rögzített foglalások és bizonylatok exportálása");
            System.out.println("0. Kilépés");
            System.out.print("Választás: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    System.out.println("\n=== TELJES JÁRMŰPARK ===");
                    manager.displayAllVehicles();
                    System.out.println("Szabály: 7+ napos bérlés esetén 10% kedvezmény jár a végösszegből! Max: " + Vehicle.getMaxRentalDays() + " nap.");
                }
                case "2" -> {
                    System.out.println("\n=== JÁRMŰVEK RÖVID LISTÁJA ===");
                    manager.displayAllVehicles(true);
                }
                case "3" -> createBookingFlow();
                case "4" -> {
                    System.out.println("\n=== RÖGZÍTETT FOGLALÁSOK ===");
                    if (manager.getBookings().isEmpty()) {
                        System.out.println("Még nincs rögzített foglalás.");
                    } else {
                        manager.exportAllBookings();
                        manager.exportReceiptsToTxt("bizonylatok.txt");
                        System.out.println("\nA bizonylatok elmentve a 'bizonylatok.txt' fájlba is!");
                    }
                }
                case "0" -> {
                    System.out.println("Viszontlátásra!");
                    running = false;
                }
                default -> System.out.println("Érvénytelen opció, próbálja újra!");
            }
        }
    }

    private void createBookingFlow() {
        try {
            System.out.println("\n--- ÚJ FOGLALÁS INDÍTÁSA ---");
            System.out.println("Adja meg a bérlés időszakát (ÉÉÉÉ-HH-NN formátumban, pl. 2027-01-03):");
            LocalDate startDate = readDate("Mettől (felvétel napja): ");
            LocalDate endDate = readDate("Meddig (visszahozatal napja): ");

            manager.validateDates(startDate, endDate);
            long days = ChronoUnit.DAYS.between(startDate, endDate);

            List<Vehicle> available = manager.getAvailableVehicles(startDate, endDate);
            if (available.isEmpty()) {
                System.out.println("Sajnos ebben az időszakban (" + startDate + " - " + endDate + ") nincs szabad autónk.");
                return;
            }

            PricingStrategy strategy = manager.getPricingStrategy(days);
            System.out.println("\nSzabad autók " + startDate + " és " + endDate + " között (" + days + " nap):");
            System.out.println("Díjszabás: " + strategy.getPolicyName());

            for (Vehicle v : available) {
                int finalPrice = manager.calculatePrice(v, startDate, endDate);
                System.out.println("  [" + v.getId() + "] " + v.getModel() + " (" + v.getLicensePlate() + ") - "
                        + v.getCategoryName() + " | Napi díj: " + v.getDailyRateHuf() + " Ft"
                        + " --> Végösszeg (" + days + " napra): " + finalPrice + " Ft");
            }

            System.out.print("\nAdja meg a kiválasztott autó ID számát: ");
            int vehicleId = Integer.parseInt(scanner.nextLine().trim());

            Vehicle selected = available.stream()
                    .filter(v -> v.getId() == vehicleId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("A megadott ID-jú autó nem szabad ebben az időszakban!"));

            System.out.println("\n--- BÉRLŐ ADATAI ---");
            System.out.print("Név: ");
            String name = scanner.nextLine();
            System.out.print("Irányítószám (4 számjegy): ");
            String postalCode = scanner.nextLine();
            System.out.print("Lakcím (város, utca, házszám): ");
            String address = scanner.nextLine();

            Customer customer = new Customer(name, postalCode, address);
            int finalPrice = manager.calculatePrice(selected, startDate, endDate);

            System.out.println("\n--- FOGLALÁS ÖSSZEGZÉSE ---");
            System.out.println("Bérlő: " + customer);
            System.out.println("Jármű: " + selected.getModel() + " (" + selected.getLicensePlate() + ")");
            System.out.println("Időszak: " + startDate + " -> " + endDate + " (" + days + " nap)");
            System.out.println("Fizetendő összeg: " + finalPrice + " Ft (Fizetés a helyszínen átvételkor)");
            System.out.print("Véglegesíti a foglalást? (i/n): ");

            if (scanner.nextLine().trim().equalsIgnoreCase("i")) {
                Booking booking = manager.createBooking(customer, vehicleId, startDate, endDate);
                System.out.println("\nSikeres foglalás! (Mentve a '" + manager.getStorageFilePath() + "' fájlba)");
                System.out.println(booking.export());
            }
            } else {
                System.out.println("Foglalás megszakítva.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Hiba: Érvényes számot adjon meg az autó azonosítójához!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Hiba: " + e.getMessage());
        }
    }

    private LocalDate readDate(String label) {
        while (true) {
            System.out.print(label);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input, DATE_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Hibás dátumformátum! Használja az ÉÉÉÉ-HH-NN formátumot (pl. 2027-01-03).");
            }
        }
    }
}
