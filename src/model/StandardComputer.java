package model;

public class StandardComputer extends Computer{
    public StandardComputer(int id, String name, String category) {
        super(id, name, category);
    }

    @Override
    public double getHourlyRate() {
        return 30.0;
    }
}
