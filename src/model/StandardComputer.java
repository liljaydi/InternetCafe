package model;

// standard computer

public class StandardComputer extends Computer {
    private static double rate = 30.0; // can be updated

    public StandardComputer(int id, String name, String category) {
        super(id, name, category);
    }

    public static double getRate() { return rate; }
    public static void setRate(double newRate) { rate = newRate; }

    @Override
    public double getHourlyRate() {
        return rate;
    }
}
