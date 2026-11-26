package hu.rental.strategy;

public interface PricingStrategy {
    int calculateFinalPrice(int dailyRateHuf, long days);
    String getPolicyName();
}
