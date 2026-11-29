package model;

public class GamingComputer extends Computer{
    public GamingComputer(int id, String name, String category) {
        super(id, name, category);
    }

    @Override
    public double getHourlyRate() {
        return 45.0;
    }
}
