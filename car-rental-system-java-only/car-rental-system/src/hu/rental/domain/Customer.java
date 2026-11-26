package hu.rental.domain;

public class Customer {
    private final String name;
    private final String postalCode;
    private final String address;

    public Customer(String name, String postalCode, String address) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A név megadása kötelező!");
        }
        if (postalCode == null || !postalCode.trim().matches("\\d{4}")) {
            throw new IllegalArgumentException("Az irányítószámnak pontosan 4 számjegyből kell állnia (pl. 7621)!");
        }
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("A lakcím megadása kötelező!");
        }
        this.name = name.trim();
        this.postalCode = postalCode.trim();
        this.address = address.trim();
    }

    public String getName() {
        return name;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getAddress() {
        return address;
    }

    @Override
    public String toString() {
        return name + " (" + postalCode + " " + address + ")";
    }
}
