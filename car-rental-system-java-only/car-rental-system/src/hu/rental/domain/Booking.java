package hu.rental.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking implements Exportable {
    private static int nextBookingId = 1001;

    private final int bookingId;
    private final Customer customer;
    private final Vehicle vehicle;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final int finalPriceHuf;
    private final String paymentNote;

    public Booking(Customer customer, Vehicle vehicle, LocalDate startDate, LocalDate endDate, int finalPriceHuf) {
        this(nextBookingId++, customer, vehicle, startDate, endDate, finalPriceHuf);
    }

    public Booking(int bookingId, Customer customer, Vehicle vehicle, LocalDate startDate, LocalDate endDate, int finalPriceHuf) {
        if (customer == null || vehicle == null || startDate == null || endDate == null) {
            throw new IllegalArgumentException("Minden foglalási adat megadása kötelező!");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("A visszahozatal dátumának a felvétel dátuma után kell lennie (min. 1 nap)!");
        }
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days > Vehicle.getMaxRentalDays()) {
            throw new IllegalArgumentException("Egy autót maximum " + Vehicle.getMaxRentalDays() + " napig lehet bérelni!");
        }

        this.bookingId = bookingId;
        if (bookingId >= nextBookingId) {
            nextBookingId = bookingId + 1;
        }
        this.customer = customer;
        this.vehicle = vehicle;
        this.startDate = startDate;
        this.endDate = endDate;
        this.finalPriceHuf = finalPriceHuf;
        this.paymentNote = "Fizetés a helyszínen átvételkor";
    }

    public long getRentalDays() {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    public boolean overlapsWith(LocalDate queryStart, LocalDate queryEnd) {
        return startDate.isBefore(queryEnd) && endDate.isAfter(queryStart);
    }

    public int getBookingId() {
        return bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public int getFinalPriceHuf() {
        return finalPriceHuf;
    }

    @Override
    public String export() {
        return "FOGLALÁSI BIZONYLAT #" + bookingId + "\n"
                + "Bérlő: " + customer + "\n"
                + "Jármű: [" + vehicle.getId() + "] " + vehicle.getModel() + " (" + vehicle.getLicensePlate() + ") - " + vehicle.getCategoryName() + "\n"
                + "Időszak: " + startDate + " -> " + endDate + " (" + getRentalDays() + " nap)\n"
                + "Fizetendő összeg: " + finalPriceHuf + " Ft (" + paymentNote + ")";
    }

    @Override
    public String toString() {
        return String.format("#%d | Bérlő: %s | Jármű: %s (%s) | %s -> %s (%d nap) | Végösszeg: %d Ft (%s)",
                bookingId, customer, vehicle.getModel(), vehicle.getLicensePlate(),
                startDate, endDate, getRentalDays(), finalPriceHuf, paymentNote);
    }
}
