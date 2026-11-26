package hu.rental.strategy;

public class WeeklyDiscountPricingStrategy implements PricingStrategy {
    private static final double DISCOUNT_RATE = 0.90;

    @Override
    public int calculateFinalPrice(int dailyRateHuf, long days) {
        return (int) Math.round(dailyRateHuf * days * DISCOUNT_RATE);
    }

    @Override
    public String getPolicyName() {
        return "Heti kedvezményes díjszabás (7+ nap: 10% kedvezmény a végösszegből)";
    }
}
