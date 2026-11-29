package service;

import model.GamingComputer;
import model.PremiumComputer;
import model.StandardComputer;
import repository.RateRepository;
import repository.StorageException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// recieves request for updating new rates per computer type
// by default standard computer is 30/hr, gaming for 45/hr, and premium for 60/hr

public class RateService {
    public static final List<String> CATEGORIES = List.of("Standard", "Gaming", "Premium");
    private final RateRepository repository;

    // applies the saved rates (if any) before the UI exists
    public RateService(RateRepository repository) {
        this.repository = repository;
        Map<String, Double> saved = repository.load();
        if (!saved.isEmpty()) {
            try {
                setRates(saved);
            } catch (IllegalArgumentException e) {
                throw new StorageException("The saved rates are invalid: " + e.getMessage(), e);
            }
        }
    }

    public double getRate(String category) {
        switch (category) {
            case "Standard": return StandardComputer.getRate();
            case "Gaming":   return GamingComputer.getRate();
            case "Premium":  return PremiumComputer.getRate();
            default: throw new IllegalArgumentException("Invalid computer category.");
        }
    }

    // saves all rates, or none if any value is invalid.
    public void setRates(Map<String, Double> rates) {
        for (Map.Entry<String, Double> entry : rates.entrySet()) {
            double rate = entry.getValue();
            if (!(rate > 0) || Double.isInfinite(rate)) {
                throw new IllegalArgumentException(
                    "The " + entry.getKey() + " rate must be greater than 0.");
            }
            // throws if the category is unknown
            getRate(entry.getKey());
        }
        for (Map.Entry<String, Double> entry : rates.entrySet()) {
            applyRate(entry.getKey(), entry.getValue());
        }
        repository.save(currentRates());
    }

    private void applyRate(String category, double rate) {
        switch (category) {
            case "Standard": StandardComputer.setRate(rate); break;
            case "Gaming":   GamingComputer.setRate(rate);   break;
            case "Premium":  PremiumComputer.setRate(rate);  break;
        }
    }

    private Map<String, Double> currentRates() {
        Map<String, Double> rates = new LinkedHashMap<>();
        for (String category : CATEGORIES) {
            rates.put(category, getRate(category));
        }
        return rates;
    }
}