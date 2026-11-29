package model;

// premium computer

public class PremiumComputer extends Computer {
    private static double rate = 60.0; // can be updated

    public PremiumComputer(int id, String name, String category) {
        super(id, name, category);
    }

    public static double getRate() { return rate; }
    public static void setRate(double newRate) { rate = newRate; }

    @Override
    public double getHourlyRate() {
        return rate;
    }
}
