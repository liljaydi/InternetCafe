package model;

// gaming computer

public class GamingComputer extends Computer {
    private static double rate = 45.0; // can be updated

    public GamingComputer(int id, String name, String category) {
        super(id, name, category);
    }

    public static double getRate() { return rate; }
    public static void setRate(double newRate) { rate = newRate; }

    @Override
    public double getHourlyRate() {
        return rate;
    }
}
