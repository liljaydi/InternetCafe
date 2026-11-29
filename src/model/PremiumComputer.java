package model;

public class PremiumComputer extends Computer{
    public PremiumComputer(int id, String name, String category) {
        super(id, name, category);
    }

    @Override
    public double getHourlyRate() {
        return 60.0;
    }
}
