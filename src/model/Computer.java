package model;

// computer as super class (abstract)
// all subclasses are required to have the function getHourlyRate()
// that returns the rate for each computer type

public abstract class Computer {
    private final int id;
    private final String name;
    private final String category;

    public Computer(int id, String name, String category) {
        this.id = id;
        this.name = name;
        this.category = category;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }

    public abstract double getHourlyRate();
}