package hu.rental.strategy;

public class StandardPricingStrategy implements PricingStrategy {
    @Override
    public int calculateFinalPrice(int dailyRateHuf, long days) {
        return (int) (dailyRateHuf * days);
    }

    @Override
    public String getPolicyName() {
        return "Normál díjszabás (1-6 nap: 0% kedvezmény)";
    }
}
